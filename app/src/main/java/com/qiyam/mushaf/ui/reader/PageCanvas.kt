package com.qiyam.mushaf.ui.reader

import android.content.Context
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import com.qiyam.mushaf.R
import com.qiyam.mushaf.data.LineKind
import com.qiyam.mushaf.data.MushafPage
import com.qiyam.mushaf.data.PageLine
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.data.Word
import com.qiyam.mushaf.ui.theme.MushafGreen
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.PageInk
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.util.ArabicText
import kotlin.math.min

/**
 * Proportions of a mushaf page. Everything is expressed relative to the page width so the
 * layout scales from a small phone to a tablet, and follows the rhythm of the Madinah mushaf:
 * 15 lines, slim side margins, a calm line pitch and a generous bottom margin for the folio.
 */
object MushafGeometry {
    const val LINES = 15

    /** Width of one line in em; the natural width of a V2 line is ~15.6 em, the rest is air between words. */
    const val EM_WIDTH = 19.2f

    /** Side text margin as a fraction of the page width. */
    const val MARGIN_X = 0.036f

    /** Line pitch bounds as a fraction of the page width. */
    const val MIN_PITCH = 0.090f
    const val MAX_PITCH = 0.106f

    /** Smallest top / bottom breathing room as a fraction of the page width. */
    const val TOP_MIN = 0.050f
    const val BOTTOM_MIN = 0.095f

    /** Page width / height is never allowed to exceed this (keeps wide viewports from squeezing the page). */
    const val MIN_ASPECT = 1f / (LINES * MIN_PITCH + TOP_MIN + BOTTOM_MIN)

    /** Space between a word and the ayah marker that follows it, in em. */
    const val END_GAP_EM = 0.10f

    /** The surah band is slightly wider than the text column, like the printed frame. */
    const val BAND_OVERHANG = 0.006f
}

/** Per-page QPC V2 fonts bundled in assets, plus the display faces used for the Basmalah and headers. */
object PageFonts {
    private val cache = LruCache<Int, Typeface>(6)

    @Volatile
    private var surahNamesFace: Typeface? = null

    fun page(context: Context, page: Int): Typeface {
        synchronized(cache) { cache.get(page)?.let { return it } }
        val tf = Typeface.createFromAsset(context.applicationContext.assets, "fonts/pages/p$page.ttf")
        synchronized(cache) { cache.put(page, tf) }
        return tf
    }

    fun surahNames(context: Context): Typeface {
        surahNamesFace?.let { return it }
        synchronized(this) {
            surahNamesFace?.let { return it }
            val tf = Typeface.createFromAsset(context.applicationContext.assets, "fonts/sura_names.ttf")
            surahNamesFace = tf
            return tf
        }
    }

    fun amiriQuran(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.amiri_quran) ?: Typeface.SERIF

    fun plexMedium(context: Context): Typeface =
        ResourcesCompat.getFont(context, R.font.ibm_plex_medium) ?: Typeface.SANS_SERIF
}

/** The Basmalah as a single calligraphic ligature of Amiri Quran. */
private const val BASMALAH_GLYPH = "\uFDFD"

/** Calligraphic "سُورَةُ" ligature of the surah-name face. */
private const val SURAH_WORD = 0xE000

/**
 * Each surah name is a single glyph of the surah-name face; the font keys them by the surah
 * number written as decimal digits (e.g. surah 36 → U+E036, surah 110 → U+E110).
 */
private fun surahHeaderText(surah: Int): String {
    val cp = 0xE000 + surah.toString().toInt(16)
    return String(Character.toChars(SURAH_WORD)) + String(Character.toChars(cp))
}

private class Token(
    val main: String,
    val mainWidth: Float,
    val ends: List<Pair<String, Float>>,
    val width: Float,
)

/** Builds layout tokens, keeping each end-of-ayah ornament attached to its word. */
private fun buildTokens(words: List<Word>, widths: FloatArray, endGap: Float): List<Token> {
    val tokens = ArrayList<Token>(words.size)
    var i = 0
    while (i < words.size) {
        val main = words[i]
        val mainWidth = widths[i]
        i++
        val ends = ArrayList<Pair<String, Float>>(1)
        var width = mainWidth
        while (i < words.size && words[i].isEnd) {
            val endWidth = widths[i]
            ends += words[i].code to endWidth
            width += endGap + endWidth
            i++
        }
        tokens += Token(main.code, mainWidth, ends, width)
    }
    return tokens
}

/**
 * Draws one Madinah mushaf page with the authentic QPC V2 glyphs of that page. The page fills
 * the whole canvas edge to edge: ayah lines are justified (or centred, exactly as in the printed
 * mushaf), ayah markers are picked out in green, surah headers carry an islimi frame with the
 * calligraphic surah name, and the Basmalah is set in Amiri Quran.
 *
 * [topInset] and [bottomInset] keep the text clear of the system bars (in pixels).
 */
@Composable
fun MushafPageView(
    page: MushafPage,
    quran: QuranData,
    modifier: Modifier = Modifier,
    topInset: Float = 0f,
    bottomInset: Float = 0f,
) {
    val context = LocalContext.current
    val pageTypeface = remember(page.n) { PageFonts.page(context, page.n) }
    val surahTypeface = remember { PageFonts.surahNames(context) }
    val amiriQuran = remember { PageFonts.amiriQuran(context) }
    val plexMedium = remember { PageFonts.plexMedium(context) }
    val ornament = remember { MushafOrnament.build() }

    Canvas(modifier.fillMaxSize()) {
        drawRect(Paper)

        val canvasW = size.width
        val canvasH = size.height

        // On wide viewports (landscape, tablets) the page keeps a readable aspect and is centred.
        val pageW = min(canvasW, canvasH / MushafGeometry.MIN_ASPECT)
        val left = (canvasW - pageW) * 0.5f
        val marginX = left + pageW * MushafGeometry.MARGIN_X
        val usableW = pageW * (1f - 2f * MushafGeometry.MARGIN_X)

        val safeTop = topInset.coerceIn(0f, canvasH * 0.2f)
        val safeBottom = bottomInset.coerceIn(0f, canvasH * 0.2f)
        val areaTop = safeTop
        val areaH = canvasH - safeTop - safeBottom

        // 15 equal line slots, vertically centred in the safe area; the pitch is bounded so that
        // tall phones get calm margins instead of stretched lines and short ones stay legible.
        val pitch = ((areaH - pageW * (MushafGeometry.TOP_MIN + MushafGeometry.BOTTOM_MIN)) / MushafGeometry.LINES)
            .coerceIn(pageW * MushafGeometry.MIN_PITCH, pageW * MushafGeometry.MAX_PITCH)
        val blockH = pitch * MushafGeometry.LINES
        val blockTop = areaTop + (areaH - blockH) * 0.48f

        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isSubpixelText = true
            textAlign = Paint.Align.LEFT
            color = PageInk.toArgb()
        }
        val endPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isSubpixelText = true
            textAlign = Paint.Align.LEFT
            color = MushafGreen.toArgb()
        }

        // A surah that opens the page gets its header in the first slot, above the Basmalah.
        val slotShift = if (page.topHeader != 0) {
            val bandH = pitch * 0.76f
            val bandTop = blockTop + (pitch - bandH) * 0.5f
            val overhang = pageW * MushafGeometry.BAND_OVERHANG
            drawSurahBand(
                text = surahHeaderText(page.topHeader),
                typeface = surahTypeface,
                ornament = ornament,
                left = marginX - overhang,
                top = bandTop,
                width = usableW + 2f * overhang,
                height = bandH,
                frameWidth = (pageW * 0.0022f).coerceAtLeast(1.2f),
            )
            1
        } else {
            0
        }

        inkPaint.textSize = usableW / MushafGeometry.EM_WIDTH
        endPaint.textSize = inkPaint.textSize
        val bodySize = inkPaint.textSize
        // Baselines sit on a fixed grid; +0.35 em centres the median ink of a V2 line in its slot.
        val baselineOffset = pitch * 0.5f + bodySize * 0.35f
        val endGap = bodySize * MushafGeometry.END_GAP_EM

        for (line in page.lines) {
            val slotTop = blockTop + (line.line - 1 + slotShift) * pitch
            when (line.kind) {
                LineKind.AYAH -> drawAyahLine(
                    line = line,
                    typeface = pageTypeface,
                    inkPaint = inkPaint,
                    endPaint = endPaint,
                    marginX = marginX,
                    usableW = usableW,
                    pageWidth = canvasW,
                    baseY = slotTop + baselineOffset,
                    endGap = endGap,
                )

                LineKind.HEADER -> {
                    val bandH = pitch * 0.76f
                    val overhang = pageW * MushafGeometry.BAND_OVERHANG
                    drawSurahBand(
                        text = surahHeaderText(line.surah),
                        typeface = surahTypeface,
                        ornament = ornament,
                        left = marginX - overhang,
                        top = slotTop + (pitch - bandH) * 0.5f,
                        width = usableW + 2f * overhang,
                        height = bandH,
                        frameWidth = (pageW * 0.0022f).coerceAtLeast(1.2f),
                    )
                }

                LineKind.BASMALAH -> drawBasmalah(
                    typeface = amiriQuran,
                    paint = inkPaint,
                    marginX = marginX,
                    usableW = usableW,
                    slotTop = slotTop,
                    pitch = pitch,
                )
            }
        }

        // Folio: small and quiet in the bottom corner of the page, like a printed margin number.
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = plexMedium
            textSize = pageW * 0.0215f
            color = Muted.toArgb()
            textAlign = Paint.Align.LEFT
        }
        val num = ArabicText.digits(page.n)
        drawIntoCanvas {
            it.nativeCanvas.drawText(
                num,
                marginX + pageW * 0.002f,
                canvasH - safeBottom - pageW * 0.028f,
                numPaint,
            )
        }
    }
}

private fun DrawScope.drawAyahLine(
    line: PageLine,
    typeface: Typeface,
    inkPaint: Paint,
    endPaint: Paint,
    marginX: Float,
    usableW: Float,
    pageWidth: Float,
    baseY: Float,
    endGap: Float,
) {
    val words = line.words
    if (words.isEmpty()) return
    inkPaint.typeface = typeface
    endPaint.typeface = typeface

    val n = words.size
    val widths = FloatArray(n) { inkPaint.measureText(words[it].code) }
    val tokens = buildTokens(words, widths, endGap)
    var natural = 0f
    for (t in tokens) natural += t.width

    val centered = line.centered || tokens.size == 1
    val needsSqueeze = !centered && tokens.size > 1 && natural > usableW
    val sx = if (needsSqueeze) usableW / natural else 1f

    val gap = if (centered || tokens.size < 2) 0f else ((usableW - natural) / (tokens.size - 1)).coerceAtLeast(0f)
    val startRight = if (centered) marginX + (usableW + natural) / 2f else marginX + usableW

    val block: () -> Unit = {
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            var right = startRight
            for (t in tokens) {
                nc.drawText(t.main, right - t.mainWidth, baseY, inkPaint)
                var endRight = right - t.mainWidth
                for ((code, endWidth) in t.ends) {
                    endRight -= endGap
                    nc.drawText(code, endRight - endWidth, baseY, endPaint)
                    endRight -= endWidth
                }
                right -= t.width + gap
            }
        }
    }
    if (sx < 1f) {
        withTransform({ scale(sx, 1f, Offset(pageWidth / 2f, 0f)) }) { block() }
    } else {
        block()
    }
}

/**
 * Draws the Basmalah as the calligraphic ligature of Amiri Quran, fitted to the slot by its ink
 * bounds so that it never touches the lines above or below.
 */
private fun DrawScope.drawBasmalah(
    typeface: Typeface,
    paint: Paint,
    marginX: Float,
    usableW: Float,
    slotTop: Float,
    pitch: Float,
) {
    paint.typeface = typeface
    paint.color = PageInk.toArgb()
    paint.textAlign = Paint.Align.LEFT
    // Ink of U+FDFD is 11.38 em wide; the Basmalah fills 58% of the text column.
    paint.textSize = usableW * 0.58f / 11.38f
    val bounds = Rect()
    paint.getTextBounds(BASMALAH_GLYPH, 0, BASMALAH_GLYPH.length, bounds)
    val cx = marginX + usableW / 2f
    val x = cx - (bounds.left + bounds.right) / 2f
    val baseY = slotTop + pitch / 2f - (bounds.top + bounds.bottom) / 2f
    drawIntoCanvas { it.nativeCanvas.drawText(BASMALAH_GLYPH, x, baseY, paint) }
}

/**
 * Surah header: a slim green frame whose ends carry an islimi ornament, with the calligraphic
 * "سُورَةُ …" set in the middle.
 */
private fun DrawScope.drawSurahBand(
    text: String,
    typeface: Typeface,
    ornament: OrnamentPaths,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    frameWidth: Float,
) {
    drawRect(
        color = MushafGreen,
        topLeft = Offset(left, top),
        size = Size(width, height),
        style = Stroke(width = frameWidth),
    )

    val unit = height
    val stroke = Stroke(width = ornament.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Left end.
    withTransform({
        translate(left, top + height * 0.5f)
        scale(unit, unit, pivot = Offset.Zero)
    }) {
        drawPath(ornament.fills, MushafGreen)
        drawPath(ornament.strokes, MushafGreen, style = stroke)
    }
    // Right end, mirrored.
    withTransform({
        translate(left + width, top + height * 0.5f)
        scale(-unit, unit, pivot = Offset.Zero)
    }) {
        drawPath(ornament.fills, MushafGreen)
        drawPath(ornament.strokes, MushafGreen, style = stroke)
    }

    val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isSubpixelText = true
        this.typeface = typeface
        color = PageInk.toArgb()
        textAlign = Paint.Align.LEFT
    }
    val maxW = (width - 2f * MushafOrnament.WIDTH * height - height * 0.30f).coerceAtLeast(height)
    val bounds = Rect()
    var size = height
    tp.textSize = size
    tp.getTextBounds(text, 0, text.length, bounds)
    val inkH = (bounds.bottom - bounds.top).toFloat().coerceAtLeast(1f)
    val inkW = tp.measureText(text).coerceAtLeast(1f)
    val fit = min((height * 0.66f) / inkH, maxW / inkW)
    size *= fit
    tp.textSize = size
    tp.getTextBounds(text, 0, text.length, bounds)
    val x = left + width / 2f - (bounds.left + bounds.right) / 2f
    val baseY = top + height / 2f - (bounds.top + bounds.bottom) / 2f
    drawIntoCanvas { it.nativeCanvas.drawText(text, x, baseY, tp) }
}

/** The paper that hosts a page: edge to edge, no card, no chrome. */
@Composable
fun MushafPageSheet(
    page: MushafPage,
    quran: QuranData,
    modifier: Modifier = Modifier,
    topInset: Float = 0f,
    bottomInset: Float = 0f,
) {
    Box(modifier = modifier.background(Paper)) {
        MushafPageView(page = page, quran = quran, modifier = Modifier.fillMaxSize(), topInset = topInset, bottomInset = bottomInset)
    }
}
