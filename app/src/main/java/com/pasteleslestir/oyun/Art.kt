package com.pasteleslestir.oyun

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Taş desenleri. Hepsi 0..100 birimlik kare içinde, basit şekillerle kodla çizilir (telifsiz). */
sealed class Sh {
    /** color = 0 ise taşın yüz rengiyle çizilir (ör. simidin deliği). */
    class Circle(val cx: Float, val cy: Float, val r: Float, val color: Int) : Sh()
    class Oval(val cx: Float, val cy: Float, val rx: Float, val ry: Float, val color: Int) : Sh()
    class Box(val x: Float, val y: Float, val w: Float, val h: Float, val rad: Float, val color: Int) : Sh()
    class Fill(val d: String, val color: Int) : Sh() { val path: Path = Art.parse(d) }
    class Line(val d: String, val color: Int, val width: Float) : Sh() { val path: Path = Art.parse(d) }
}

object Art {
    val shapes: Map<String, List<Sh>> by lazy {
        mapOf(
        "cay" to listOf(
            Sh.Oval(50.0f, 82.0f, 30.0f, 7.0f, 0xFFD9D2C5.toInt()),
            Sh.Oval(50.0f, 80.0f, 26.0f, 5.0f, 0xFFEEE8DE.toInt()),
            Sh.Fill("M33 20 L67 20 Q62 38 58 50 Q66 64 63 78 L37 78 Q34 64 42 50 Q38 38 33 20 Z", 0xFFF4F1EC.toInt()),
            Sh.Fill("M36 32 L64 32 Q60 42 57 50 Q64 63 61.5 75 L38.5 75 Q36 63 43 50 Q40 42 36 32 Z", 0xFFC8553D.toInt()),
            Sh.Line("M33 20 L67 20", 0xFF8E8A99.toInt(), 2.5f)
        ),
        "simit" to listOf(
            Sh.Circle(50.0f, 50.0f, 34.0f, 0xFFC98A4B.toInt()),
            Sh.Circle(50.0f, 50.0f, 15.0f, 0.toInt()),
            Sh.Oval(75.0f, 50.0f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(71.65061978957348f, 62.50002650906507f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(62.49994698181364f, 71.65066570458858f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(49.99990816987242f, 74.99999999983135f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(37.49989396385216f, 71.65057387426626f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(28.349288380688435f, 62.49986745439356f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(25.00000000067462f, 49.99981633974485f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(28.34947204133309f, 37.499814436938046f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(37.50021207319517f, 28.349242466257575f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(50.00027549038274f, 25.0000000015179f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(62.500265089807414f, 28.349517957224556f, 2.6f, 1.6f, 0xFFFFF3DC.toInt()),
            Sh.Oval(71.65080344788117f, 37.50029160095257f, 2.6f, 1.6f, 0xFFFFF3DC.toInt())
        ),
        "marti" to listOf(
            Sh.Fill("M12 52 Q30 30 48 52 Q50 50 52 52 Q70 30 88 52 Q70 42 52 58 Q50 60 48 58 Q30 42 12 52 Z", 0xFF4F6D9A.toInt()),
            Sh.Oval(50.0f, 58.0f, 5.0f, 4.0f, 0xFF4F6D9A.toInt()),
            Sh.Fill("M50 62 L46 70 L54 70 Z", 0xFFF2C14E.toInt())
        ),
        "vapur" to listOf(
            Sh.Fill("M14 60 L86 60 L76 78 L24 78 Z", 0xFF4F6D9A.toInt()),
            Sh.Box(26.0f, 46.0f, 48.0f, 14.0f, 3.0f, 0xFFFFFFFF.toInt()),
            Sh.Box(30.0f, 49.0f, 6.0f, 6.0f, 1.5f, 0xFF6FA8DC.toInt()),
            Sh.Box(40.0f, 49.0f, 6.0f, 6.0f, 1.5f, 0xFF6FA8DC.toInt()),
            Sh.Box(50.0f, 49.0f, 6.0f, 6.0f, 1.5f, 0xFF6FA8DC.toInt()),
            Sh.Box(60.0f, 49.0f, 6.0f, 6.0f, 1.5f, 0xFF6FA8DC.toInt()),
            Sh.Box(42.0f, 30.0f, 10.0f, 16.0f, 2.0f, 0xFFE0697A.toInt()),
            Sh.Box(42.0f, 30.0f, 10.0f, 4.0f, 1.0f, 0xFF4E4A57.toInt()),
            Sh.Line("M10 86 Q22 80 34 86 Q46 92 58 86 Q70 80 82 86", 0xFF6FA8DC.toInt(), 3.0f)
        ),
        "galata" to listOf(
            Sh.Fill("M50 10 L66 36 L34 36 Z", 0xFF4F6D9A.toInt()),
            Sh.Box(36.0f, 36.0f, 28.0f, 8.0f, 2.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(38.0f, 44.0f, 24.0f, 42.0f, 3.0f, 0xFFE8DCCB.toInt()),
            Sh.Box(46.0f, 52.0f, 8.0f, 12.0f, 4.0f, 0xFF4E4A57.toInt()),
            Sh.Box(46.0f, 70.0f, 8.0f, 10.0f, 4.0f, 0xFF4E4A57.toInt()),
            Sh.Box(33.0f, 86.0f, 34.0f, 5.0f, 2.0f, 0xFFC9B79F.toInt())
        ),
        "kizkulesi" to listOf(
            Sh.Oval(50.0f, 80.0f, 38.0f, 8.0f, 0xFF6FA8DC.toInt()),
            Sh.Box(28.0f, 64.0f, 44.0f, 14.0f, 3.0f, 0xFFE8DCCB.toInt()),
            Sh.Box(43.0f, 30.0f, 14.0f, 36.0f, 2.0f, 0xFFF4EDE2.toInt()),
            Sh.Fill("M42 30 L50 14 L58 30 Z", 0xFF8E8A99.toInt()),
            Sh.Box(47.0f, 40.0f, 6.0f, 9.0f, 3.0f, 0xFF4E4A57.toInt()),
            Sh.Box(34.0f, 68.0f, 6.0f, 6.0f, 1.5f, 0xFF4E4A57.toInt()),
            Sh.Box(60.0f, 68.0f, 6.0f, 6.0f, 1.5f, 0xFF4E4A57.toInt())
        ),
        "kedi" to listOf(
            Sh.Fill("M24 40 L28 14 L44 30 Z", 0xFFF4A261.toInt()),
            Sh.Fill("M76 40 L72 14 L56 30 Z", 0xFFF4A261.toInt()),
            Sh.Oval(50.0f, 52.0f, 30.0f, 27.0f, 0xFFF4A261.toInt()),
            Sh.Fill("M28 20 L40 32 L31 36 Z", 0xFFF29BB0.toInt()),
            Sh.Fill("M72 20 L60 32 L69 36 Z", 0xFFF29BB0.toInt()),
            Sh.Oval(39.0f, 48.0f, 4.0f, 5.0f, 0xFF4E4A57.toInt()),
            Sh.Oval(61.0f, 48.0f, 4.0f, 5.0f, 0xFF4E4A57.toInt()),
            Sh.Fill("M46 58 L54 58 L50 63 Z", 0xFFF29BB0.toInt()),
            Sh.Line("M50 63 Q45 69 40 66 M50 63 Q55 69 60 66", 0xFF4E4A57.toInt(), 2.0f),
            Sh.Line("M20 56 L33 58 M20 64 L33 62 M80 56 L67 58 M80 64 L67 62", 0xFF4E4A57.toInt(), 1.6f)
        ),
        "lale" to listOf(
            Sh.Line("M50 50 Q48 72 50 90", 0xFF7FC29B.toInt(), 4.0f),
            Sh.Fill("M50 78 Q30 72 26 56 Q42 60 50 76 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M30 22 Q30 48 50 56 Q70 48 70 22 Q62 32 58 26 Q54 18 50 14 Q46 18 42 26 Q38 32 30 22 Z", 0xFFE0697A.toInt())
        ),
        "kalp" to listOf(
            Sh.Fill("M50 82 Q14 58 18 36 Q22 18 38 18 Q48 18 50 30 Q52 18 62 18 Q78 18 82 36 Q86 58 50 82 Z", 0xFFF29BB0.toInt())
        ),
        "yaprak" to listOf(
            Sh.Fill("M22 78 Q20 30 78 22 Q80 70 22 78 Z", 0xFF7FC29B.toInt()),
            Sh.Line("M24 76 Q46 52 70 30", 0xFFFFFFFF.toInt(), 2.5f)
        ),
        "damla" to listOf(
            Sh.Fill("M50 14 Q74 46 74 60 Q74 84 50 84 Q26 84 26 60 Q26 46 50 14 Z", 0xFF6FA8DC.toInt()),
            Sh.Oval(40.0f, 62.0f, 5.0f, 8.0f, 0xFFCFE3F6.toInt())
        ),
        "cicek" to listOf(
            Sh.Circle(50.0f, 30.0f, 14.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(70.0f, 46.0f, 14.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(62.0f, 70.0f, 14.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(38.0f, 70.0f, 14.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(30.0f, 46.0f, 14.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(50.0f, 52.0f, 11.0f, 0xFFF2C14E.toInt())
        ),
        "elmas" to listOf(
            Sh.Fill("M30 24 L70 24 L84 40 L50 84 L16 40 Z", 0xFF5FB3B3.toInt()),
            Sh.Fill("M16 40 L84 40 L50 84 Z", 0xFF4A9C9C.toInt()),
            Sh.Line("M30 24 L40 40 L50 24 L60 40 L70 24", 0xFFFFFFFF.toInt(), 2.0f)
        ),
        "bulut" to listOf(
            Sh.Circle(36.0f, 56.0f, 16.0f, 0xFF9CC5EC.toInt()),
            Sh.Circle(54.0f, 46.0f, 20.0f, 0xFF9CC5EC.toInt()),
            Sh.Circle(70.0f, 58.0f, 14.0f, 0xFF9CC5EC.toInt()),
            Sh.Box(24.0f, 56.0f, 56.0f, 16.0f, 8.0f, 0xFF9CC5EC.toInt())
        ),
        "gunes" to listOf(
            Sh.Circle(50.0f, 50.0f, 18.0f, 0xFFF2C14E.toInt()),
            Sh.Line("M76.0 50.0 L86.0 50.0", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M68.4 68.4 L75.5 75.4", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M50.0 76.0 L50.0 86.0", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M31.6 68.4 L24.6 75.5", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M24.0 50.0 L14.0 50.1", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M31.6 31.7 L24.5 24.6", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M49.9 24.0 L49.9 14.0", 0xFFF4A261.toInt(), 5.0f),
            Sh.Line("M68.3 31.6 L75.4 24.5", 0xFFF4A261.toInt(), 5.0f)
        ),
        "nota" to listOf(
            Sh.Oval(34.0f, 72.0f, 12.0f, 9.0f, 0xFF4E4A57.toInt()),
            Sh.Oval(68.0f, 64.0f, 12.0f, 9.0f, 0xFF4E4A57.toInt()),
            Sh.Box(42.0f, 26.0f, 5.0f, 47.0f, 2.0f, 0xFF4E4A57.toInt()),
            Sh.Box(76.0f, 18.0f, 5.0f, 47.0f, 2.0f, 0xFF4E4A57.toInt()),
            Sh.Fill("M42 26 L81 18 L81 28 L42 36 Z", 0xFF4E4A57.toInt())
        ),
        "yildiz" to listOf(
            Sh.Fill("M50 12 L60 38 L88 40 L66 58 L74 86 L50 70 L26 86 L34 58 L12 40 L40 38 Z", 0xFFF2C14E.toInt())
        ),
        "cilek" to listOf(
            Sh.Fill("M50 86 Q22 70 24 44 Q30 32 50 34 Q70 32 76 44 Q78 70 50 86 Z", 0xFFE0697A.toInt()),
            Sh.Fill("M36 34 L50 22 L64 34 L56 36 L50 30 L44 36 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(40.0f, 48.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt()),
            Sh.Oval(56.0f, 46.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt()),
            Sh.Oval(48.0f, 60.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt()),
            Sh.Oval(64.0f, 60.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt()),
            Sh.Oval(36.0f, 62.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt()),
            Sh.Oval(52.0f, 74.0f, 1.8f, 2.6f, 0xFFFFE9A8.toInt())
        )
        )
    }

    /** Basit SVG yol çözücü: M, L, Q, C, Z (mutlak koordinatlar). */
    fun parse(d: String): Path {
        val p = Path()
        val tok = d.replace(",", " ").trim().split(Regex("\\s+|(?=[MLQCZ])|(?<=[MLQCZ])")).filter { it.isNotBlank() }
        var i = 0
        var cmd = 'M'
        fun num(): Float = tok[i++].toFloat()
        while (i < tok.size) {
            val t = tok[i]
            if (t.length == 1 && t[0] in "MLQCZ") { cmd = t[0]; i++; if (cmd == 'Z') { p.close(); continue } }
            when (cmd) {
                'M' -> { p.moveTo(num(), num()); cmd = 'L' }
                'L' -> p.lineTo(num(), num())
                'Q' -> p.quadTo(num(), num(), num(), num())
                'C' -> p.cubicTo(num(), num(), num(), num(), num(), num())
                else -> i++
            }
        }
        return p
    }

    private val oval = RectF()

    /** [name] desenini (left, top) köşeli, size boyutlu kareye çizer. */
    fun draw(canvas: Canvas, name: String, left: Float, top: Float, size: Float, face: Int, fill: Paint, line: Paint, alpha: Int = 255) {
        val list = shapes[name] ?: return
        canvas.save()
        canvas.translate(left, top)
        val k = size / 100f
        canvas.scale(k, k)
        for (s in list) {
            when (s) {
                is Sh.Circle -> { fill.color = if (s.color == 0) face else s.color; fill.alpha = alpha; canvas.drawCircle(s.cx, s.cy, s.r, fill) }
                is Sh.Oval -> { fill.color = s.color; fill.alpha = alpha; oval.set(s.cx - s.rx, s.cy - s.ry, s.cx + s.rx, s.cy + s.ry); canvas.drawOval(oval, fill) }
                is Sh.Box -> { fill.color = s.color; fill.alpha = alpha; oval.set(s.x, s.y, s.x + s.w, s.y + s.h); canvas.drawRoundRect(oval, s.rad, s.rad, fill) }
                is Sh.Fill -> { fill.color = s.color; fill.alpha = alpha; canvas.drawPath(s.path, fill) }
                is Sh.Line -> { line.color = s.color; line.alpha = alpha; line.strokeWidth = s.width; canvas.drawPath(s.path, line) }
            }
        }
        fill.alpha = 255
        line.alpha = 255
        canvas.restore()
    }
}
