package com.pasteleslestir.oyun

import android.content.SharedPreferences

/** Oyuncu profili: yıldızlar, seviye ilerlemesi, temalar ve ses ayarı. */
class Profile(private val prefs: SharedPreferences?) {

    /** Harcanabilir yıldızlar (tema açmak için). */
    var stars = 0
        private set
    val unlocked = linkedSetOf("pastel", "gece")
    var themeId = "pastel"
        private set
    var soundOn = true
    /** Her seviyenin en iyi yıldızı (0 = çözülmedi). */
    val levelStars = IntArray(Regions.totalLevels)
    /** Bilgi kartı gösterilmiş bölgeler. */
    val seenInfo = HashSet<String>()
    /** En son çözülen Günün Bulmacası (gün numarası). */
    var dailyDone = -1
        private set

    init {
        load()
    }

    val theme: Theme get() = Themes.byId(themeId)

    fun isUnlocked(t: Theme) = t.cost == 0 || t.id in unlocked

    fun selectTheme(t: Theme): Boolean {
        if (!isUnlocked(t)) {
            if (stars < t.cost) return false
            stars -= t.cost
            unlocked.add(t.id)
        }
        themeId = t.id
        save()
        return true
    }

    fun isLevelOpen(level: Int): Boolean {
        if (level < 0 || level >= levelStars.size) return false
        if (!Regions.regionOf(level).ready) return false
        return level == 0 || levelStars[level - 1] > 0
    }

    fun isRegionOpen(r: Int): Boolean = isLevelOpen(r * Regions.LEVELS_PER_REGION)

    fun regionStars(r: Int): Int {
        var s = 0
        for (k in 0 until Regions.LEVELS_PER_REGION) s += levelStars[r * Regions.LEVELS_PER_REGION + k]
        return s
    }

    val totalLevelStars: Int get() = levelStars.sum()

    /** İlk açık ama çözülmemiş seviye. */
    fun nextLevel(): Int {
        for (i in levelStars.indices) {
            if (!isLevelOpen(i)) return maxOf(0, i - 1)
            if (levelStars[i] == 0) return i
        }
        return levelStars.size - 1
    }

    class Win(val stars: Int, val earned: Int, val improved: Boolean)

    /** Seviye bitince: sadece önceki en iyiyi aşan yıldızlar kazanılır. */
    fun onWin(level: Int, s: Int): Win {
        val prev = levelStars[level]
        val earned = maxOf(0, s - prev)
        if (s > prev) levelStars[level] = s
        stars += earned
        save()
        return Win(s, earned, s > prev)
    }

    /** Günün Bulmacası çözülünce: günde bir kez +2 yıldız. */
    fun onDailyWin(day: Int): Int {
        if (dailyDone == day) return 0
        dailyDone = day
        stars += 2
        save()
        return 2
    }

    /** Bölgenin desenleri koleksiyonda açık mı (bölgenin ilk bölümü çözüldüyse). */
    fun regionCollected(r: Int): Boolean = levelStars[r * Regions.LEVELS_PER_REGION] > 0

    fun markInfoSeen(id: String) {
        seenInfo.add(id)
        save()
    }

    fun save() {
        val p = prefs ?: return
        p.edit()
            .putInt("pr_stars", stars)
            .putString("pr_unlocked", unlocked.joinToString(","))
            .putString("pr_theme", themeId)
            .putBoolean("pr_sound", soundOn)
            .putString("pr_levels", levelStars.joinToString(""))
            .putString("pr_info", seenInfo.joinToString(","))
            .putInt("pr_daily", dailyDone)
            .apply()
    }

    private fun load() {
        val p = prefs ?: return
        stars = p.getInt("pr_stars", 0)
        p.getString("pr_unlocked", null)?.split(",")?.filter { it.isNotBlank() }?.let { unlocked.addAll(it) }
        themeId = Themes.byId(p.getString("pr_theme", "pastel")).id
        if (!isUnlocked(Themes.byId(themeId))) themeId = "pastel"
        soundOn = p.getBoolean("pr_sound", true)
        p.getString("pr_levels", null)?.forEachIndexed { i, c ->
            if (i < levelStars.size) levelStars[i] = (c - '0').coerceIn(0, 3)
        }
        dailyDone = p.getInt("pr_daily", -1)
        p.getString("pr_info", null)?.split(",")?.filter { it.isNotBlank() }?.let { seenInfo.addAll(it) }
    }
}

/** Bugünün numarası (yerel saatle, 1970'ten beri gün). */
fun todayNumber(): Int {
    val now = System.currentTimeMillis()
    val off = java.util.TimeZone.getDefault().getOffset(now)
    return ((now + off) / 86_400_000L).toInt()
}

/** Günün Bulmacası için seviye: açık bölgelerden, orta-zor bir bölüm. */
fun dailyLevel(day: Int, profile: Profile): Int {
    val ready = Regions.all.indices.filter { Regions.all[it].ready && profile.isRegionOpen(it) }.ifEmpty { listOf(0) }
    val r = ready[Math.floorMod(day * 7, ready.size)]
    val k = 6 + Math.floorMod(day * 5, 8)
    return r * Regions.LEVELS_PER_REGION + k
}

fun formatTime(ms: Long): String {
    val total = ms / 1000
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}
