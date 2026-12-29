package com.qiyam.mushaf.ui.reader

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.sin

/**
 * Islimi (arabesque) ornament that decorates both ends of a surah header band.
 *
 * Geometry is built once in "band units": x runs from the frame edge (0) towards the centre of
 * the band, y runs from -0.5 (top of the band) to +0.5 (bottom of the band), so one unit equals
 * the band height. The same paths are drawn at the start of the band and mirrored at its end.
 */
internal class OrnamentPaths(
    /** Filled leaf shapes. */
    val fills: Path,
    /** Ribbons and curls, drawn as round-capped strokes. */
    val strokes: Path,
    /** Stroke width in band units. */
    val strokeWidth: Float,
)

internal object MushafOrnament {
    /** Ornament width in band heights (x range of the paths). */
    const val WIDTH = 2.05f

    private const val STROKE_WIDTH = 0.030f

    fun build(): OrnamentPaths {
        val fills = Path()
        val strokes = Path()

        fun ribbon(p0: Offset, p1: Offset, p2: Offset, p3: Offset) {
            val pts = cubic(p0, p1, p2, p3)
            strokes.moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) strokes.lineTo(pts[i].x, pts[i].y)
        }

        for (s in intArrayOf(-1, 1)) {
            val sf = s.toFloat()
            // Ribbon crossing at the frame edge, then the main scroll along the band border.
            ribbon(
                Offset(0f, 0f), Offset(0.10f, 0.10f * sf), Offset(0.16f, 0.24f * sf), Offset(0.30f, 0.36f * sf),
            )
            ribbon(
                Offset(0.04f, 0.02f * sf), Offset(0.16f, 0.30f * sf), Offset(0.42f, 0.50f * sf), Offset(0.78f, 0.44f * sf),
            )
            ribbon(
                Offset(0.78f, 0.44f * sf), Offset(1.04f, 0.40f * sf), Offset(1.16f, 0.20f * sf), Offset(1.38f, 0.16f * sf),
            )
            // Inner scroll that tucks under the leaves.
            ribbon(
                Offset(0.34f, 0.34f * sf), Offset(0.44f, 0.30f * sf), Offset(0.52f, 0.25f * sf), Offset(0.64f, 0.21f * sf),
            )
            // Leaves growing out of the scroll.
            leaf(fills, 0.50f, 0.36f * sf, 0.30f, 0.15f, 62f * sf)
            leaf(fills, 1.02f, 0.33f * sf, 0.26f, 0.13f, 78f * sf)
            leaf(fills, 1.72f, 0.15f * sf, 0.30f, 0.13f, 8f * sf)
            // Terminal curls.
            curl(strokes, 1.56f, 0.11f * sf, 0.085f, if (s < 0) 150f else 30f, 1.2f, if (s > 0) 1 else -1)
            curl(strokes, 0.14f, 0.34f * sf, 0.07f, 180f, 1.1f, if (s > 0) 1 else -1)
        }

        // Central bud with its two wings and flanking leaves.
        leaf(fills, 0.62f, 0f, 0.66f, 0.30f, 90f)
        for (s in intArrayOf(-1, 1)) {
            val sf = s.toFloat()
            leaf(fills, 0.62f, 0.27f * sf, 0.36f, 0.17f, 58f * sf)
            leaf(fills, 0.36f, 0.24f * sf, 0.30f, 0.15f, 32f * sf)
            leaf(fills, 0.90f, 0.24f * sf, 0.30f, 0.15f, -32f * sf)
        }
        // Smaller secondary bud towards the text.
        leaf(fills, 1.38f, 0f, 0.36f, 0.18f, 90f)

        return OrnamentPaths(fills, strokes, STROKE_WIDTH)
    }

    private fun cubic(p0: Offset, p1: Offset, p2: Offset, p3: Offset, n: Int = 26): List<Offset> {
        val out = ArrayList<Offset>(n + 1)
        for (i in 0..n) {
            val t = i.toFloat() / n
            val mt = 1f - t
            val a = mt * mt * mt
            val b = 3f * mt * mt * t
            val c = 3f * mt * t * t
            val d = t * t * t
            out += Offset(
                a * p0.x + b * p1.x + c * p2.x + d * p3.x,
                a * p0.y + b * p1.y + c * p2.y + d * p3.y,
            )
        }
        return out
    }

    /** A pointed leaf centred at (x, y), growing along [angleDeg] (degrees, y down). */
    private fun leaf(path: Path, x: Float, y: Float, length: Float, width: Float, angleDeg: Float) {
        val a = Math.toRadians(angleDeg.toDouble())
        val ca = cos(a).toFloat()
        val sa = sin(a).toFloat()
        fun p(u: Float, v: Float) = Offset(x + u * ca - v * sa, y + u * sa + v * ca)
        val tip0 = p(-length / 2f, 0f)
        val tip1 = p(length / 2f, 0f)
        val c1 = p(-length * 0.22f, -width * 0.66f)
        val c2 = p(length * 0.18f, -width * 0.58f)
        val c3 = p(length * 0.18f, width * 0.58f)
        val c4 = p(-length * 0.22f, width * 0.66f)
        path.moveTo(tip0.x, tip0.y)
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, tip1.x, tip1.y)
        path.cubicTo(c3.x, c3.y, c4.x, c4.y, tip0.x, tip0.y)
        path.close()
    }

    /** A tapering spiral curl. */
    private fun curl(path: Path, x: Float, y: Float, r: Float, startDeg: Float, turns: Float, cw: Int) {
        val n = 36
        for (i in 0..n) {
            val t = i.toFloat() / n
            val ang = Math.toRadians(startDeg.toDouble()) + cw * t * turns * 2.0 * Math.PI
            val rr = r * (1f - 0.74f * t)
            val px = x + rr * cos(ang).toFloat()
            val py = y + rr * sin(ang).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
    }
}
