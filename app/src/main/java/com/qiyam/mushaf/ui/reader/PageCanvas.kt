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
import androidx.compose.ui.graphics.Brush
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
import com.qiyam.mushaf.ui.theme.PageInk
import com.qiyam.mushaf.ui.theme.PageMuted
import com.qiyam.mushaf.ui.theme.PagePaper
import com.qiyam.mushaf.ui.theme.PagePaperCenter
import com.qiyam.mushaf.ui.theme.PagePaperEdge
import com.qiyam.mushaf.ui.theme.PagePaperMid
import com.qiyam.mushaf.ui.theme.PagePaperSoft
import com.qiyam.mushaf.util.ArabicText
import kotlin.math.min

/**
 * Proportions of the printed Madinah page, measured on the reference mushaf (886 × 1920 px) and
 * expressed as fractions of the page width so the layout scales from a small phone to a tablet.
 *
 * Every page is a stack of 15 equal line slots: a slim side margin (2.7 %), a line pitch of
 * 0.1211 × width (≈ 2.0 em), and a top/bottom margin of 0.175 × width around the block. The text
 * column is sized so that QPC V2 lines (≈ 15.6 em wide by design) sit at their natural width.
 */
object MushafGeometry {
    const val LINES = 15

    /** Width of one line in em: the text column holds 16 em, so QPC V2 lines (≈ 15.3 em of ink) sit almost tight. */
    const val EM_WIDTH = 16.0f

    /** Baselines sit this far (in em) below the slot centre, which centres the ink of a V2 line in its slot. */
    const val BASELINE_EM = 0.44f

    /** Side text margin as a fraction of the page width. */
    const val MARGIN_X = 0.0271f

    /** Line pitch as a fraction of the page width (107.33 / 886 on the reference page). */
    const val SLOT_PITCH = 0.1211f

    /** Nominal top / bottom margin around a 15-slot block, and the smallest one we allow. */
    const val MARGIN_Y = 0.175f
    const val MIN_MARGIN_Y = 0.055f

    /** Page width / height is never allowed to exceed this (886 : 1920), keeping the printed aspect. */
    const val MIN_ASPECT = 1f / (LINES * SLOT_PITCH + 2f * MARGIN_Y)

    /** Space between a word and the ayah marker that follows it, in em. */
    const val END_GAP_EM = 0.10f

    /** Surah band: height as a fraction of the slot pitch, and its calligraphy ink as a fraction of the band. */
    const val BAND_HEIGHT = 0.69f
    const val BAND_INK = 0.88f

    /** Basmalah ink width and its small optical drop below the slot centre, as fractions of the page width. */
    const val BASMALAH_WIDTH = 0.542f
    const val BASMALAH_DROP = 0.0047f

    /** Top marginalia ("الجزء ٧" / surah name): ink height, ink top and minimum gap to the block, fractions of the page width. */
    const val META_INK = 0.0361f
    const val META_TOP = 0.0993f
    const val META_BLOCK_GAP = 0.012f

    /** Folio: ink height and ink bottom distance from the page bottom, fractions of the page width. */
    const val FOLIO_INK = 0.0192f
    const val FOLIO_BOTTOM = 0.1208f
}

/** Horizontal shading of the leaf: warmer at the edges, almost white in the middle. */
private val PAPER_SHADING = arrayOf(
    0.00f to PagePaperEdge,
    0.10f to PagePaperSoft,
    0.25f to PagePaper,
    0.40f to PagePaperMid,
    0.50f to PagePaperCenter,
    0.60f to PagePaperMid,
    0.75f to PagePaper,
    0.90f to PagePaperSoft,
    1.00f to PagePaperEdge,
)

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

/**
 * Each surah name is a single glyph of the surah-name face; the font keys them by the surah number
 * written as hexadecimal digits (e.g. surah 36 → U+E036, surah 110 → U+E110).
 */
private fun surahNameGlyph(surah: Int): String =
    String(Character.toChars(0xE000 + surah.toString().toInt(16)))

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
 * Draws one Madinah mushaf page with the authentic QPC V2 glyphs of that page, edge to edge like
 * the printed leaf: a shaded paper, the top marginalia ("الجزء ٧" on the right and the surah name
 * on the left), 15 line slots whose ayah lines are justified (or centred, exactly as in the
 * mushaf), ayah markers in green, a surah band with an islimi frame carrying the calligraphic
 * surah name, the Basmalah in Amiri Quran and the folio in the bottom-left corner.
 */
@Composable
fun MushafPageView(
    page: MushafPage,
    quran: QuranData,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pageTypeface = remember(page.n) { PageFonts.page(context, page.n) }
    val surahTypeface = remember { PageFonts.surahNames(context) }
    val amiriQuran = remember { PageFonts.amiriQuran(context) }
    val plexMedium = remember { PageFonts.plexMedium(context) }
    val ornament = remember { MushafOrnament.build() }

    Canvas(modifier.fillMaxSize()) {
        val canvasW = size.width
        val canvasH = size.height

        // On wide viewports (landscape, tablets) the leaf keeps the printed aspect and is centred.
        val pageW = min(canvasW, canvasH / MushafGeometry.MIN_ASPECT)
        val pageLeft = (canvasW - pageW) * 0.5f

        drawRect(PagePaperEdge)
        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = PAPER_SHADING,
                startX = pageLeft,
                endX = pageLeft + pageW,
            ),
            topLeft = Offset(pageLeft, 0f),
            size = Size(pageW, canvasH),
        )

        val marginX = pageLeft + pageW * MushafGeometry.MARGIN_X
        val usableW = pageW * (1f - 2f * MushafGeometry.MARGIN_X)

        // Line slots: 15 on a normal page, 16 when a surah opens the page above the Basmalah
        // (band + 15 lines) and 8 on the first two pages. The printed pitch is kept whenever the
        // viewport can hold the stack with a minimum margin; otherwise the slots tighten.
        val slots = page.lines.size + if (page.topHeader != 0) 1 else 0
        val pitch = min(
            pageW * MushafGeometry.SLOT_PITCH,
            (canvasH - 2f * pageW * MushafGeometry.MIN_MARGIN_Y) / slots,
        )
        val blockH = pitch * slots
        val blockTop = (canvasH - blockH) * 0.5f
        val blockBottom = blockTop + blockH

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
        val frameWidth = (pageW * 0.0028f).coerceAtLeast(1.2f)

        // A surah that opens the page gets its band in a slot of its own, above the Basmalah.
        val slotShift = if (page.topHeader != 0) {
            val bandH = pitch * MushafGeometry.BAND_HEIGHT
            drawSurahBand(
                text = surahNameGlyph(page.topHeader),
                typeface = surahTypeface,
                ornament = ornament,
                left = marginX,
                top = blockTop + (pitch - bandH) * 0.5f,
                width = usableW,
                height = bandH,
                frameWidth = frameWidth,
            )
            1
        } else {
            0
        }

        inkPaint.textSize = usableW / MushafGeometry.EM_WIDTH
        endPaint.textSize = inkPaint.textSize
        val bodySize = inkPaint.textSize
        // Baselines sit on a fixed grid; the ink of a V2 line is centred in its slot by this offset.
        val baselineOffset = pitch * 0.5f + bodySize * MushafGeometry.BASELINE_EM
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
                    val bandH = pitch * MushafGeometry.BAND_HEIGHT
                    drawSurahBand(
                        text = surahNameGlyph(line.surah),
                        typeface = surahTypeface,
                        ornament = ornament,
                        left = marginX,
                        top = slotTop + (pitch - bandH) * 0.5f,
                        width = usableW,
                        height = bandH,
                        frameWidth = frameWidth,
                    )
                }

                LineKind.BASMALAH -> drawBasmalah(
                    typeface = amiriQuran,
                    paint = inkPaint,
                    centerX = pageLeft + pageW / 2f,
                    pageW = pageW,
                    slotTop = slotTop,
                    pitch = pitch,
                )
            }
        }

        drawMarginalia(
            page = page,
            metaTypeface = amiriQuran,
            folioTypeface = plexMedium,
            marginX = marginX,
            pageRight = pageLeft + pageW * (1f - MushafGeometry.MARGIN_X),
            pageW = pageW,
            blockTop = blockTop,
            blockBottom = blockBottom,
            canvasH = canvasH,
        )
    }
}

/**
 * Marginal notes of the leaf: the juz on the right and the surah name on the left, in quiet grey
 * above the block, and the folio in the bottom-left corner.
 */
private fun DrawScope.drawMarginalia(
    page: MushafPage,
    metaTypeface: Typeface,
    folioTypeface: Typeface,
    marginX: Float,
    pageRight: Float,
    pageW: Float,
    blockTop: Float,
    blockBottom: Float,
    canvasH: Float,
) {
    val bounds = Rect()
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isSubpixelText = true
        typeface = metaTypeface
        color = PageMuted.toArgb()
        textAlign = Paint.Align.LEFT
    }
    val rightText = "الجزء ${ArabicText.digits(page.juz)} • الحزب ${ArabicText.digits(page.hizb)}"
    val leftText = page.surahName
    val metaH = pageW * MushafGeometry.META_INK

    // One size for both notes, fitted so the taller ink is exactly the printed height.
    metaPaint.textSize = 100f
    metaPaint.getTextBounds(rightText, 0, rightText.length, bounds)
    val hRight = (bounds.bottom - bounds.top).coerceAtLeast(1).toFloat()
    metaPaint.getTextBounds(leftText, 0, leftText.length, bounds)
    val hLeft = (bounds.bottom - bounds.top).coerceAtLeast(1).toFloat()
    metaPaint.textSize = 100f * metaH / maxOf(hRight, hLeft)

    val metaTop = min(pageW * MushafGeometry.META_TOP, blockTop - pageW * MushafGeometry.META_BLOCK_GAP - metaH)
    metaPaint.getTextBounds(rightText, 0, rightText.length, bounds)
    val baseY = metaTop + metaH - bounds.bottom
    val rightX = pageRight - bounds.right
    drawIntoCanvas { it.nativeCanvas.drawText(rightText, rightX, baseY, metaPaint) }

    metaPaint.getTextBounds(leftText, 0, leftText.length, bounds)
    val leftX = marginX - bounds.left
    drawIntoCanvas { it.nativeCanvas.drawText(leftText, leftX, baseY, metaPaint) }

    // Folio, bottom-left: fixed distance from the bottom edge, pushed down only if a full 16-slot
    // block (a surah opening the page) would otherwise touch it.
    val folioPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isSubpixelText = true
        typeface = folioTypeface
        color = PageMuted.toArgb()
        textAlign = Paint.Align.LEFT
    }
    val folio = ArabicText.digits(page.n)
    val folioH = pageW * MushafGeometry.FOLIO_INK
    folioPaint.textSize = 100f
    folioPaint.getTextBounds(folio, 0, folio.length, bounds)
    val hFolio = (bounds.bottom - bounds.top).coerceAtLeast(1).toFloat()
    folioPaint.textSize = 100f * folioH / hFolio
    folioPaint.getTextBounds(folio, 0, folio.length, bounds)
    val folioBottom = maxOf(
        canvasH - pageW * MushafGeometry.FOLIO_BOTTOM,
        blockBottom + pageW * 0.030f + folioH,
    )
    val folioX = marginX - bounds.left
    val folioBaseY = folioBottom - bounds.bottom
    drawIntoCanvas { it.nativeCanvas.drawText(folio, folioX, folioBaseY, folioPaint) }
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

    // Every word and every ayah marker is placed by its ink: the printed page sets the glyphs
    // almost touching, with the leftover width shared evenly between the gaps.
    val n = words.size
    val codes = Array(n) { words[it].code }
    val inkLeft = FloatArray(n)
    val inkRight = FloatArray(n)
    val isEnd = BooleanArray(n)
    val bounds = Rect()
    var natural = 0f
    for (i in 0 until n) {
        inkPaint.getTextBounds(codes[i], 0, codes[i].length, bounds)
        inkLeft[i] = bounds.left.toFloat()
        inkRight[i] = bounds.right.toFloat()
        isEnd[i] = words[i].isEnd
        natural += (inkRight[i] - inkLeft[i]).coerceAtLeast(0f)
    }
    if (natural <= 0f) return

    val centered = line.centered || n == 1
    val needsSqueeze = !centered && n > 1 && natural > usableW
    val sx = if (needsSqueeze) usableW / natural else 1f
    val gap = if (centered || n < 2) 0f else ((usableW - natural) / (n - 1)).coerceAtLeast(0f)
    var right = if (centered) marginX + (usableW + natural) / 2f else marginX + usableW

    val block: () -> Unit = {
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            for (i in 0 until n) {
                val width = (inkRight[i] - inkLeft[i]).coerceAtLeast(0f)
                nc.drawText(codes[i], right - inkRight[i], baseY, if (isEnd[i]) endPaint else inkPaint)
                right -= width + gap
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
 * Draws the Basmalah as the calligraphic ligature of Amiri Quran, fitted by its ink bounds so
 * that it sits centred in its slot and never touches the lines above or below. It uses a Paint of
 * its own so the shared body paint keeps the text size of the ayah lines.
 */
private fun DrawScope.drawBasmalah(
    typeface: Typeface,
    paint: Paint,
    centerX: Float,
    pageW: Float,
    slotTop: Float,
    pitch: Float,
) {
    val bp = Paint(paint)
    bp.typeface = typeface
    bp.color = PageInk.toArgb()
    bp.textAlign = Paint.Align.LEFT
    // Ink of U+FDFD is 11.38 em wide; the Basmalah fills 54.2 % of the page width.
    bp.textSize = pageW * MushafGeometry.BASMALAH_WIDTH / 11.38f
    val bounds = Rect()
    bp.getTextBounds(BASMALAH_GLYPH, 0, BASMALAH_GLYPH.length, bounds)
    val x = centerX - (bounds.left + bounds.right) / 2f
    val baseY = slotTop + pitch / 2f + pageW * MushafGeometry.BASMALAH_DROP - (bounds.top + bounds.bottom) / 2f
    drawIntoCanvas { it.nativeCanvas.drawText(BASMALAH_GLYPH, x, baseY, bp) }
}

/**
 * Surah header: a slim green frame whose ends carry an islimi ornament, with the calligraphic
 * surah name (without the word "سورة") set in the middle.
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
    tp.textSize = height
    tp.getTextBounds(text, 0, text.length, bounds)
    val inkH = (bounds.bottom - bounds.top).toFloat().coerceAtLeast(1f)
    val inkW = tp.measureText(text).coerceAtLeast(1f)
    val fit = min((height * MushafGeometry.BAND_INK) / inkH, maxW / inkW)
    tp.textSize = height * fit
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
) {
    Box(modifier = modifier.background(PagePaperEdge)) {
        MushafPageView(page = page, quran = quran, modifier = Modifier.fillMaxSize())
    }
}
