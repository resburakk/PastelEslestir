package com.pasteleslestir.oyun

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class GameView(
    context: Context,
    private val game: Game,
    private val profile: Profile,
    private val sounds: Sounds?,
    private val onSave: () -> Unit
) : View(context) {

    var onThemeChanged: (() -> Unit)? = null
    /** Geri tuşunun oyun tarafından karşılanıp karşılanmayacağı. */
    var onBackStateChanged: ((Boolean) -> Unit)? = null

    private enum class Screen { HOME, LEVELS, PLAY, COLLECTION }
    private enum class Panel { NONE, THEMES, WIN, STUCK, INFO }

    private var screen = Screen.HOME
    private var region = 0

    // ---------- Yerleşim ----------
    private var areaLeft = 0f
    private var areaTop = 0f
    private var areaW = 0f
    private var areaH = 0f
    private var margin = 0f
    private var btn = 0f
    private val leftBtn = RectF()
    private val soundRect = RectF()
    private val themeRect = RectF()
    private var barBottom = 0f

    // Tahta
    private var tw = 0f
    private var th = 0f
    private var shift = 0f
    private var ext = 0f
    private var bx0 = 0f
    private var by0 = 0f
    private var minX = 0
    private var minY = 0
    private var maxZ = 0
    private var boardTop = 0f
    private var boardBottom = 0f
    private var order: List<Int> = emptyList()
    private var actTop = 0f
    private var actH = 0f
    private val actRects = Array(3) { RectF() }

    // ---------- Boyalar ----------
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val artPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val artLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, 700, false)
    }
    private val tmp = RectF()
    private val hit = RectF()
    private val path = Path()

    // ---------- Oyun anlık durumu ----------
    private var selected = -1
    private var hintPair: IntArray? = null
    private var hintT = 0f
    private var hintAnim: ValueAnimator? = null
    private val fading = HashMap<Int, Float>()      // kaybolan taşlar -> 0..1
    private var shakeTile = -1
    private var shakeT = 1f
    private var bannerText: String? = null
    private var bannerT = 1f
    private var bannerAnim: ValueAnimator? = null
    private var combo = 0
    private var lastMatchAt = 0L

    // Süre
    private var running = false
    private var lastTick = 0L
    private val ticker = object : Runnable {
        override fun run() {
            tick()
            if (running) postDelayed(this, 500)
        }
    }

    // Ana sayfa kaydırma
    private var scrollY = 0f
    private var maxScroll = 0f
    private var downX = 0f
    private var downY = 0f
    private var downScroll = 0f
    private var dragging = false
    private val homeButtons = mutableListOf<Btn>()

    // ---------- Paneller ----------
    private var panel = Panel.NONE
    private var panelT = 0f
    private var panelAnim: ValueAnimator? = null
    private class Btn(val rect: RectF, val action: () -> Unit)
    private val panelButtons = mutableListOf<Btn>()
    private var panelMsg: String? = null
    private var panelMsgColor = 0
    private var panelMsgT = 1f
    private var lastWin: Profile.Win? = null
    private var infoRegion = 0
    private var winStarsT = 0f

    init {
        isHapticFeedbackEnabled = true
        Palette.theme = profile.theme
        sounds?.enabled = profile.soundOn
        if (game.hasGame) {
            region = game.level / Regions.LEVELS_PER_REGION
        }
    }

    // =====================================================================
    // Yaşam döngüsü
    // =====================================================================

    fun onHostResume() {
        running = true
        lastTick = System.nanoTime()
        removeCallbacks(ticker)
        postDelayed(ticker, 500)
        updateBack()
    }

    fun onHostPause() {
        tick()
        running = false
        removeCallbacks(ticker)
    }

    private fun tick() {
        val now = System.nanoTime()
        val dt = (now - lastTick) / 1_000_000
        lastTick = now
        if (screen == Screen.PLAY && panel == Panel.NONE && game.hasGame && !game.won && dt in 0..5000) {
            val before = game.elapsedMs / 1000
            game.elapsedMs += dt
            if (game.elapsedMs / 1000 != before) invalidate()
        }
    }

    // =====================================================================
    // Yerleşim
    // =====================================================================

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        computeLayout()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        computeLayout()
    }

    private fun computeLayout() {
        areaLeft = paddingLeft.toFloat()
        areaTop = paddingTop.toFloat()
        areaW = (width - paddingLeft - paddingRight).toFloat()
        areaH = (height - paddingTop - paddingBottom).toFloat()
        if (areaW <= 0f || areaH <= 0f) return
        margin = areaW * 0.04f
        btn = min(areaW * 0.115f, areaH * 0.065f)
        val cy = areaTop + margin + btn / 2f
        leftBtn.set(areaLeft + margin, cy - btn / 2f, areaLeft + margin + btn, cy + btn / 2f)
        val r = areaLeft + areaW - margin
        themeRect.set(r - btn, cy - btn / 2f, r, cy + btn / 2f)
        soundRect.set(themeRect.left - btn * 1.25f, themeRect.top, themeRect.left - btn * 0.25f, themeRect.bottom)
        barBottom = leftBtn.bottom + margin * 0.6f

        actH = min(areaH * 0.1f, areaW * 0.2f)
        actTop = areaTop + areaH - margin - actH
        val aw = (areaW - margin * 2f - margin * 2f) / 3f
        for (k in 0 until 3) {
            val l = areaLeft + margin + k * (aw + margin)
            actRects[k].set(l, actTop, l + aw, actTop + actH)
        }
        boardTop = barBottom + areaH * 0.055f
        boardBottom = actTop - margin * 0.8f
        layoutBoard()
    }

    /** Taş boyutlarını tahtaya göre ayarlar. */
    private fun layoutBoard() {
        if (!game.hasGame || areaW <= 0f) return
        val pos = game.pos
        minX = pos.minOf { it.x }; minY = pos.minOf { it.y }
        val maxX = pos.maxOf { it.x } + 2
        val maxY = pos.maxOf { it.y } + 2
        maxZ = pos.maxOf { it.z }
        val spanX = (maxX - minX) / 2f
        val spanY = (maxY - minY) / 2f
        val aspect = 1.24f
        val availW = areaW - margin * 1.2f
        val availH = boardBottom - boardTop
        val kx = spanX + 0.1f + maxZ * 0.09f
        val ky = spanY * aspect + 0.1f + maxZ * 0.09f
        tw = min(min(availW / kx, availH / ky), areaW * 0.22f)
        th = tw * aspect
        shift = tw * 0.09f
        ext = tw * 0.1f
        val bw = spanX * tw + ext + maxZ * shift
        val bh = spanY * th + ext + maxZ * shift
        bx0 = areaLeft + (areaW - bw) / 2f + maxZ * shift
        by0 = boardTop + (availH - bh) / 2f + maxZ * shift
        order = pos.indices.sortedWith(compareBy({ pos[it].z }, { pos[it].y }, { pos[it].x }))
    }

    private fun tileLeft(i: Int): Float {
        val p = game.pos[i]
        return bx0 + (p.x - minX) / 2f * tw - p.z * shift
    }

    private fun tileTop(i: Int): Float {
        val p = game.pos[i]
        return by0 + (p.y - minY) / 2f * th - p.z * shift
    }

    // =====================================================================
    // Çizim
    // =====================================================================

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Palette.background)
        if (areaW <= 0f) computeLayout()
        if (areaW <= 0f) return
        when (screen) {
            Screen.HOME -> drawHome(canvas)
            Screen.LEVELS -> drawLevels(canvas)
            Screen.PLAY -> drawPlay(canvas)
            Screen.COLLECTION -> drawCollection(canvas)
        }
        drawBanner(canvas)
        panelButtons.clear()
        if (panel != Panel.NONE && panelT > 0f) drawPanel(canvas)
    }

    private fun drawTopButtons(canvas: Canvas, back: Boolean) {
        if (back) {
            drawRoundButton(canvas, leftBtn)
            drawBackIcon(canvas, leftBtn)
        }
        drawRoundButton(canvas, soundRect)
        drawSoundIcon(canvas, soundRect, profile.soundOn)
        drawRoundButton(canvas, themeRect)
        drawThemeIcon(canvas, themeRect)
    }

    private fun drawStarPill(canvas: Canvas, cx: Float, cy: Float, value: Int) {
        val pillH = btn * 0.78f
        textPaint.textSize = pillH * 0.5f
        textPaint.textAlign = Paint.Align.LEFT
        val label = value.toString()
        val tw2 = textPaint.measureText(label)
        val starR = pillH * 0.27f
        val inner = starR * 2f + pillH * 0.18f + tw2
        val pillW = inner + pillH * 0.8f
        paint.color = Palette.emptyCell
        tmp.set(cx - pillW / 2f, cy - pillH / 2f, cx + pillW / 2f, cy + pillH / 2f)
        canvas.drawRoundRect(tmp, pillH / 2f, pillH / 2f, paint)
        val startX = cx - inner / 2f
        drawStar(canvas, startX + starR, cy, starR, Palette.gold)
        textPaint.color = Palette.text
        canvas.drawText(label, startX + starR * 2f + pillH * 0.18f, cy + textPaint.textSize * 0.36f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
    }

    // ---------------- Ana sayfa (bölgeler) ----------------

    private fun drawHome(canvas: Canvas) {
        homeButtons.clear()
        val cx = areaLeft + areaW / 2f
        val cardW = areaW - margin * 2f
        val cardH = min(areaH * 0.1f, areaW * 0.2f)
        val gap = margin * 0.6f
        val headH = areaH * 0.05f

        canvas.save()
        canvas.clipRect(areaLeft, barBottom, areaLeft + areaW, areaTop + areaH + paddingBottom)
        canvas.translate(0f, -scrollY)

        var y = barBottom + areaH * 0.01f
        // Başlık
        textPaint.color = Palette.text
        textPaint.textSize = fitText("Pastel Eşleştir", areaW * 0.8f, areaW * 0.09f)
        canvas.drawText("Pastel Eşleştir", cx, y + textPaint.textSize, textPaint)
        y += textPaint.textSize * 1.35f
        textPaint.color = Palette.textSoft
        textPaint.textSize = areaW * 0.04f
        canvas.drawText("Türkiye'den Türk dünyasına bir eşleştirme yolculuğu", cx, y + textPaint.textSize, textPaint)
        y += textPaint.textSize * 2.2f

        // Oyna / devam et
        val playH = cardH * 0.8f
        val playRect = RectF(cx - areaW * 0.32f, y, cx + areaW * 0.32f, y + playH)
        val label = if (game.hasGame && !game.won) "Devam Et" else "Oyna"
        drawPill(canvas, playRect, label, playH * 0.38f, true)
        homeButtons.add(Btn(RectF(playRect)) { onPlayPressed() })
        y += playH * 1.35f
        // Günün Bulmacası ve Koleksiyon
        val smallH = cardH * 0.82f
        val half = (cardW - margin) / 2f
        val dRect = RectF(areaLeft + margin, y, areaLeft + margin + half, y + smallH)
        val cRect = RectF(dRect.right + margin, y, areaLeft + margin + cardW, y + smallH)
        val doneToday = profile.dailyDone == todayNumber()
        drawCard(canvas, dRect.left, dRect.top, dRect.right, dRect.bottom, smallH * 0.26f)
        drawCalendarIcon(canvas, dRect.left + smallH * 0.5f, dRect.centerY(), smallH * 0.24f, if (doneToday) Palette.textSoft else Palette.accent)
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = Palette.text
        textPaint.textSize = fitText("Günün Bulmacası", half - smallH * 1.05f, smallH * 0.22f)
        canvas.drawText("Günün Bulmacası", dRect.left + smallH * 0.92f, dRect.centerY() - smallH * 0.02f, textPaint)
        textPaint.color = if (doneToday) Palette.textSoft else Palette.gold
        textPaint.textSize = smallH * 0.18f
        canvas.drawText(if (doneToday) "Bugün çözüldü ✓" else "+2 yıldız", dRect.left + smallH * 0.92f, dRect.centerY() + smallH * 0.25f, textPaint)
        drawCard(canvas, cRect.left, cRect.top, cRect.right, cRect.bottom, smallH * 0.26f)
        Art.draw(canvas, "nazar", cRect.left + smallH * 0.22f, cRect.centerY() - smallH * 0.28f, smallH * 0.56f, Palette.card, artPaint, artLine)
        textPaint.color = Palette.text
        textPaint.textSize = fitText("Koleksiyon", half - smallH * 1.05f, smallH * 0.22f)
        canvas.drawText("Koleksiyon", cRect.left + smallH * 0.92f, cRect.centerY() - smallH * 0.02f, textPaint)
        textPaint.color = Palette.textSoft
        textPaint.textSize = smallH * 0.18f
        canvas.drawText("${collectedCount()} / ${allSymbols.size} desen", cRect.left + smallH * 0.92f, cRect.centerY() + smallH * 0.25f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        homeButtons.add(Btn(RectF(dRect)) { startDaily() })
        homeButtons.add(Btn(RectF(cRect)) { openCollection() })
        y += smallH + margin * 1.2f

        var lastPart = 0
        for ((i, r) in Regions.all.withIndex()) {
            if (r.part != lastPart) {
                lastPart = r.part
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.color = Palette.textSoft
                textPaint.textSize = headH * 0.5f
                val t = if (r.part == 1) "TÜRKİYE TURU" else "TÜRK DÜNYASI TURU"
                canvas.drawText(t, areaLeft + margin * 1.2f, y + headH * 0.62f, textPaint)
                textPaint.textAlign = Paint.Align.CENTER
                y += headH
            }
            val rect = RectF(areaLeft + margin, y, areaLeft + margin + cardW, y + cardH)
            drawRegionCard(canvas, i, r, rect)
            homeButtons.add(Btn(RectF(rect)) { onRegionPressed(i) })
            y += cardH + gap
        }
        y += margin * 2f
        canvas.restore()
        maxScroll = maxOf(0f, y - (areaTop + areaH))

        // Üst çubuk en üstte (kaydırmadan bağımsız)
        paint.color = Palette.background
        canvas.drawRect(0f, 0f, width.toFloat(), barBottom, paint)
        drawTopButtons(canvas, back = false)
        drawStarPill(canvas, (leftBtn.left + soundRect.left) / 2f + btn * 0.2f, leftBtn.centerY(), profile.stars)
    }

    private fun drawRegionCard(canvas: Canvas, i: Int, r: Region, rect: RectF) {
        val open = profile.isRegionOpen(i)
        val rad = rect.height() * 0.24f
        drawCard(canvas, rect.left, rect.top, rect.right, rect.bottom, rad)
        // Renk şeridi ve rozet
        val badge = rect.height() * 0.66f
        val bl = rect.left + rect.height() * 0.17f
        val bt = rect.centerY() - badge / 2f
        paint.color = if (r.ready) Palette.mix(Palette.card, r.color, 0.55f) else Palette.emptyCell
        tmp.set(bl, bt, bl + badge, bt + badge)
        canvas.drawRoundRect(tmp, badge * 0.28f, badge * 0.28f, paint)
        if (r.ready) {
            val s = badge * 0.86f
            Art.draw(canvas, r.symbols[0], bl + (badge - s) / 2f, bt + (badge - s) / 2f, s, Palette.card, artPaint, artLine, if (open) 255 else 140)
        } else {
            textPaint.color = Palette.textSoft
            textPaint.textSize = badge * 0.42f
            canvas.drawText((i + 1).toString(), bl + badge / 2f, bt + badge / 2f + textPaint.textSize * 0.36f, textPaint)
        }
        val tx = bl + badge + rect.height() * 0.2f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = if (r.ready) Palette.text else Palette.textSoft
        textPaint.textSize = rect.height() * 0.27f
        canvas.drawText(r.name, tx, rect.centerY() - rect.height() * 0.04f, textPaint)
        textPaint.textSize = rect.height() * 0.19f
        textPaint.color = Palette.textSoft
        val sub = when {
            !r.ready -> "Yakında"
            !open -> "Önceki bölgeyi bitir"
            else -> {
                var solved = 0
                for (k in 0 until Regions.LEVELS_PER_REGION) if (profile.levelStars[i * Regions.LEVELS_PER_REGION + k] > 0) solved++
                "$solved / ${Regions.LEVELS_PER_REGION} bölüm"
            }
        }
        canvas.drawText(sub, tx, rect.centerY() + rect.height() * 0.25f, textPaint)
        // Sağ: yıldız ya da kilit
        val rx = rect.right - rect.height() * 0.3f
        if (r.ready && open) {
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = Palette.text
            textPaint.textSize = rect.height() * 0.22f
            val st = "${profile.regionStars(i)}/${Regions.LEVELS_PER_REGION * 3}"
            canvas.drawText(st, rx, rect.centerY() + textPaint.textSize * 0.36f, textPaint)
            val w = textPaint.measureText(st)
            drawStar(canvas, rx - w - rect.height() * 0.16f, rect.centerY(), rect.height() * 0.11f, Palette.gold)
        } else {
            drawLock(canvas, rx - rect.height() * 0.12f, rect.centerY(), rect.height() * 0.16f, Palette.textSoft)
        }
        textPaint.textAlign = Paint.Align.CENTER
    }

    // ---------------- Koleksiyon ----------------

    /** Tüm desenler (bölge sırasıyla, tekrarsız) ve ait oldukları bölge. */
    private val allSymbols: List<Pair<String, Int>> by lazy {
        val seen = HashSet<String>()
        val out = ArrayList<Pair<String, Int>>()
        for ((i, r) in Regions.all.withIndex()) for (n in r.symbols) if (seen.add(n)) out.add(n to i)
        for (n in Regions.common) if (seen.add(n)) out.add(n to -1)
        out
    }

    private fun symbolOpen(region: Int): Boolean =
        if (region < 0) profile.levelStars.any { it > 0 } else profile.regionCollected(region)

    private fun collectedCount(): Int = allSymbols.count { symbolOpen(it.second) }

    private fun drawCollection(canvas: Canvas) {
        val cx = areaLeft + areaW / 2f
        canvas.save()
        canvas.clipRect(areaLeft, barBottom, areaLeft + areaW, areaTop + areaH + paddingBottom)
        canvas.translate(0f, -scrollY)
        var y = barBottom + areaH * 0.01f
        textPaint.color = Palette.textSoft
        textPaint.textSize = areaW * 0.04f
        canvas.drawText("Bir bölgenin ilk bölümünü bitirince desenleri buraya eklenir", cx, y + textPaint.textSize, textPaint)
        y += textPaint.textSize * 2.4f
        val cols = 5
        val cell = (areaW - margin * 2f) / cols
        val groups = ArrayList<Pair<String, List<Pair<String, Int>>>>()
        for ((i, r) in Regions.all.withIndex()) groups.add(r.name to allSymbols.filter { it.second == i })
        groups.add("Genel" to allSymbols.filter { it.second == -1 })
        for ((title, list) in groups) {
            if (list.isEmpty()) continue
            val open = symbolOpen(list[0].second)
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = if (open) Palette.text else Palette.textSoft
            textPaint.textSize = areaW * 0.045f
            canvas.drawText(title, areaLeft + margin, y + textPaint.textSize, textPaint)
            textPaint.textAlign = Paint.Align.CENTER
            y += textPaint.textSize * 1.6f
            for ((k, it) in list.withIndex()) {
                val l = areaLeft + margin + (k % cols) * cell
                val t = y + (k / cols) * cell * 1.12f
                drawCard(canvas, l + cell * 0.06f, t, l + cell * 0.94f, t + cell * 1.0f, cell * 0.16f)
                val s = cell * 0.74f
                if (open) Art.draw(canvas, it.first, l + (cell - s) / 2f, t + (cell - s) / 2f, s, Palette.card, artPaint, artLine)
                else {
                    Art.draw(canvas, it.first, l + (cell - s) / 2f, t + (cell - s) / 2f, s, Palette.card, artPaint, artLine, 28)
                    drawLock(canvas, l + cell / 2f, t + cell * 0.55f, cell * 0.1f, Palette.textSoft)
                }
            }
            y += ((list.size + cols - 1) / cols) * cell * 1.12f + margin * 0.6f
        }
        y += margin * 2f
        canvas.restore()
        maxScroll = maxOf(0f, y - (areaTop + areaH))
        paint.color = Palette.background
        canvas.drawRect(0f, 0f, width.toFloat(), barBottom, paint)
        drawTopButtons(canvas, back = true)
        textPaint.color = Palette.text
        textPaint.textSize = btn * 0.42f
        canvas.drawText("Koleksiyon", (leftBtn.right + soundRect.left) / 2f, leftBtn.centerY() + textPaint.textSize * 0.36f, textPaint)
    }

    private fun drawCalendarIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.color = color
        tmp.set(cx - r, cy - r * 0.8f, cx + r, cy + r)
        canvas.drawRoundRect(tmp, r * 0.25f, r * 0.25f, paint)
        paint.color = Palette.card
        tmp.set(cx - r * 0.78f, cy - r * 0.3f, cx + r * 0.78f, cy + r * 0.8f)
        canvas.drawRoundRect(tmp, r * 0.12f, r * 0.12f, paint)
        paint.color = color
        canvas.drawCircle(cx, cy + r * 0.25f, r * 0.22f, paint)
        tmp.set(cx - r * 0.55f, cy - r * 1.05f, cx - r * 0.35f, cy - r * 0.55f)
        canvas.drawRoundRect(tmp, r * 0.1f, r * 0.1f, paint)
        tmp.set(cx + r * 0.35f, cy - r * 1.05f, cx + r * 0.55f, cy - r * 0.55f)
        canvas.drawRoundRect(tmp, r * 0.1f, r * 0.1f, paint)
    }

    // ---------------- Bölge seviyeleri ----------------

    private fun drawLevels(canvas: Canvas) {
        homeButtons.clear()
        drawTopButtons(canvas, back = true)
        val r = Regions.all[region]
        val cx = areaLeft + areaW / 2f
        var y = barBottom + areaH * 0.02f
        textPaint.color = Palette.text
        textPaint.textSize = fitText(r.name, areaW * 0.8f, areaW * 0.085f)
        canvas.drawText(r.name, cx, y + textPaint.textSize, textPaint)
        y += textPaint.textSize * 1.5f
        drawStarPill(canvas, cx, y + btn * 0.4f, profile.regionStars(region))
        y += btn * 1.2f

        // Bölge desenleri şeridi
        val n = r.symbols.size
        if (n > 0) {
            val s = min((areaW - margin * 2f) / n, areaW * 0.12f)
            val sx = cx - s * n / 2f
            for ((k, name) in r.symbols.withIndex()) {
                Art.draw(canvas, name, sx + k * s + s * 0.08f, y, s * 0.84f, Palette.background, artPaint, artLine)
            }
            y += s * 1.2f
        }

        val cols = 3
        val rows = 5
        val gap = margin
        val cellW = (areaW - margin * 2f - gap * (cols - 1)) / cols
        val cellH = min(cellW * 0.82f, (areaTop + areaH - margin - y - gap * (rows - 1)) / rows)
        for (k in 0 until Regions.LEVELS_PER_REGION) {
            val lv = region * Regions.LEVELS_PER_REGION + k
            val c = k % cols
            val rr = k / cols
            val l = areaLeft + margin + c * (cellW + gap)
            val t = y + rr * (cellH + gap)
            val rect = RectF(l, t, l + cellW, t + cellH)
            val open = profile.isLevelOpen(lv)
            val st = profile.levelStars[lv]
            val current = open && st == 0
            drawCard(canvas, rect.left, rect.top, rect.right, rect.bottom, cellH * 0.22f)
            if (current) {
                strokePaint.color = Palette.accent
                strokePaint.strokeWidth = cellH * 0.04f
                canvas.drawRoundRect(rect, cellH * 0.22f, cellH * 0.22f, strokePaint)
            }
            if (open) {
                textPaint.color = Palette.text
                textPaint.textSize = cellH * 0.34f
                canvas.drawText((k + 1).toString(), rect.centerX(), rect.top + cellH * 0.5f, textPaint)
                val sr = cellH * 0.1f
                for (q in 0 until 3) {
                    val sx2 = rect.centerX() + (q - 1) * sr * 2.5f
                    drawStar(canvas, sx2, rect.top + cellH * 0.74f, sr, if (q < st) Palette.gold else Palette.emptyCell)
                }
                panelButtonsHome(rect) { startLevel(lv) }
            } else {
                drawLock(canvas, rect.centerX(), rect.centerY(), cellH * 0.16f, Palette.textSoft)
            }
        }
    }

    private fun panelButtonsHome(rect: RectF, action: () -> Unit) {
        homeButtons.add(Btn(RectF(rect), action))
    }

    // ---------------- Oyun ekranı ----------------

    private fun drawPlay(canvas: Canvas) {
        drawTopButtons(canvas, back = true)
        if (!game.hasGame) return
        if (tw <= 0f) layoutBoard()
        val r = Regions.regionOf(game.level)
        val k = game.level % Regions.LEVELS_PER_REGION
        val cx = (leftBtn.right + soundRect.left) / 2f
        val title = if (game.daily >= 0) "Günün Bulmacası" else "${r.name} · ${k + 1}"
        textPaint.color = Palette.text
        textPaint.textSize = fitText(title, soundRect.left - leftBtn.right - margin, btn * 0.42f)
        canvas.drawText(title, cx, leftBtn.centerY() + textPaint.textSize * 0.36f, textPaint)

        // Bilgi satırı
        val iy = barBottom + areaH * 0.03f
        textPaint.textSize = areaW * 0.04f
        textPaint.color = Palette.textSoft
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Kalan ${game.remaining}", areaLeft + margin, iy, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatTime(game.elapsedMs), areaLeft + areaW - margin, iy, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        // İlerleme çubuğu
        val pl = areaLeft + areaW * 0.3f
        val pr = areaLeft + areaW * 0.7f
        val ph = areaW * 0.012f
        val pyc = iy - textPaint.textSize * 0.35f
        paint.color = Palette.emptyCell
        tmp.set(pl, pyc - ph, pr, pyc + ph)
        canvas.drawRoundRect(tmp, ph, ph, paint)
        val frac = if (game.total > 0) 1f - game.remaining.toFloat() / game.total else 0f
        if (frac > 0f) {
            paint.color = Palette.accent
            tmp.set(pl, pyc - ph, pl + (pr - pl) * frac, pyc + ph)
            canvas.drawRoundRect(tmp, ph, ph, paint)
        }

        drawBoard(canvas)
        drawActions(canvas)
    }

    private fun drawBoard(canvas: Canvas) {
        val face = Palette.card
        val side = Palette.mix(Palette.board, Palette.shadow, 0.6f)
        val sideDark = Palette.darker(side, 0.12f)
        val rad = tw * 0.16f
        val hp = hintPair
        val hintPulse = (sin(hintT * PI * 6).toFloat() + 1f) / 2f
        for (i in order) {
            val fadeT = fading[i]
            if (!game.alive[i] && fadeT == null) continue
            var l = tileLeft(i)
            var t = tileTop(i)
            val free = game.alive[i] && game.isFree(i)
            val sel = i == selected
            var scale = 1f
            var alpha = 255
            if (fadeT != null) {
                scale = 1f + 0.15f * fadeT
                alpha = ((1f - fadeT) * 255f).toInt().coerceIn(0, 255)
                t -= th * 0.15f * fadeT
            }
            if (sel) t -= th * 0.06f
            if (i == shakeTile && shakeT < 1f) l += sin(shakeT * PI * 6).toFloat() * tw * 0.08f * (1f - shakeT)

            canvas.save()
            if (scale != 1f) canvas.scale(scale, scale, l + tw / 2f, t + th / 2f)
            // Yan yüz (kalınlık)
            paint.color = side; paint.alpha = alpha
            tmp.set(l + ext * 0.2f, t + ext * 0.2f, l + tw + ext, t + th + ext)
            canvas.drawRoundRect(tmp, rad, rad, paint)
            paint.color = sideDark; paint.alpha = alpha
            tmp.set(l + ext * 0.6f, t + ext * 0.6f, l + tw + ext, t + th + ext)
            canvas.drawRoundRect(tmp, rad, rad, paint)
            // Ön yüz
            paint.color = if (sel) Palette.mix(face, Palette.accent, 0.25f) else face
            paint.alpha = alpha
            tmp.set(l, t, l + tw, t + th)
            canvas.drawRoundRect(tmp, rad, rad, paint)
            // Desen
            val s = tw * 0.86f
            Art.draw(canvas, game.names[game.sym[i]], l + (tw - s) / 2f, t + (th - s) / 2f, s, paint.color, artPaint, artLine, alpha)
            // Kilitli taşlar biraz gölgeli
            if (!free && fadeT == null) {
                paint.color = if (Palette.dark) 0xFF000000.toInt() else Palette.darker(Palette.board, 0.35f)
                paint.alpha = if (Palette.dark) 90 else 70
                canvas.drawRoundRect(tmp, rad, rad, paint)
            }
            paint.alpha = 255
            // Seçim / ipucu çerçevesi
            if (sel || (hp != null && (i == hp[0] || i == hp[1]) && fadeT == null)) {
                strokePaint.color = if (sel) Palette.accent else Palette.gold
                strokePaint.alpha = if (sel) 255 else (120 + 135 * hintPulse).toInt()
                strokePaint.strokeWidth = tw * 0.06f
                canvas.drawRoundRect(tmp, rad, rad, strokePaint)
                strokePaint.alpha = 255
            }
            canvas.restore()
        }
    }

    private fun drawActions(canvas: Canvas) {
        val labels = arrayOf("Geri Al", "İpucu", "Karıştır")
        val counts = intArrayOf(game.undosLeft, game.hintsLeft, game.shufflesLeft)
        for (k in 0 until 3) {
            val r = actRects[k]
            val enabled = counts[k] > 0
            drawCard(canvas, r.left, r.top, r.right, r.bottom, r.height() * 0.28f)
            val col = if (enabled) Palette.text else Palette.textSoft
            val icy = r.top + r.height() * 0.38f
            val ir = r.height() * 0.22f
            when (k) {
                0 -> drawUndoIcon(canvas, r.centerX(), icy, ir, col)
                1 -> drawBulbIcon(canvas, r.centerX(), icy, ir, col)
                2 -> drawShuffleIcon(canvas, r.centerX(), icy, ir, col)
            }
            textPaint.color = col
            textPaint.textSize = r.height() * 0.19f
            canvas.drawText(labels[k], r.centerX(), r.top + r.height() * 0.82f, textPaint)
            // Sayaç rozeti
            val br = r.height() * 0.15f
            val bxc = r.right - br * 1.3f
            val byc = r.top + br * 1.3f
            paint.color = if (enabled) Palette.accent else Palette.emptyCell
            canvas.drawCircle(bxc, byc, br, paint)
            textPaint.color = if (enabled) 0xFFFFFFFF.toInt() else Palette.textSoft
            textPaint.textSize = br * 1.15f
            canvas.drawText(counts[k].toString(), bxc, byc + textPaint.textSize * 0.36f, textPaint)
        }
    }

    private fun drawBanner(canvas: Canvas) {
        val text = bannerText ?: return
        if (bannerT >= 1f) return
        val a = when {
            bannerT < 0.15f -> bannerT / 0.15f
            bannerT > 0.75f -> (1f - bannerT) / 0.25f
            else -> 1f
        }
        val cx = areaLeft + areaW / 2f
        val cy = boardTop + (boardBottom - boardTop) * 0.08f - bannerT * areaH * 0.02f
        textPaint.textSize = areaW * 0.05f
        val w = textPaint.measureText(text) + areaW * 0.1f
        val h = textPaint.textSize * 2f
        paint.color = Palette.accent
        paint.alpha = (a * 235).toInt()
        tmp.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        canvas.drawRoundRect(tmp, h / 2f, h / 2f, paint)
        paint.alpha = 255
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.alpha = (a * 255).toInt()
        canvas.drawText(text, cx, cy + textPaint.textSize * 0.36f, textPaint)
        textPaint.alpha = 255
    }

    // ---------------- Simgeler ----------------

    private fun drawRoundButton(canvas: Canvas, r: RectF) {
        paint.color = Palette.emptyCell
        canvas.drawCircle(r.centerX(), r.centerY(), r.width() / 2f, paint)
    }

    private fun drawBackIcon(canvas: Canvas, r: RectF) {
        val s = r.width()
        strokePaint.color = Palette.text
        strokePaint.strokeWidth = s * 0.08f
        path.reset()
        path.moveTo(r.centerX() + s * 0.06f, r.centerY() - s * 0.17f)
        path.lineTo(r.centerX() - s * 0.11f, r.centerY())
        path.lineTo(r.centerX() + s * 0.06f, r.centerY() + s * 0.17f)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSoundIcon(canvas: Canvas, rect: RectF, on: Boolean) {
        val s = rect.width()
        val cx = rect.centerX() - s * 0.08f
        val cy = rect.centerY()
        paint.color = Palette.text
        path.reset()
        path.moveTo(cx - s * 0.2f, cy - s * 0.08f)
        path.lineTo(cx - s * 0.1f, cy - s * 0.08f)
        path.lineTo(cx + s * 0.04f, cy - s * 0.2f)
        path.lineTo(cx + s * 0.04f, cy + s * 0.2f)
        path.lineTo(cx - s * 0.1f, cy + s * 0.08f)
        path.lineTo(cx - s * 0.2f, cy + s * 0.08f)
        path.close()
        canvas.drawPath(path, paint)
        strokePaint.color = Palette.text
        strokePaint.strokeWidth = s * 0.06f
        if (on) {
            for (k in 1..2) {
                val rr = s * (0.1f + 0.1f * k)
                tmp.set(cx + s * 0.04f - rr, cy - rr, cx + s * 0.04f + rr, cy + rr)
                canvas.drawArc(tmp, -40f, 80f, false, strokePaint)
            }
        } else {
            val x0 = cx + s * 0.13f
            val d = s * 0.09f
            canvas.drawLine(x0, cy - d, x0 + d * 2f, cy + d, strokePaint)
            canvas.drawLine(x0, cy + d, x0 + d * 2f, cy - d, strokePaint)
        }
    }

    private fun drawThemeIcon(canvas: Canvas, rect: RectF) {
        val s = rect.width()
        val d = s * 0.13f
        val r = s * 0.11f
        val cx = rect.centerX()
        val cy = rect.centerY()
        val pos = arrayOf(floatArrayOf(-d, -d), floatArrayOf(d, -d), floatArrayOf(-d, d), floatArrayOf(d, d))
        val idx = intArrayOf(0, 4, 2, 5)
        for (k in 0 until 4) {
            paint.color = Palette.block(idx[k])
            canvas.drawCircle(cx + pos[k][0], cy + pos[k][1], r, paint)
        }
    }

    private fun drawUndoIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        strokePaint.color = color
        strokePaint.strokeWidth = r * 0.2f
        tmp.set(cx - r * 0.75f, cy - r * 0.7f, cx + r * 0.75f, cy + r * 0.8f)
        canvas.drawArc(tmp, 200f, 250f, false, strokePaint)
        paint.color = color
        path.reset()
        val ax = cx - r * 0.72f
        val ay = cy - r * 0.15f
        path.moveTo(ax - r * 0.4f, ay - r * 0.35f)
        path.lineTo(ax + r * 0.35f, ay - r * 0.45f)
        path.lineTo(ax - r * 0.1f, ay + r * 0.3f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawBulbIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.color = color
        val br = r * 0.62f
        val by = cy - r * 0.2f
        canvas.drawCircle(cx, by, br, paint)
        path.reset()
        path.moveTo(cx - br * 0.75f, by + br * 0.55f)
        path.lineTo(cx + br * 0.75f, by + br * 0.55f)
        path.lineTo(cx + br * 0.5f, by + br * 1.25f)
        path.lineTo(cx - br * 0.5f, by + br * 1.25f)
        path.close()
        canvas.drawPath(path, paint)
        tmp.set(cx - br * 0.5f, by + br * 1.4f, cx + br * 0.5f, by + br * 1.72f)
        canvas.drawRoundRect(tmp, br * 0.15f, br * 0.15f, paint)
    }

    private fun drawShuffleIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        strokePaint.color = color
        strokePaint.strokeWidth = r * 0.2f
        path.reset()
        path.moveTo(cx - r, cy - r * 0.5f)
        path.cubicTo(cx, cy - r * 0.5f, cx, cy + r * 0.5f, cx + r * 0.7f, cy + r * 0.5f)
        path.moveTo(cx - r, cy + r * 0.5f)
        path.cubicTo(cx, cy + r * 0.5f, cx, cy - r * 0.5f, cx + r * 0.7f, cy - r * 0.5f)
        canvas.drawPath(path, strokePaint)
        paint.color = color
        for (dy in floatArrayOf(-r * 0.5f, r * 0.5f)) {
            path.reset()
            path.moveTo(cx + r * 1.05f, cy + dy)
            path.lineTo(cx + r * 0.6f, cy + dy - r * 0.32f)
            path.lineTo(cx + r * 0.6f, cy + dy + r * 0.32f)
            path.close()
            canvas.drawPath(path, paint)
        }
    }

    private fun drawLock(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        strokePaint.color = color
        strokePaint.strokeWidth = r * 0.24f
        tmp.set(cx - r * 0.55f, cy - r * 1.15f, cx + r * 0.55f, cy + r * 0.1f)
        canvas.drawArc(tmp, 180f, 180f, false, strokePaint)
        canvas.drawLine(cx - r * 0.55f, cy - r * 0.5f, cx - r * 0.55f, cy - r * 0.1f, strokePaint)
        canvas.drawLine(cx + r * 0.55f, cy - r * 0.5f, cx + r * 0.55f, cy - r * 0.1f, strokePaint)
        paint.color = color
        tmp.set(cx - r * 0.85f, cy - r * 0.15f, cx + r * 0.85f, cy + r * 0.95f)
        canvas.drawRoundRect(tmp, r * 0.2f, r * 0.2f, paint)
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        path.reset()
        for (k in 0 until 10) {
            val rr = if (k % 2 == 0) r else r * 0.48f
            val a = -PI / 2 + k * PI / 5
            val x = cx + rr * cos(a).toFloat()
            val y = cy + rr * sin(a).toFloat()
            if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        paint.color = color
        canvas.drawPath(path, paint)
    }

    private fun drawCard(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, radius: Float) {
        paint.color = Palette.shadow
        tmp.set(l, t + (b - t) * 0.04f, r, b + (b - t) * 0.04f)
        canvas.drawRoundRect(tmp, radius, radius, paint)
        paint.color = Palette.card
        tmp.set(l, t, r, b)
        canvas.drawRoundRect(tmp, radius, radius, paint)
    }

    private fun drawPill(canvas: Canvas, rect: RectF, label: String, size: Float, primary: Boolean) {
        val bh = rect.height()
        val base = if (primary) Palette.button else Palette.emptyCell
        paint.color = Palette.darker(base, 0.12f)
        tmp.set(rect.left, rect.top, rect.right, rect.bottom + bh * 0.08f)
        canvas.drawRoundRect(tmp, bh / 2f, bh / 2f, paint)
        paint.color = base
        canvas.drawRoundRect(rect, bh / 2f, bh / 2f, paint)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = if (primary) Palette.darker(Palette.button, 0.68f) else Palette.text
        textPaint.textSize = fitText(label, rect.width() * 0.86f, size)
        canvas.drawText(label, rect.centerX(), rect.centerY() + textPaint.textSize * 0.36f, textPaint)
    }

    private fun pillButton(canvas: Canvas, rect: RectF, label: String, size: Float, primary: Boolean, action: () -> Unit) {
        drawPill(canvas, rect, label, size, primary)
        panelButtons.add(Btn(RectF(rect), action))
    }

    private fun fitText(text: String, maxW: Float, size: Float): Float {
        textPaint.textSize = size
        val w = textPaint.measureText(text)
        return if (w <= maxW || w <= 0f) size else size * maxW / w
    }

    /** Metni verilen genişliğe göre satırlara böler. */
    private fun wrap(text: String, maxW: Float): List<String> {
        val words = text.split(" ")
        val lines = ArrayList<String>()
        var cur = ""
        for (w in words) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (textPaint.measureText(t) <= maxW) cur = t else { if (cur.isNotEmpty()) lines.add(cur); cur = w }
        }
        if (cur.isNotEmpty()) lines.add(cur)
        return lines
    }

    // =====================================================================
    // Paneller
    // =====================================================================

    private fun drawPanel(canvas: Canvas) {
        val save = canvas.saveLayerAlpha(null, (panelT * 255f).toInt().coerceIn(0, 255))
        paint.color = Palette.background
        paint.alpha = 232
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.alpha = 255
        when (panel) {
            Panel.THEMES -> drawThemesPanel(canvas)
            Panel.WIN -> drawWinPanel(canvas)
            Panel.STUCK -> drawStuckPanel(canvas)
            Panel.INFO -> drawInfoPanel(canvas)
            Panel.NONE -> {}
        }
        canvas.restoreToCount(save)
    }

    private fun cardTop(ch: Float) = areaTop + (areaH - ch) / 2f + (1f - panelT) * areaH * 0.04f

    private fun drawTitle(canvas: Canvas, text: String, cx: Float, y: Float, size: Float) {
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Palette.text
        textPaint.textSize = fitText(text, areaW * 0.8f, size)
        canvas.drawText(text, cx, y, textPaint)
    }

    private fun drawWinPanel(canvas: Canvas) {
        val win = lastWin ?: return
        val cw = areaW * 0.86f
        val ch = cw * 0.95f
        val cx = areaLeft + areaW / 2f
        val top = cardTop(ch)
        val left = cx - cw / 2f
        drawCard(canvas, left, top, left + cw, top + ch, cw * 0.07f)
        drawTitle(canvas, "Tebrikler!", cx, top + cw * 0.15f, cw * 0.09f)
        val r = Regions.regionOf(game.level)
        textPaint.color = Palette.textSoft
        textPaint.textSize = cw * 0.045f
        val sub = if (game.daily >= 0) "Günün Bulmacası çözüldü" else "${r.name} · ${game.level % Regions.LEVELS_PER_REGION + 1}. bölüm tamamlandı"
        canvas.drawText(sub, cx, top + cw * 0.24f, textPaint)
        val sr = cw * 0.09f
        for (q in 0 until 3) {
            val appear = ((winStarsT * 3.4f) - q).coerceIn(0f, 1f)
            val scale = if (q < win.stars) 0.6f + 0.4f * appear else 1f
            drawStar(canvas, cx + (q - 1) * sr * 2.5f, top + cw * 0.42f, sr * scale,
                if (q < win.stars && appear > 0f) Palette.gold else Palette.emptyCell)
        }
        textPaint.color = Palette.text
        textPaint.textSize = cw * 0.045f
        val line = if (win.earned > 0) "+${win.earned} yıldız  ·  ${formatTime(game.elapsedMs)}" else "Süre ${formatTime(game.elapsedMs)}"
        canvas.drawText(line, cx, top + cw * 0.6f, textPaint)
        val bh = cw * 0.13f
        val by = top + ch - bh * 1.35f
        val next = game.level + 1
        val hasNext = game.daily < 0 && next < Regions.totalLevels && profile.isLevelOpen(next)
        if (hasNext) {
            pillButton(canvas, RectF(left + cw * 0.06f, by, cx - cw * 0.03f, by + bh), "Bölümler", cw * 0.05f, false) {
                sounds?.play(Sounds.Fx.TAP); hidePanel(); goLevels()
            }
            pillButton(canvas, RectF(cx + cw * 0.03f, by, left + cw * 0.94f, by + bh), "Sonraki", cw * 0.05f, true) {
                sounds?.play(Sounds.Fx.TAP); hidePanel(); startLevel(next)
            }
        } else {
            pillButton(canvas, RectF(cx - cw * 0.3f, by, cx + cw * 0.3f, by + bh), "Tamam", cw * 0.05f, true) {
                sounds?.play(Sounds.Fx.TAP); hidePanel()
                if (game.daily >= 0) { game.clear(); goHome() } else goLevels()
            }
        }
    }

    private fun drawStuckPanel(canvas: Canvas) {
        val cw = areaW * 0.86f
        val ch = cw * 0.8f
        val cx = areaLeft + areaW / 2f
        val top = cardTop(ch)
        val left = cx - cw / 2f
        drawCard(canvas, left, top, left + cw, top + ch, cw * 0.07f)
        drawTitle(canvas, "Hamle kalmadı", cx, top + cw * 0.15f, cw * 0.08f)
        textPaint.color = Palette.textSoft
        textPaint.textSize = cw * 0.045f
        val msg = if (game.shufflesLeft > 0) "Açık taşlarda eşleşen çift yok. Taşları karıştırarak devam edebilirsin."
                  else "Karıştırma hakkın bitti. Geri alabilir ya da bölümü baştan başlatabilirsin."
        var y = top + cw * 0.27f
        for (ln in wrap(msg, cw * 0.84f)) { canvas.drawText(ln, cx, y, textPaint); y += textPaint.textSize * 1.4f }
        val bh = cw * 0.14f
        var by = top + ch - bh * 2.6f
        if (game.shufflesLeft > 0) {
            pillButton(canvas, RectF(left + cw * 0.08f, by, left + cw * 0.92f, by + bh), "Karıştır (${game.shufflesLeft})", cw * 0.05f, true) {
                hidePanel(); doShuffle()
            }
        } else if (game.canUndo) {
            pillButton(canvas, RectF(left + cw * 0.08f, by, left + cw * 0.92f, by + bh), "Geri Al (${game.undosLeft})", cw * 0.05f, true) {
                hidePanel(); doUndo()
            }
        }
        by += bh * 1.25f
        pillButton(canvas, RectF(left + cw * 0.08f, by, left + cw * 0.92f, by + bh), "Baştan Başla", cw * 0.05f, false) {
            hidePanel(); startLevel(game.level)
        }
    }

    private fun drawInfoPanel(canvas: Canvas) {
        val r = Regions.all[infoRegion]
        val cw = areaW * 0.86f
        val cx = areaLeft + areaW / 2f
        textPaint.textSize = cw * 0.045f
        val lines = wrap(r.info, cw * 0.84f)
        val n = r.symbols.size.coerceAtLeast(1)
        val s = min(cw * 0.84f / minOf(n, 4), cw * 0.2f)
        val symRows = (r.symbols.size + 3) / 4
        val ch = cw * 0.3f + symRows * s * 1.05f + lines.size * textPaint.textSize * 1.45f + cw * 0.25f
        val top = cardTop(ch)
        val left = cx - cw / 2f
        drawCard(canvas, left, top, left + cw, top + ch, cw * 0.07f)
        textPaint.color = Palette.textSoft
        textPaint.textSize = cw * 0.04f
        canvas.drawText(if (r.part == 1) "YENİ BÖLGE" else "TÜRK DÜNYASI", cx, top + cw * 0.1f, textPaint)
        drawTitle(canvas, r.name, cx, top + cw * 0.2f, cw * 0.085f)
        var y = top + cw * 0.27f
        for ((k, name) in r.symbols.withIndex()) {
            val row = k / 4
            val inRow = minOf(4, r.symbols.size - row * 4)
            val col = k % 4
            val x = cx - inRow * s / 2f + col * s
            Art.draw(canvas, name, x + s * 0.06f, y + row * s * 1.05f, s * 0.88f, Palette.card, artPaint, artLine)
        }
        y += symRows * s * 1.05f + cw * 0.05f
        textPaint.color = Palette.text
        textPaint.textSize = cw * 0.045f
        for (ln in lines) { canvas.drawText(ln, cx, y, textPaint); y += textPaint.textSize * 1.45f }
        val bh = cw * 0.13f
        val by = top + ch - bh * 1.3f
        pillButton(canvas, RectF(cx - cw * 0.3f, by, cx + cw * 0.3f, by + bh), "Haydi!", cw * 0.05f, true) {
            sounds?.play(Sounds.Fx.TAP); hidePanel()
        }
    }

    private fun drawThemesPanel(canvas: Canvas) {
        val themes = Themes.all
        val cw = areaW * 0.9f
        val pdg = cw * 0.06f
        val gap = cw * 0.035f
        val titleH = cw * 0.11f
        val subH = cw * 0.07f
        val msgH = cw * 0.07f
        val btnH = cw * 0.13f
        val rows = (themes.size + 1) / 2
        val tileW = (cw - pdg * 2f - gap) / 2f
        val fixed = pdg + titleH + subH + msgH + btnH + pdg + gap
        val tileH = min(tileW * 0.8f, (areaH * 0.95f - fixed) / rows - gap)
        val ch = fixed + rows * (tileH + gap)
        val cx = areaLeft + areaW / 2f
        val top = cardTop(ch)
        val left = cx - cw / 2f
        drawCard(canvas, left, top, left + cw, top + ch, cw * 0.07f)
        drawTitle(canvas, "Temalar", cx, top + pdg + titleH * 0.7f, cw * 0.072f)
        textPaint.textSize = cw * 0.038f
        val info = "Yıldızların: ${profile.stars}"
        val iw = textPaint.measureText(info)
        val sr = textPaint.textSize * 0.48f
        val iy = top + pdg + titleH + subH * 0.45f
        val startX = cx - (iw + sr * 2.6f) / 2f
        drawStar(canvas, startX + sr, iy - textPaint.textSize * 0.34f, sr, Palette.gold)
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = Palette.textSoft
        canvas.drawText(info, startX + sr * 2.6f, iy, textPaint)
        textPaint.textAlign = Paint.Align.CENTER

        var tileTop = top + pdg + titleH + subH + gap * 0.5f
        for ((i, t) in themes.withIndex()) {
            val tl = left + pdg + (i % 2) * (tileW + gap)
            val tt = tileTop + (i / 2) * (tileH + gap)
            val r = RectF(tl, tt, tl + tileW, tt + tileH)
            drawThemeTile(canvas, t, r)
            panelButtons.add(Btn(r) { onThemeTile(t) })
        }
        tileTop += rows * (tileH + gap)
        val msg = panelMsg
        if (msg != null && panelMsgT < 1f) {
            val a = if (panelMsgT > 0.75f) (1f - panelMsgT) / 0.25f else 1f
            textPaint.textSize = fitText(msg, cw - pdg * 2f, cw * 0.042f)
            textPaint.color = panelMsgColor
            textPaint.alpha = (a * 255f).toInt().coerceIn(0, 255)
            canvas.drawText(msg, cx, tileTop + msgH * 0.5f, textPaint)
            textPaint.alpha = 255
        }
        val by = tileTop + msgH
        pillButton(canvas, RectF(cx - cw * 0.25f, by, cx + cw * 0.25f, by + btnH), "Tamam", cw * 0.05f, true) {
            sounds?.play(Sounds.Fx.TAP)
            closePanel()
        }
    }

    private fun drawThemeTile(canvas: Canvas, t: Theme, r: RectF) {
        val selectedTheme = t.id == profile.theme.id
        val unlocked = profile.isUnlocked(t)
        val rad = r.width() * 0.08f
        paint.color = Palette.board
        canvas.drawRoundRect(r, rad, rad, paint)
        if (selectedTheme) {
            strokePaint.color = Palette.accent
            strokePaint.strokeWidth = r.width() * 0.022f
            canvas.drawRoundRect(r, rad, rad, strokePaint)
        }
        // Önizleme: üç küçük taş
        val inset = r.width() * 0.06f
        val pl = r.left + inset
        val pt = r.top + inset
        val pr = r.right - inset
        val pb = r.top + r.height() * 0.66f
        paint.color = t.background
        tmp.set(pl, pt, pr, pb)
        canvas.drawRoundRect(tmp, rad * 0.7f, rad * 0.7f, paint)
        val tH = (pb - pt) * 0.72f
        val tW = tH / 1.24f
        val gap = tW * 0.18f
        val sx = (pl + pr) / 2f - (tW * 3 + gap * 2) / 2f
        val ty = (pt + pb) / 2f - tH / 2f
        val sample = arrayOf("cay", "lale", "simit")
        for (k in 0 until 3) {
            val l = sx + k * (tW + gap)
            paint.color = Palette.mix(t.board, t.shadow, 0.6f)
            tmp.set(l + tW * 0.08f, ty + tW * 0.08f, l + tW + tW * 0.08f, ty + tH + tW * 0.08f)
            canvas.drawRoundRect(tmp, tW * 0.16f, tW * 0.16f, paint)
            paint.color = if (k == 1) Palette.mix(t.card, t.accent, 0.25f) else t.card
            tmp.set(l, ty, l + tW, ty + tH)
            canvas.drawRoundRect(tmp, tW * 0.16f, tW * 0.16f, paint)
            val s = tW * 0.86f
            Art.draw(canvas, sample[k], l + (tW - s) / 2f, ty + (tH - s) / 2f, s, paint.color, artPaint, artLine)
        }
        if (!unlocked) {
            paint.color = Palette.board
            paint.alpha = 120
            tmp.set(pl, pt, pr, pb)
            canvas.drawRoundRect(tmp, rad * 0.7f, rad * 0.7f, paint)
            paint.alpha = 255
        }
        val nameY = r.top + r.height() * 0.81f
        val statY = r.top + r.height() * 0.94f
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = Palette.text
        textPaint.textSize = r.width() * 0.085f
        canvas.drawText(t.name, pl, nameY, textPaint)
        textPaint.textSize = r.width() * 0.065f
        when {
            selectedTheme -> { textPaint.color = Palette.accent; canvas.drawText("Seçili", pl, statY, textPaint) }
            unlocked -> { textPaint.color = Palette.textSoft; canvas.drawText("Kullan", pl, statY, textPaint) }
            else -> {
                val sr = textPaint.textSize * 0.5f
                drawStar(canvas, pl + sr, statY - textPaint.textSize * 0.34f, sr, Palette.gold)
                textPaint.color = if (profile.stars >= t.cost) Palette.gold else Palette.textSoft
                canvas.drawText("${t.cost} ile aç", pl + sr * 2.6f, statY, textPaint)
            }
        }
        textPaint.textAlign = Paint.Align.CENTER
    }

    private val panelClosable: Boolean
        get() = panel == Panel.THEMES || panel == Panel.INFO

    private fun showPanel(p: Panel) {
        panel = p
        panelMsg = null
        panelAnim?.cancel()
        val from = panelT
        panelAnim = animateValue(220) { panelT = from + (1f - from) * it }
        updateBack()
        invalidate()
    }

    private fun hidePanel() {
        if (panel == Panel.NONE) return
        panelAnim?.cancel()
        val from = panelT
        panelAnim = animateValue(160, onEnd = { if (panelT <= 0f) panel = Panel.NONE; updateBack() }) {
            panelT = from * (1f - it)
        }
        lastTick = System.nanoTime()
    }

    /** Geri tuşu: önce paneli kapatır, sonra bir önceki ekrana döner. */
    fun closePanel(): Boolean {
        if (panel != Panel.NONE) {
            if (!panelClosable) return true
            hidePanel()
            return true
        }
        return when (screen) {
            Screen.PLAY -> { if (game.daily >= 0) goHome() else goLevels(); true }
            Screen.COLLECTION -> { goHome(); true }
            Screen.LEVELS -> { goHome(); true }
            Screen.HOME -> false
        }
    }

    private fun updateBack() {
        onBackStateChanged?.invoke(panel != Panel.NONE || screen != Screen.HOME)
    }

    private fun onThemeTile(t: Theme) {
        if (t.id == profile.theme.id) return
        val wasUnlocked = profile.isUnlocked(t)
        if (profile.selectTheme(t)) {
            Palette.theme = profile.theme
            if (wasUnlocked) sounds?.play(Sounds.Fx.TAP)
            else {
                sounds?.play(Sounds.Fx.WIN, 0.7f)
                showPanelMsg("${t.name} teması açıldı!", Palette.accent)
            }
            performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            onThemeChanged?.invoke()
        } else {
            sounds?.play(Sounds.Fx.WRONG, 0.7f)
            performHapticFeedback(HapticFeedbackConstants.REJECT)
            showPanelMsg("${t.cost - profile.stars} yıldız daha gerekli. Bölüm bitirerek kazan!", Palette.textSoft)
        }
        invalidate()
    }

    private fun showPanelMsg(text: String, color: Int) {
        panelMsg = text
        panelMsgColor = color
        panelMsgT = 0f
        animateValue(2600, LinearInterpolator()) { panelMsgT = it }
    }

    // =====================================================================
    // Akış
    // =====================================================================

    private fun goHome() {
        if (game.won) game.clear()
        screen = Screen.HOME
        scrollY = 0f
        selected = -1
        onSave()
        updateBack()
        invalidate()
    }

    private fun goLevels() {
        if (game.hasGame) region = game.level / Regions.LEVELS_PER_REGION
        if (game.won) game.clear()
        screen = Screen.LEVELS
        selected = -1
        hintPair = null
        onSave()
        updateBack()
        invalidate()
    }

    private fun startDaily() {
        val day = todayNumber()
        if (game.hasGame && !game.won && game.daily == day) { sounds?.play(Sounds.Fx.TAP); enterPlay(); return }
        sounds?.play(Sounds.Fx.TAP)
        game.start(dailyLevel(day, profile), day)
        enterPlay()
        if (profile.dailyDone == day) showBanner("Bugünkü yıldızı aldın, yine de oynayabilirsin")
    }

    private fun openCollection() {
        sounds?.play(Sounds.Fx.TAP)
        screen = Screen.COLLECTION
        scrollY = 0f
        updateBack()
        invalidate()
    }

    private fun onPlayPressed() {
        sounds?.play(Sounds.Fx.TAP)
        if (game.hasGame && !game.won) {
            region = game.level / Regions.LEVELS_PER_REGION
            enterPlay()
        } else {
            startLevel(profile.nextLevel())
        }
    }

    private fun onRegionPressed(i: Int) {
        val r = Regions.all[i]
        if (!r.ready) {
            sounds?.play(Sounds.Fx.WRONG, 0.6f)
            showBanner("${r.name} yakında geliyor!")
            return
        }
        if (!profile.isRegionOpen(i)) {
            sounds?.play(Sounds.Fx.WRONG, 0.6f)
            showBanner("Önce önceki bölgeyi bitir")
            return
        }
        sounds?.play(Sounds.Fx.TAP)
        region = i
        screen = Screen.LEVELS
        updateBack()
        if (r.id !in profile.seenInfo) {
            infoRegion = i
            profile.markInfoSeen(r.id)
            showPanel(Panel.INFO)
        }
        invalidate()
    }

    private fun startLevel(level: Int) {
        if (!profile.isLevelOpen(level)) return
        sounds?.play(Sounds.Fx.TAP)
        game.start(level)
        region = level / Regions.LEVELS_PER_REGION
        enterPlay()
        val r = Regions.all[region]
        if (r.id !in profile.seenInfo) {
            infoRegion = region
            profile.markInfoSeen(r.id)
            showPanel(Panel.INFO)
        }
    }

    private fun enterPlay() {
        screen = Screen.PLAY
        selected = -1
        hintPair = null
        fading.clear()
        combo = 0
        layoutBoard()
        lastTick = System.nanoTime()
        updateBack()
        invalidate()
        checkStuck()
    }

    // ---------------- Hamleler ----------------

    private fun onTileTap(i: Int) {
        if (!game.isFree(i)) {
            sounds?.play(Sounds.Fx.WRONG, 0.5f)
            shake(i)
            return
        }
        if (selected == -1) {
            selected = i
            sounds?.play(Sounds.Fx.TAP)
        } else if (selected == i) {
            selected = -1
            sounds?.play(Sounds.Fx.TAP, 0.6f)
        } else if (game.canMatch(selected, i)) {
            val a = selected
            selected = -1
            hintPair = null
            game.match(a, i)
            val now = System.currentTimeMillis()
            combo = if (now - lastMatchAt < 2500) combo + 1 else 1
            lastMatchAt = now
            sounds?.play(Sounds.Fx.PLACE, 1f, 1f + minOf(combo - 1, 5) * 0.06f)
            if (combo >= 3) {
                sounds?.play(Sounds.Fx.UNIT, 0.6f)
                showBanner("$combo'lü seri!")
            }
            performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            fadeOut(a); fadeOut(i)
            afterMove()
        } else {
            // Farklı desen: yeni taşı seç
            selected = i
            sounds?.play(Sounds.Fx.TAP)
        }
        invalidate()
    }

    private fun afterMove() {
        if (game.won) {
            val s = game.starsEarned()
            lastWin = if (game.daily >= 0) Profile.Win(s, profile.onDailyWin(game.daily), false) else profile.onWin(game.level, s)
            onSave()
            postDelayed({
                sounds?.play(Sounds.Fx.WIN)
                winStarsT = 0f
                showPanel(Panel.WIN)
                animateValue(1100, LinearInterpolator(), startDelay = 200) { winStarsT = it }
            }, 450)
            return
        }
        onSave()
        checkStuck()
    }

    private fun checkStuck() {
        if (game.hasGame && !game.won && game.findPair() == null) {
            postDelayed({
                if (screen == Screen.PLAY && panel == Panel.NONE && game.findPair() == null && !game.won) {
                    sounds?.play(Sounds.Fx.GAME_OVER, 0.6f)
                    showPanel(Panel.STUCK)
                }
            }, 500)
        }
    }

    private fun doUndo() {
        val p = game.undo()
        if (p == null) {
            sounds?.play(Sounds.Fx.WRONG, 0.6f)
            if (game.undosLeft <= 0) showBanner("Geri alma hakkın bitti")
            return
        }
        fading.remove(p[0]); fading.remove(p[1])
        selected = -1
        hintPair = null
        sounds?.play(Sounds.Fx.ERASE)
        onSave()
        invalidate()
    }

    private fun doHint() {
        if (game.hintsLeft <= 0) {
            sounds?.play(Sounds.Fx.WRONG, 0.6f)
            showBanner("İpucu hakkın bitti")
            return
        }
        val p = game.useHint()
        if (p == null) { checkStuck(); return }
        selected = -1
        hintPair = p
        sounds?.play(Sounds.Fx.HINT)
        hintAnim?.cancel()
        hintT = 0f
        hintAnim = animateValue(3000, LinearInterpolator()) { hintT = it }
        onSave()
        invalidate()
    }

    private fun doShuffle() {
        if (!game.shuffle()) {
            sounds?.play(Sounds.Fx.WRONG, 0.6f)
            showBanner("Karıştırma hakkın bitti")
            return
        }
        selected = -1
        hintPair = null
        sounds?.play(Sounds.Fx.ERASE)
        performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        showBanner("Taşlar karıştırıldı")
        onSave()
        invalidate()
        checkStuck()
    }

    private fun fadeOut(i: Int) {
        fading[i] = 0f
        animateValue(240, DecelerateInterpolator(), onEnd = { fading.remove(i) }) { fading[i] = it }
    }

    private fun shake(i: Int) {
        shakeTile = i
        shakeT = 0f
        animateValue(320) { shakeT = it }
        performHapticFeedback(HapticFeedbackConstants.REJECT)
    }

    private fun showBanner(text: String) {
        bannerText = text
        bannerT = 0f
        bannerAnim?.cancel()
        bannerAnim = animateValue(1600, LinearInterpolator()) { bannerT = it }
    }

    // =====================================================================
    // Dokunma
    // =====================================================================

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        if (panel != Panel.NONE) {
            if (event.actionMasked == MotionEvent.ACTION_UP && panelT >= 0.9f) {
                for (b in panelButtons) if (hits(b.rect, x, y)) { performClick(); b.action(); invalidate(); return true }
            }
            return true
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = x; downY = y; downScroll = scrollY; dragging = false
                if (screen == Screen.PLAY) handlePlayTap(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (screen == Screen.HOME || screen == Screen.COLLECTION) {
                    if (!dragging && abs(y - downY) > areaW * 0.02f) dragging = true
                    if (dragging) {
                        scrollY = (downScroll - (y - downY)).coerceIn(0f, maxScroll)
                        invalidate()
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (screen == Screen.PLAY || dragging) return true
                if (hits(soundRect, x, y)) { performClick(); toggleSound(); return true }
                if (hits(themeRect, x, y)) { performClick(); sounds?.play(Sounds.Fx.TAP); showPanel(Panel.THEMES); return true }
                if ((screen == Screen.LEVELS || screen == Screen.COLLECTION) && hits(leftBtn, x, y)) { performClick(); sounds?.play(Sounds.Fx.TAP); goHome(); return true }
                if (screen == Screen.COLLECTION) return true
                val yy = if (screen == Screen.HOME) y + scrollY else y
                if (screen == Screen.HOME && y < barBottom) return true
                for (b in homeButtons) if (b.rect.contains(x, yy)) { performClick(); b.action(); invalidate(); return true }
                return true
            }
        }
        return true
    }

    private fun handlePlayTap(x: Float, y: Float) {
        if (hits(leftBtn, x, y)) { performClick(); sounds?.play(Sounds.Fx.TAP); if (game.daily >= 0) goHome() else goLevels(); return }
        if (hits(soundRect, x, y)) { performClick(); toggleSound(); return }
        if (hits(themeRect, x, y)) { performClick(); sounds?.play(Sounds.Fx.TAP); showPanel(Panel.THEMES); return }
        for (k in 0 until 3) {
            if (actRects[k].contains(x, y)) {
                performClick()
                when (k) {
                    0 -> doUndo()
                    1 -> doHint()
                    2 -> doShuffle()
                }
                return
            }
        }
        if (!game.hasGame || game.won) return
        // En üstteki taştan başlayarak dokunulan taşı bul
        for (n in order.indices.reversed()) {
            val i = order[n]
            if (!game.alive[i]) continue
            val l = tileLeft(i)
            val t = tileTop(i)
            if (x >= l && x <= l + tw && y >= t && y <= t + th) {
                performClick()
                onTileTap(i)
                return
            }
        }
        if (selected != -1) { selected = -1; invalidate() }
    }

    private fun toggleSound() {
        profile.soundOn = !profile.soundOn
        sounds?.enabled = profile.soundOn
        profile.save()
        sounds?.play(Sounds.Fx.TAP)
        invalidate()
    }

    private fun hits(r: RectF, x: Float, y: Float): Boolean {
        hit.set(r)
        hit.inset(-r.width() * 0.12f, -r.height() * 0.15f)
        return hit.contains(x, y)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun animateValue(
        duration: Long,
        interpolator: TimeInterpolator = DecelerateInterpolator(),
        startDelay: Long = 0L,
        onEnd: (() -> Unit)? = null,
        update: (Float) -> Unit
    ): ValueAnimator {
        val anim = ValueAnimator.ofFloat(0f, 1f)
        anim.duration = duration
        anim.startDelay = startDelay
        anim.interpolator = interpolator
        anim.addUpdateListener {
            update(it.animatedValue as Float)
            invalidate()
        }
        if (onEnd != null) {
            anim.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onEnd()
                    invalidate()
                }
            })
        }
        anim.start()
        return anim
    }
}
