package com.pasteleslestir.oyun

import kotlin.math.abs

/** Tekrarlanabilir rastgele sayı üreteci (aynı seviye her seferinde aynı dizilimle gelsin). */
class Rng(seed: Long) {
    private var x: Int = ((seed * 2654435761L) xor 0x9E3779B9L).toInt().let { if (it == 0) 1 else it }
    fun next(): Int {
        var v = x
        v = v xor (v shl 13)
        v = v xor (v ushr 17)
        v = v xor (v shl 5)
        x = v
        return v
    }
    fun int(n: Int): Int = Math.floorMod(next(), n)
    fun float(): Float = (next() ushr 8) / 16777216f
}

/** Bir taşın konumu. x, y yarım taş biriminde (bir taş 2x2 birim kaplar), z kat. */
data class Pos(val x: Int, val y: Int, val z: Int)

object Board {

    private val shapes = arrayOf("rect", "diamond", "oval", "cross", "hourglass", "frame", "arch", "x", "twin", "random")

    private fun mask(shape: String, w: Int, h: Int, r: Rng): Array<BooleanArray> {
        val m = Array(h) { BooleanArray(w) }
        val cx = (w - 1) / 2f
        val cy = (h - 1) / 2f
        for (y in 0 until h) for (x in 0 until w) {
            val dx = abs(x - cx) / maxOf(cx, 0.5f)
            val dy = abs(y - cy) / maxOf(cy, 0.5f)
            m[y][x] = when (shape) {
                "diamond" -> dx + dy <= 1.15f
                "oval" -> dx * dx + dy * dy <= 1.2f
                "cross" -> dx <= 0.45f || dy <= 0.45f
                "hourglass" -> dx <= 0.25f + 0.85f * dy
                "frame" -> dx > 0.5f || dy > 0.5f || (dx < 0.2f && dy < 0.2f)
                "arch" -> !(dx < 0.45f && y > h * 0.55f)
                "x" -> abs(dx - dy) < 0.42f || (dx < 0.3f && dy < 0.3f)
                "twin" -> dx > 0.18f
                else -> true
            }
        }
        if (shape == "random") {
            for (y in 0 until h) for (x in 0 until (w + 1) / 2) {
                if (r.float() < 0.22f) { m[y][x] = false; m[y][w - 1 - x] = false }
            }
        }
        return m
    }

    fun targetTiles(level: Int): Int {
        val k = level % Regions.LEVELS_PER_REGION
        val reg = level / Regions.LEVELS_PER_REGION
        return 16 + Math.round(k * 84f / 14f) + minOf(reg, 6) * 4
    }

    private fun layersFor(level: Int): Int {
        val k = level % Regions.LEVELS_PER_REGION
        val reg = level / Regions.LEVELS_PER_REGION
        return minOf(4, 1 + (k / 14f * 2.6f + 0.45f).toInt() + if (reg >= 5) 1 else 0)
    }

    private fun stack(base: List<Pos>, layers: Int, style: Int): MutableSet<Pos> {
        val tiles = base.toMutableSet()
        var cur = base
        for (z in 1 until layers) {
            val s = HashSet<Long>()
            for (p in cur) s.add(key(p.x, p.y))
            val pyramid = style == 0 || (style == 2 && z % 2 == 1)
            val nxt = ArrayList<Pos>()
            for (p in cur) {
                if (pyramid) {
                    if (key(p.x + 2, p.y) in s && key(p.x, p.y + 2) in s && key(p.x + 2, p.y + 2) in s) nxt.add(Pos(p.x + 1, p.y + 1, z))
                } else {
                    if (key(p.x - 2, p.y) in s && key(p.x + 2, p.y) in s && key(p.x, p.y - 2) in s && key(p.x, p.y + 2) in s) nxt.add(Pos(p.x, p.y, z))
                }
            }
            if (nxt.isEmpty()) break
            tiles.addAll(nxt)
            cur = nxt
        }
        return tiles
    }

    private fun key(x: Int, y: Int): Long = (x.toLong() shl 32) or (y.toLong() and 0xffffffffL)

    /** Seviyenin taş dizilimi (çift sayıda taş). */
    fun layout(level: Int): List<Pos> {
        val r = Rng(level * 7919L + 13L)
        val target = targetTiles(level)
        val layers = layersFor(level)
        val k = level % Regions.LEVELS_PER_REGION
        var best: List<Pos>? = null
        var bestD = Int.MAX_VALUE
        for (att in 0 until 60) {
            val shape = if (k == 0) "rect" else shapes[r.int(shapes.size)]
            val w = 3 + r.int(6)
            val h = maxOf(3, minOf(10, w + r.int(3) - 1))
            val m = mask(shape, w, h, r)
            val base = ArrayList<Pos>()
            for (y in 0 until h) for (x in 0 until w) if (m[y][x]) base.add(Pos(2 * x, 2 * y, 0))
            if (base.size < 6) continue
            val style = r.int(3)
            val t = stack(base, layers, style)
            val d = abs(t.size - target)
            if (d < bestD) { bestD = d; best = t.toList() }
            if (d <= 2) break
        }
        val tiles = best!!.sortedWith(compareBy({ it.z }, { it.y }, { it.x })).toMutableList()
        if (tiles.size % 2 == 1) {
            val top = tiles.maxOf { it.z }
            val cand = tiles.filter { it.z == top }
            tiles.remove(cand[cand.size / 2])
        }
        return tiles
    }

    private fun overlaps(a: Pos, b: Pos) = abs(a.x - b.x) < 2 && abs(a.y - b.y) < 2

    /** Seçilebilir (açık) taş: üstü kapalı değil ve en az bir yanı boş. */
    fun isFree(i: Int, pos: List<Pos>, alive: BooleanArray): Boolean {
        if (!alive[i]) return false
        val t = pos[i]
        var left = false
        var right = false
        for (j in pos.indices) {
            if (j == i || !alive[j]) continue
            val u = pos[j]
            if (u.z == t.z + 1 && overlaps(u, t)) return false
            if (u.z == t.z && abs(u.y - t.y) < 2) {
                if (u.x == t.x - 2) left = true
                if (u.x == t.x + 2) right = true
            }
        }
        return !(left && right)
    }

    /**
     * Taşları rastgele açık çiftler halinde "geriye doğru" çıkararak bir çözüm sırası bulur.
     * Bu çiftlere aynı desen verilirse bölümün en az bir çözümü olması garanti olur.
     */
    fun removalPairs(pos: List<Pos>, indices: List<Int>, r: Rng): List<IntArray>? {
        repeat(80) {
            val alive = BooleanArray(pos.size)
            for (i in indices) alive[i] = true
            val pairs = ArrayList<IntArray>()
            var ok = true
            var left = indices.size
            while (left > 0) {
                val free = indices.filter { alive[it] && isFree(it, pos, alive) }.toMutableList()
                if (free.size < 2) { ok = false; break }
                val a = free.removeAt(r.int(free.size))
                val b = free[r.int(free.size)]
                alive[a] = false; alive[b] = false
                pairs.add(intArrayOf(a, b))
                left -= 2
            }
            if (ok) return pairs
        }
        return null
    }

    /** Çiftlere desen ver: pairSymbols listesini karıştırıp sırayla dağıtır. */
    fun assign(size: Int, pairs: List<IntArray>, pairSymbols: MutableList<Int>, r: Rng): IntArray {
        for (i in pairSymbols.size - 1 downTo 1) {
            val j = r.int(i + 1)
            val t = pairSymbols[i]; pairSymbols[i] = pairSymbols[j]; pairSymbols[j] = t
        }
        val out = IntArray(size) { -1 }
        for ((n, p) in pairs.withIndex()) { out[p[0]] = pairSymbols[n]; out[p[1]] = pairSymbols[n] }
        return out
    }
}
