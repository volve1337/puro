/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package re.muwmix.yuma.ui.component.splash

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import androidx.core.graphics.PathParser
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

internal object ParticleFormations {
    private const val FORMATION_HEIGHT_RATIO = 0.35f
    private const val CROSS_THICKNESS = 0.15f
    private const val BOLT_ASPECT = 0.5483f
    private const val LOGO_TARGET_SIZE_DP = 170f
    private const val LOGO_SCREEN_RATIO = 0.42f
    private const val LOGO_PATH =
        "M820,218L813,227L813,267L819,274L860,274L863,269L868,266L868,232L866,230L866,225L860,218L851,218L847,214L831,214L827,218Z M601,76L559,76L554,71L531,71L525,76L513,76L510,83L499,83L497,85L496,91L491,91L488,98L483,98L483,104L477,106L477,112L471,113L468,116L468,272L517,272L519,270L519,123L543,121L601,122L604,118L604,79Z M290,67L287,71L284,71L278,78L277,96L282,102L282,230L288,231L289,241L302,242L303,256L316,257L317,272L419,272L420,257L433,256L434,242L447,241L447,231L456,229L455,114L456,103L460,98L459,77L454,71L451,71L449,67L428,67L424,72L415,72L408,77L407,81L403,85L403,104L406,107L406,213L392,215L393,222L391,229L345,229L343,227L343,214L330,213L330,106L334,102L334,83L329,79L330,77L327,76L323,71L314,71L311,67Z M831,21L826,21L811,29L802,29L797,25L794,25L791,27L791,33L784,40L779,40L777,38L772,40L772,53L767,59L765,59L765,53L763,51L760,51L754,43L754,30L746,31L738,29L732,25L723,15L720,15L717,17L717,33L715,39L710,45L705,47L705,52L710,54L715,59L717,64L716,67L713,65L700,67L697,63L693,62L674,62L666,68L644,67L642,71L637,71L632,74L631,79L627,82L627,92L630,95L631,109L629,111L617,112L617,127L615,130L603,130L603,229L617,231L617,244L629,244L631,258L645,259L645,272L755,272L755,259L769,258L770,245L783,244L783,232L785,230L797,230L797,130L784,129L784,113L780,110L783,106L784,98L789,98L790,94L797,89L806,89L810,91L813,88L812,81L816,73L823,67L832,66L834,64L834,60L828,54L826,48L826,38L831,26Z M83,7L81,8L80,12L69,13L67,15L67,19L62,20L59,26L56,25L54,28L52,28L49,31L49,35L43,39L43,43L38,45L37,57L33,58L30,61L30,71L25,73L24,75L24,117L19,118L17,122L12,125L12,129L6,133L7,151L12,153L12,158L17,163L22,163L25,168L43,168L46,163L50,163L56,157L56,153L61,150L62,141L70,149L75,150L75,350L122,350L123,271L227,272L227,257L242,256L242,237L257,236L258,218L271,216L271,113L259,112L257,97L243,96L242,90L240,89L240,76L220,75L219,67L215,64L214,59L209,56L209,53L206,52L201,46L195,46L193,41L187,36L183,36L182,32L179,29L168,29L160,20L156,20L154,16L137,16L133,12L124,12L120,7Z"

    private val cachedLogoPath: Path? by lazy {
        try {
            PathParser.createPathFromPathData(LOGO_PATH)
        } catch (_: Exception) {
            null
        }
    }

    private fun buildCrossPolygon(): FloatArray {
        val half = CROSS_THICKNESS * 0.5f
        val raw = floatArrayOf(
            0.5f - half, 0f,
            0.5f + half, 0f,
            0.5f + half, 0.5f - half,
            1f, 0.5f - half,
            1f, 0.5f + half,
            0.5f + half, 0.5f + half,
            0.5f + half, 1f,
            0.5f - half, 1f,
            0.5f - half, 0.5f + half,
            0f, 0.5f + half,
            0f, 0.5f - half,
            0.5f - half, 0.5f - half,
        )
        val s = (1.0 / sqrt(2.0)).toFloat()
        val sSq = s * s
        val out = FloatArray(raw.size)
        for (i in raw.indices step 2) {
            val dx = raw[i] - 0.5f
            val dy = raw[i + 1] - 0.5f
            out[i] = 0.5f + (dx - dy) * sSq
            out[i + 1] = 0.5f + (dx + dy) * sSq
        }
        return out
    }

    private fun resamplePolygon(pts: FloatArray, count: Int): FloatArray {
        val vertexCount = pts.size / 2
        val segLengths = FloatArray(vertexCount)
        var total = 0f
        for (i in 0 until vertexCount) {
            val next = (i + 1) % vertexCount
            val len = hypot(pts[next * 2] - pts[i * 2], pts[next * 2 + 1] - pts[i * 2 + 1])
            segLengths[i] = len
            total += len
        }

        val out = FloatArray(count * 2)
        val step = total / count
        var seg = 0
        var acc = 0f

        for (i in 0 until count) {
            val dist = i * step
            while (acc + segLengths[seg] < dist && seg < vertexCount - 1) {
                acc += segLengths[seg]
                seg++
            }
            val t = if (segLengths[seg] > 0f) (dist - acc) / segLengths[seg] else 0f
            val next = (seg + 1) % vertexCount
            val x1 = pts[seg * 2]
            val y1 = pts[seg * 2 + 1]
            out[i * 2] = x1 + (pts[next * 2] - x1) * t
            out[i * 2 + 1] = y1 + (pts[next * 2 + 1] - y1) * t
        }
        return out
    }

    fun shiftLayoutY(layout: ShapeLayout, dy: Float) {
        layout.centerY += dy
        for (i in layout.slots.indices) {
            layout.slots[i].y += dy
        }
    }

    fun buildCrossLayout(count: Int, w: Float, h: Float): ShapeLayout {
        val size = min(h * FORMATION_HEIGHT_RATIO, w * 0.52f)
        val ox = (w - size) * 0.5f
        val oy = (h - size) * 0.5f
        val resampled = resamplePolygon(buildCrossPolygon(), count)
        val slots = ArrayList<Slot>(count)
        for (order in 0 until count) {
            slots.add(
                Slot(
                    x = ox + resampled[order * 2] * size,
                    y = oy + resampled[order * 2 + 1] * size,
                    comp = 0,
                    order = order,
                ),
            )
        }
        return ShapeLayout(
            slots = slots,
            centerX = ox + size * 0.5f,
            centerY = oy + size * 0.5f,
            height = size,
        )
    }

    fun buildBoltLayout(count: Int, widthDp: Float, heightDp: Float): ShapeLayout {
        val size = min(heightDp * FORMATION_HEIGHT_RATIO, (widthDp * 0.62f) / BOLT_ASPECT)
        val boltW = size * BOLT_ASPECT
        val ox = (widthDp - boltW) * 0.5f
        val oy = (heightDp - size) * 0.5f
        val raw = floatArrayOf(
            0.72f * boltW, 0.00f * size,
            0.24f * boltW, 0.52f * size,
            0.54f * boltW, 0.52f * size,
            0.28f * boltW, 1.00f * size,
            0.76f * boltW, 0.48f * size,
            0.46f * boltW, 0.48f * size,
        )
        val resampled = resamplePolygon(raw, count)
        val slots = ArrayList<Slot>(count)
        for (order in 0 until count) {
            slots.add(
                Slot(
                    x = ox + resampled[order * 2],
                    y = oy + resampled[order * 2 + 1],
                    comp = 0,
                    order = order,
                ),
            )
        }
        return ShapeLayout(
            slots = slots,
            centerX = ox + boltW * 0.5f,
            centerY = oy + size * 0.5f,
            height = size,
        )
    }

    fun buildLogoLayout(count: Int, widthDp: Float, heightDp: Float): ShapeLayout {
        val sourcePath = cachedLogoPath
        if (sourcePath == null || count <= 0 || widthDp <= 0f || heightDp <= 0f) {
            return buildCrossLayout(count, widthDp, heightDp)
        }
        val path = Path(sourcePath)
        val bounds = RectF()
        path.computeBounds(bounds, true)
        if (bounds.width() <= 0f || bounds.height() <= 0f) {
            return buildCrossLayout(count, widthDp, heightDp)
        }

        val size = min(LOGO_TARGET_SIZE_DP, min(widthDp, heightDp) * LOGO_SCREEN_RATIO)
        val cx = widthDp * 0.5f
        val cy = heightDp * 0.5f
        val scale = size / max(bounds.width(), bounds.height())
        val matrix = Matrix().apply {
            postTranslate(-bounds.centerX(), -bounds.centerY())
            postScale(scale, scale)
            postTranslate(cx, cy)
        }
        path.transform(matrix)

        val contourLengths = ArrayList<Float>()
        val measure = PathMeasure(path, false)
        var totalLength = 0f
        do {
            val len = measure.length
            if (len > 0f) {
                contourLengths.add(len)
                totalLength += len
            }
        } while (measure.nextContour())

        if (contourLengths.isEmpty() || totalLength <= 0f) {
            return buildCrossLayout(count, widthDp, heightDp)
        }

        val counts = IntArray(contourLengths.size)
        var sumCounts = 0
        var longestIndex = 0
        for (i in contourLengths.indices) {
            if (contourLengths[i] > contourLengths[longestIndex]) longestIndex = i
            val c = (contourLengths[i] / totalLength * count).toInt().coerceAtLeast(3)
            counts[i] = c
            sumCounts += c
        }
        counts[longestIndex] = max(1, counts[longestIndex] + (count - sumCounts))

        val pos = FloatArray(2)
        val samplingMeasure = PathMeasure(path, false)
        val slots = ArrayList<Slot>(count)
        var contourIdx = 0
        do {
            val len = samplingMeasure.length
            if (len <= 0f) continue
            if (contourIdx >= counts.size) break
            val contourCount = counts[contourIdx]
            if (contourCount > 0) {
                val step = len / contourCount
                for (order in 0 until contourCount) {
                    samplingMeasure.getPosTan(order * step, pos, null)
                    slots.add(
                        Slot(
                            x = pos[0],
                            y = pos[1],
                            comp = contourIdx,
                            order = order,
                        ),
                    )
                }
            }
            contourIdx++
        } while (samplingMeasure.nextContour())

        if (slots.isEmpty()) {
            return buildCrossLayout(count, widthDp, heightDp)
        }
        return ShapeLayout(
            slots = slots,
            centerX = cx,
            centerY = cy,
            height = bounds.height() * scale,
        )
    }

    fun buildStaticLayout(shape: ParticleShape, count: Int, widthDp: Float, heightDp: Float): ShapeLayout =
        when (shape) {
            ParticleShape.CROSS -> buildCrossLayout(count, widthDp, heightDp)
            ParticleShape.BOLT -> buildBoltLayout(count, widthDp, heightDp)
            ParticleShape.LOGO -> buildLogoLayout(count, widthDp, heightDp)
            else -> buildCrossLayout(count, widthDp, heightDp)
        }

    private class PairDist(val p: Int, val s: Int, val d: Float)

    fun matchSlots(particles: List<Particle>, slots: List<Slot>): IntArray {
        val pairs = ArrayList<PairDist>(particles.size * slots.size)
        for (p in particles.indices) {
            val px = particles[p].x
            val py = particles[p].y
            for (s in slots.indices) {
                pairs.add(PairDist(p, s, hypot(px - slots[s].x, py - slots[s].y)))
            }
        }
        pairs.sortBy { it.d }

        val assigned = IntArray(particles.size) { -1 }
        val usedSlots = BooleanArray(slots.size)
        val target = min(particles.size, slots.size)
        var matched = 0

        for (i in pairs.indices) {
            if (matched == target) break
            val pair = pairs[i]
            if (assigned[pair.p] == -1 && !usedSlots[pair.s]) {
                assigned[pair.p] = pair.s
                usedSlots[pair.s] = true
                matched++
            }
        }
        return assigned
    }

    fun selectNearestMembers(
        particles: List<Particle>,
        memberLimit: Int,
        cx: Float,
        cy: Float,
        outMembers: MutableList<Particle>,
    ): List<Particle> {
        outMembers.clear()
        if (particles.isEmpty()) return outMembers

        val targetCount = min(memberLimit, particles.size)
        val rankedIndices = Array(particles.size) { it }
        rankedIndices.sortWith { a, b ->
            val da = (particles[a].x - cx) * (particles[a].x - cx) + (particles[a].y - cy) * (particles[a].y - cy)
            val db = (particles[b].x - cx) * (particles[b].x - cx) + (particles[b].y - cy) * (particles[b].y - cy)
            da.compareTo(db)
        }

        val chosen = BooleanArray(particles.size)
        for (i in 0 until targetCount) {
            chosen[rankedIndices[i]] = true
        }
        for (i in particles.indices) {
            val p = particles[i]
            p.isMember = chosen[i]
            p.burstEnergy = 0f
            if (p.isMember) outMembers.add(p)
        }
        return outMembers
    }

    fun assignRingOrder(
        members: List<Particle>,
        cx: Float,
        cy: Float,
        startAngle: Float,
    ) {
        val sorted = ArrayList<Pair<Particle, Float>>(members.size)
        for (i in members.indices) {
            val p = members[i]
            val a = (atan2(p.y - cy, p.x - cx) - startAngle + TWO_PI * 2f) % TWO_PI
            sorted.add(p to a)
        }
        sorted.sortBy { it.second }
        for (idx in sorted.indices) {
            sorted[idx].first.ring = idx
        }
    }

    fun fillRingSlots(
        out: FloatArray,
        count: Int,
        cx: Float,
        cy: Float,
        radius: Float,
        angle: Float,
    ): FloatArray {
        val buf = if (out.size == count * 2) out else FloatArray(count * 2)
        for (i in 0 until count) {
            val a = (i.toFloat() / count.toFloat()) * TWO_PI + angle
            buf[i * 2] = cx + cos(a) * radius
            buf[i * 2 + 1] = cy + sin(a) * radius
        }
        return buf
    }
}