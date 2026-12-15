package com.pasteleslestir.oyun

import android.content.SharedPreferences

/** Bir seviyenin oyun durumu. */
class Game {

    companion object {
        const val HINTS = 3
        const val SHUFFLES = 2
        const val UNDOS = 5
    }

    var level = -1
        private set
    var pos: List<Pos> = emptyList()
        private set
    var sym = IntArray(0)
        private set
    var alive = BooleanArray(0)
        private set
    var names: List<String> = emptyList()
        private set
    private val history = ArrayList<IntArray>()

    var hintsLeft = HINTS
    var shufflesLeft = SHUFFLES
    var undosLeft = UNDOS
    var usedHints = 0
    var usedShuffles = 0
    var elapsedMs = 0L
    /** Günün Bulmacası ise o günün numarası (yoksa -1). */
    var daily = -1
        private set

    val hasGame get() = level >= 0 && pos.isNotEmpty()
    val remaining get() = alive.count { it }
    val total get() = pos.size
    val won get() = hasGame && remaining == 0
    val canUndo get() = history.isNotEmpty() && undosLeft > 0

    fun start(level: Int, dailyDay: Int = -1) {
        this.level = level
        daily = dailyDay
        pos = Board.layout(level)
        val r = Rng(level * 31L + System.nanoTime() % 100000)
        val all = pos.indices.toList()
        val pairs = Board.removalPairs(pos, all, r) ?: Board.removalPairs(pos, all, Rng(level.toLong()))!!
        names = Regions.symbolsFor(level, pairs.size)
        val ps = MutableList(pairs.size) { it % names.size }
        sym = Board.assign(pos.size, pairs, ps, r)
        alive = BooleanArray(pos.size) { true }
        history.clear()
        hintsLeft = HINTS; shufflesLeft = SHUFFLES; undosLeft = UNDOS
        usedHints = 0; usedShuffles = 0; elapsedMs = 0L
    }

    fun clear() {
        level = -1
        daily = -1
        pos = emptyList()
    }

    fun isFree(i: Int) = Board.isFree(i, pos, alive)

    fun freeTiles(): List<Int> = pos.indices.filter { alive[it] && isFree(it) }

    /** İki taş eşleşebilir mi? */
    fun canMatch(a: Int, b: Int) = a != b && alive[a] && alive[b] && sym[a] == sym[b] && isFree(a) && isFree(b)

    fun match(a: Int, b: Int) {
        alive[a] = false
        alive[b] = false
        history.add(intArrayOf(a, b))
    }

    /** Son eşleşmeyi geri alır; geri gelen çifti döndürür. */
    fun undo(): IntArray? {
        if (!canUndo) return null
        val p = history.removeAt(history.size - 1)
        alive[p[0]] = true
        alive[p[1]] = true
        undosLeft--
        return p
    }

    /** Şu an yapılabilecek bir eşleşme (yoksa null). */
    fun findPair(): IntArray? {
        val seen = HashMap<Int, Int>()
        for (i in freeTiles()) {
            val o = seen[sym[i]]
            if (o != null) return intArrayOf(o, i)
            seen[sym[i]] = i
        }
        return null
    }

    fun useHint(): IntArray? {
        if (hintsLeft <= 0) return null
        val p = findPair() ?: return null
        hintsLeft--
        usedHints++
        return p
    }

    /** Kalan taşların desenlerini, yine çözülebilir olacak şekilde yeniden dağıtır. */
    fun shuffle(free: Boolean = false): Boolean {
        if (!free && shufflesLeft <= 0) return false
        val rest = pos.indices.filter { alive[it] }
        if (rest.size < 2) return false
        val r = Rng(System.nanoTime())
        val pairs = Board.removalPairs(pos, rest, r) ?: return false
        // Kalan desenleri çiftler halinde topla
        val count = HashMap<Int, Int>()
        for (i in rest) count[sym[i]] = (count[sym[i]] ?: 0) + 1
        val ps = ArrayList<Int>()
        for ((s, c) in count) repeat(c / 2) { ps.add(s) }
        val out = Board.assign(pos.size, pairs, ps, r)
        for (i in rest) sym[i] = out[i]
        if (!free) { shufflesLeft--; usedShuffles++ }
        return true
    }

    /** Kazanılan yıldız (1-3). */
    fun starsEarned(): Int = when {
        usedShuffles == 0 && usedHints <= 1 -> 3
        usedShuffles <= 1 && usedHints <= 3 -> 2
        else -> 1
    }

    // ---------------- Kayıt ----------------

    fun save(p: SharedPreferences) {
        if (!hasGame || won) {
            p.edit().remove("g_level").apply()
            return
        }
        p.edit()
            .putInt("g_level", level)
            .putString("g_sym", sym.joinToString(","))
            .putString("g_alive", alive.joinToString("") { if (it) "1" else "0" })
            .putString("g_hist", history.joinToString(";") { "${it[0]},${it[1]}" })
            .putString("g_cnt", "$hintsLeft,$shufflesLeft,$undosLeft,$usedHints,$usedShuffles")
            .putLong("g_time", elapsedMs)
            .putInt("g_daily", daily)
            .apply()
    }

    fun load(p: SharedPreferences) {
        val lv = p.getInt("g_level", -1)
        if (lv < 0 || lv >= Regions.totalLevels || !Regions.regionOf(lv).ready) return
        try {
            val ps = Board.layout(lv)
            val s = p.getString("g_sym", "")!!.split(",").map { it.toInt() }.toIntArray()
            val a = p.getString("g_alive", "")!!.map { it == '1' }.toBooleanArray()
            if (s.size != ps.size || a.size != ps.size) return
            val pairs = ps.size / 2
            level = lv
            pos = ps
            sym = s
            alive = a
            names = Regions.symbolsFor(lv, pairs)
            history.clear()
            p.getString("g_hist", "")!!.split(";").filter { it.isNotBlank() }.forEach {
                val q = it.split(",")
                history.add(intArrayOf(q[0].toInt(), q[1].toInt()))
            }
            val c = p.getString("g_cnt", "")!!.split(",").map { it.toInt() }
            hintsLeft = c[0]; shufflesLeft = c[1]; undosLeft = c[2]; usedHints = c[3]; usedShuffles = c[4]
            elapsedMs = p.getLong("g_time", 0L)
            daily = p.getInt("g_daily", -1)
        } catch (e: Exception) {
            clear()
        }
    }
}
