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
        ),
        "balon" to listOf(
            Sh.Fill("M50 12 Q78 12 78 40 Q78 56 58 68 L42 68 Q22 56 22 40 Q22 12 50 12 Z", 0xFFF4A261.toInt()),
            Sh.Fill("M50 12 Q62 12 64 40 Q64 56 54 68 L46 68 Q36 56 36 40 Q38 12 50 12 Z", 0xFFF2C14E.toInt()),
            Sh.Fill("M50 12 Q54 14 55 40 Q55 56 50 68 Q45 56 45 40 Q46 14 50 12 Z", 0xFFE0697A.toInt()),
            Sh.Line("M43 68 L45 76 M57 68 L55 76", 0xFFB07A55.toInt(), 2.0f),
            Sh.Box(42.0f, 76.0f, 16.0f, 11.0f, 3.0f, 0xFFB07A55.toInt())
        ),
        "peribacasi" to listOf(
            Sh.Fill("M24 88 Q26 60 32 46 L44 46 Q48 64 50 88 Z", 0xFFE8D3A8.toInt()),
            Sh.Oval(38.0f, 44.0f, 12.0f, 7.0f, 0xFFA47551.toInt()),
            Sh.Fill("M50 88 Q54 52 62 32 L72 32 Q78 56 80 88 Z", 0xFFEBD9B4.toInt()),
            Sh.Oval(67.0f, 30.0f, 13.0f, 8.0f, 0xFFA47551.toInt()),
            Sh.Box(34.0f, 62.0f, 6.0f, 9.0f, 3.0f, 0xFFB9956A.toInt()),
            Sh.Box(63.0f, 52.0f, 6.0f, 9.0f, 3.0f, 0xFFB9956A.toInt()),
            Sh.Box(14.0f, 86.0f, 72.0f, 5.0f, 2.0f, 0xFFD8C090.toInt())
        ),
        "testi" to listOf(
            Sh.Fill("M38 22 L62 22 L60 30 Q78 40 76 62 Q74 82 50 86 Q26 82 24 62 Q22 40 40 30 Z", 0xFFC9784A.toInt()),
            Sh.Box(36.0f, 16.0f, 28.0f, 8.0f, 3.0f, 0xFFB2653B.toInt()),
            Sh.Line("M62 34 Q80 34 78 52", 0xFFB2653B.toInt(), 4.0f),
            Sh.Line("M30 58 Q50 66 70 58", 0xFFF2C14E.toInt(), 3.0f),
            Sh.Line("M32 66 Q50 74 68 66", 0xFFF4EDE2.toInt(), 2.0f)
        ),
        "at" to listOf(
            Sh.Fill("M30 86 L34 56 Q30 40 40 26 L36 14 L46 22 Q60 18 70 34 L80 50 Q82 58 74 58 L62 52 Q58 66 66 86 Z", 0xFFB07A55.toInt()),
            Sh.Fill("M40 26 Q30 34 30 50 L26 70 Q34 50 42 40 Z", 0xFF6B4428.toInt()),
            Sh.Circle(58.0f, 34.0f, 2.6f, 0xFF4E4A57.toInt()),
            Sh.Oval(76.0f, 54.0f, 2.0f, 1.5f, 0xFF4E4A57.toInt())
        ),
        "uzum" to listOf(
            Sh.Line("M50 12 Q50 22 54 26", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M54 22 Q70 10 80 22 Q66 30 54 22 Z", 0xFF7FC29B.toInt()),
            Sh.Circle(36.0f, 34.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(52.0f, 34.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(68.0f, 34.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(44.0f, 48.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(60.0f, 48.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(36.0f, 62.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(52.0f, 62.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(44.0f, 76.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(28.0f, 48.0f, 8.0f, 0xFFA88BD8.toInt()),
            Sh.Circle(34.0f, 31.0f, 2.0f, 0xFFD9C8F2.toInt()),
            Sh.Circle(50.0f, 31.0f, 2.0f, 0xFFD9C8F2.toInt()),
            Sh.Circle(66.0f, 31.0f, 2.0f, 0xFFD9C8F2.toInt()),
            Sh.Circle(42.0f, 45.0f, 2.0f, 0xFFD9C8F2.toInt()),
            Sh.Circle(58.0f, 45.0f, 2.0f, 0xFFD9C8F2.toInt()),
            Sh.Circle(50.0f, 59.0f, 2.0f, 0xFFD9C8F2.toInt())
        ),
        "kayaev" to listOf(
            Sh.Fill("M14 86 Q20 40 50 20 Q80 40 86 86 Z", 0xFFE6C9A0.toInt()),
            Sh.Box(28.0f, 50.0f, 10.0f, 14.0f, 5.0f, 0xFF8C6A4A.toInt()),
            Sh.Box(46.0f, 40.0f, 9.0f, 12.0f, 4.5f, 0xFF8C6A4A.toInt()),
            Sh.Box(62.0f, 54.0f, 10.0f, 14.0f, 5.0f, 0xFF8C6A4A.toInt()),
            Sh.Box(42.0f, 66.0f, 14.0f, 20.0f, 7.0f, 0xFF6E4F35.toInt())
        ),
        "zeytin" to listOf(
            Sh.Line("M18 80 Q46 54 84 22", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M36 64 Q30 46 46 40 Q46 58 36 64 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M56 46 Q72 34 78 46 Q66 54 56 46 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M66 34 Q62 18 76 14 Q76 30 66 34 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(30.0f, 54.0f, 7.0f, 9.0f, 0xFF4F8F5E.toInt()),
            Sh.Oval(52.0f, 62.0f, 7.0f, 9.0f, 0xFF3E4A2E.toInt()),
            Sh.Oval(70.0f, 48.0f, 6.0f, 8.0f, 0xFF4F8F5E.toInt())
        ),
        "efes" to listOf(
            Sh.Box(14.0f, 78.0f, 72.0f, 8.0f, 2.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(18.0f, 30.0f, 64.0f, 10.0f, 2.0f, 0xFFE8DCCB.toInt()),
            Sh.Fill("M14 30 L50 14 L86 30 Z", 0xFFE8DCCB.toInt()),
            Sh.Box(22.0f, 40.0f, 8.0f, 38.0f, 2.0f, 0xFFF4EDE2.toInt()),
            Sh.Box(36.0f, 40.0f, 8.0f, 38.0f, 2.0f, 0xFFF4EDE2.toInt()),
            Sh.Box(50.0f, 40.0f, 8.0f, 38.0f, 2.0f, 0xFFF4EDE2.toInt()),
            Sh.Box(64.0f, 40.0f, 8.0f, 38.0f, 2.0f, 0xFFF4EDE2.toInt()),
            Sh.Box(78.0f, 40.0f, 0.1f, 0.1f, 0.0f, 0xFFF4EDE2.toInt())
        ),
        "incir" to listOf(
            Sh.Fill("M50 18 Q56 30 66 40 Q82 60 70 78 Q60 88 50 88 Q40 88 30 78 Q18 60 34 40 Q44 30 50 18 Z", 0xFF8E5C9E.toInt()),
            Sh.Line("M50 18 L50 10", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M50 14 Q62 4 70 12 Q60 18 50 14 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(44.0f, 52.0f, 4.0f, 8.0f, 0xFFB48CC0.toInt())
        ),
        "yelkenli" to listOf(
            Sh.Fill("M50 14 L50 64 L22 64 Z", 0xFFDCE8F3.toInt()),
            Sh.Fill("M54 22 L54 64 L76 64 Z", 0xFFE8879A.toInt()),
            Sh.Box(49.0f, 12.0f, 3.0f, 56.0f, 1.0f, 0xFFB07A55.toInt()),
            Sh.Fill("M14 68 L86 68 L76 80 L24 80 Z", 0xFF4F6D9A.toInt()),
            Sh.Line("M10 88 Q22 82 34 88 Q46 94 58 88 Q70 82 82 88", 0xFF6FA8DC.toInt(), 3.0f)
        ),
        "denizyildizi" to listOf(
            Sh.Fill("M50 12 L60 40 L88 42 L64 58 L72 86 L50 68 L28 86 L36 58 L12 42 L40 40 Z", 0xFFF4A07A.toInt()),
            Sh.Circle(50.0f, 26.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(50.0f, 40.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(64.0f, 46.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(76.0f, 44.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(36.0f, 46.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(24.0f, 44.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(58.0f, 64.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(42.0f, 64.0f, 2.2f, 0xFFFFE1CC.toInt()),
            Sh.Circle(50.0f, 54.0f, 2.2f, 0xFFFFE1CC.toInt())
        ),
        "ahtapot" to listOf(
            Sh.Oval(50.0f, 40.0f, 24.0f, 24.0f, 0xFFE8879A.toInt()),
            Sh.Line("M32 56 Q26 72 20 86", 0xFFE8879A.toInt(), 6.0f),
            Sh.Line("M42 56 Q39 72 36 86", 0xFFE8879A.toInt(), 6.0f),
            Sh.Line("M50 56 Q50 72 50 86", 0xFFE8879A.toInt(), 6.0f),
            Sh.Line("M58 56 Q61 72 64 86", 0xFFE8879A.toInt(), 6.0f),
            Sh.Line("M68 56 Q74 72 80 86", 0xFFE8879A.toInt(), 6.0f),
            Sh.Circle(42.0f, 40.0f, 4.0f, 0xFFFFFFFF.toInt()),
            Sh.Circle(58.0f, 40.0f, 4.0f, 0xFFFFFFFF.toInt()),
            Sh.Circle(42.0f, 41.0f, 2.0f, 0xFF4E4A57.toInt()),
            Sh.Circle(58.0f, 41.0f, 2.0f, 0xFF4E4A57.toInt())
        ),
        "portakal" to listOf(
            Sh.Circle(50.0f, 56.0f, 30.0f, 0xFFF4A261.toInt()),
            Sh.Circle(42.0f, 48.0f, 5.0f, 0xFFF8C08F.toInt()),
            Sh.Line("M50 26 L52 16", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M52 20 Q66 8 76 18 Q64 26 52 20 Z", 0xFF7FC29B.toInt())
        ),
        "kaplumbaga" to listOf(
            Sh.Oval(78.0f, 52.0f, 9.0f, 7.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(30.0f, 36.0f, 7.0f, 5.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(30.0f, 70.0f, 7.0f, 5.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(66.0f, 34.0f, 7.0f, 5.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(66.0f, 70.0f, 7.0f, 5.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(18.0f, 52.0f, 6.0f, 3.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(48.0f, 52.0f, 28.0f, 22.0f, 0xFF5E9C6A.toInt()),
            Sh.Fill("M48 36 L60 44 L60 60 L48 68 L36 60 L36 44 Z", 0xFF7DB58A.toInt()),
            Sh.Circle(82.0f, 50.0f, 1.6f, 0xFF4E4A57.toInt())
        ),
        "pamukkale" to listOf(
            Sh.Box(12.0f, 74.0f, 76.0f, 12.0f, 4.0f, 0xFFD3E4EF.toInt()),
            Sh.Box(20.0f, 58.0f, 60.0f, 14.0f, 4.0f, 0xFFDDEBF4.toInt()),
            Sh.Box(28.0f, 42.0f, 44.0f, 14.0f, 4.0f, 0xFFE7F1F8.toInt()),
            Sh.Box(36.0f, 30.0f, 28.0f, 10.0f, 4.0f, 0xFF9CC58A.toInt()),
            Sh.Oval(50.0f, 72.0f, 24.0f, 3.0f, 0xFFBFDDF2.toInt()),
            Sh.Oval(50.0f, 56.0f, 18.0f, 3.0f, 0xFFBFDDF2.toInt()),
            Sh.Oval(50.0f, 40.0f, 12.0f, 3.0f, 0xFFBFDDF2.toInt()),
            Sh.Box(12.0f, 86.0f, 76.0f, 4.0f, 2.0f, 0xFFCFE3F0.toInt())
        ),
        "palmiye" to listOf(
            Sh.Fill("M48 88 Q46 60 52 34 L56 34 Q52 60 54 88 Z", 0xFFB07A55.toInt()),
            Sh.Fill("M54 34 Q30 20 14 36 Q34 30 54 36 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M54 34 Q78 20 90 36 Q70 30 54 36 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M54 34 Q44 10 26 12 Q44 18 52 36 Z", 0xFF4F8F5E.toInt()),
            Sh.Fill("M54 34 Q66 10 82 14 Q64 18 56 36 Z", 0xFF4F8F5E.toInt()),
            Sh.Circle(50.0f, 40.0f, 3.6f, 0xFFB07A55.toInt()),
            Sh.Circle(57.0f, 40.0f, 3.6f, 0xFFB07A55.toInt()),
            Sh.Oval(50.0f, 88.0f, 20.0f, 3.0f, 0xFFE8D3A8.toInt())
        ),
        "karpuz" to listOf(
            Sh.Fill("M12 40 L88 40 Q86 80 50 82 Q14 80 12 40 Z", 0xFF4F8F5E.toInt()),
            Sh.Fill("M17 40 L83 40 Q80 74 50 76 Q20 74 17 40 Z", 0xFFEAF5D8.toInt()),
            Sh.Fill("M21 40 L79 40 Q76 70 50 71 Q24 70 21 40 Z", 0xFFEF6F7C.toInt()),
            Sh.Oval(36.0f, 50.0f, 1.6f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Oval(50.0f, 56.0f, 1.6f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Oval(64.0f, 50.0f, 1.6f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Oval(42.0f, 62.0f, 1.6f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Oval(58.0f, 62.0f, 1.6f, 2.8f, 0xFF4E4A57.toInt())
        ),
        "kabuk" to listOf(
            Sh.Fill("M50 84 L16 44 Q22 20 50 16 Q78 20 84 44 Z", 0xFFF6C9B4.toInt()),
            Sh.Line("M50 82 L26 22", 0xFFE59F86.toInt(), 2.5f),
            Sh.Line("M50 82 L38 22", 0xFFE59F86.toInt(), 2.5f),
            Sh.Line("M50 82 L50 22", 0xFFE59F86.toInt(), 2.5f),
            Sh.Line("M50 82 L62 22", 0xFFE59F86.toInt(), 2.5f),
            Sh.Line("M50 82 L74 22", 0xFFE59F86.toInt(), 2.5f),
            Sh.Box(42.0f, 80.0f, 16.0f, 8.0f, 3.0f, 0xFFE59F86.toInt())
        ),
        "findik" to listOf(
            Sh.Fill("M28 50 Q28 26 50 22 Q72 26 72 50 Q72 80 50 86 Q28 80 28 50 Z", 0xFFB07A55.toInt()),
            Sh.Fill("M24 40 Q30 14 50 12 Q70 14 76 40 Q64 30 50 34 Q36 30 24 40 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(42.0f, 56.0f, 5.0f, 10.0f, 0xFFC99A73.toInt())
        ),
        "cayyapragi" to listOf(
            Sh.Fill("M50 88 Q20 70 24 40 Q30 18 50 12 Q70 18 76 40 Q80 70 50 88 Z", 0xFF4F8F5E.toInt()),
            Sh.Line("M50 86 L50 18", 0xFFA8D5A2.toInt(), 2.5f),
            Sh.Line("M50 64 L34 52 M50 64 L66 52 M50 46 L38 36 M50 46 L62 36", 0xFFA8D5A2.toInt(), 2.0f)
        ),
        "hamsi" to listOf(
            Sh.Fill("M12 50 Q30 34 66 42 L84 30 L80 50 L84 70 L66 58 Q30 66 12 50 Z", 0xFF8FA9C4.toInt()),
            Sh.Fill("M16 50 Q34 46 66 50 Q34 56 16 50 Z", 0xFFC9DAEB.toInt()),
            Sh.Circle(24.0f, 47.0f, 2.5f, 0xFF4E4A57.toInt())
        ),
        "yaylaevi" to listOf(
            Sh.Box(24.0f, 46.0f, 52.0f, 38.0f, 2.0f, 0xFFB07A55.toInt()),
            Sh.Fill("M16 48 L50 20 L84 48 Z", 0xFFE0697A.toInt()),
            Sh.Box(44.0f, 62.0f, 12.0f, 22.0f, 2.0f, 0xFF7A4E33.toInt()),
            Sh.Box(30.0f, 54.0f, 10.0f, 10.0f, 1.5f, 0xFFBFDDF2.toInt()),
            Sh.Box(60.0f, 54.0f, 10.0f, 10.0f, 1.5f, 0xFFBFDDF2.toInt()),
            Sh.Line("M24 60 L76 60 M24 72 L76 72", 0xFF9A6744.toInt(), 1.5f),
            Sh.Box(8.0f, 84.0f, 84.0f, 6.0f, 3.0f, 0xFFA8D5A2.toInt())
        ),
        "kemence" to listOf(
            Sh.Fill("M40 30 Q36 20 44 14 L56 14 Q64 20 60 30 Q66 50 60 78 Q50 88 40 78 Q34 50 40 30 Z", 0xFFA0623A.toInt()),
            Sh.Box(47.0f, 10.0f, 6.0f, 8.0f, 2.0f, 0xFF7A4528.toInt()),
            Sh.Line("M47 20 L47 78 M50 20 L50 78 M53 20 L53 78", 0xFFF4EDE2.toInt(), 1.0f),
            Sh.Oval(44.0f, 52.0f, 2.0f, 5.0f, 0xFF4E4A57.toInt()),
            Sh.Oval(56.0f, 52.0f, 2.0f, 5.0f, 0xFF4E4A57.toInt()),
            Sh.Line("M20 86 Q50 40 82 30", 0xFFB07A55.toInt(), 2.5f)
        ),
        "misir" to listOf(
            Sh.Fill("M50 12 Q66 24 64 56 Q62 80 50 86 Q38 80 36 56 Q34 24 50 12 Z", 0xFFF2C14E.toInt()),
            Sh.Fill("M50 86 Q22 70 24 36 Q36 54 46 86 Z", 0xFF7FC29B.toInt()),
            Sh.Fill("M50 86 Q78 70 76 36 Q64 54 54 86 Z", 0xFFA8D5A2.toInt()),
            Sh.Line("M40 30 L60 30", 0xFFE3A92F.toInt(), 1.5f),
            Sh.Line("M40 42 L60 42", 0xFFE3A92F.toInt(), 1.5f),
            Sh.Line("M40 54 L60 54", 0xFFE3A92F.toInt(), 1.5f)
        ),
        "kilim" to listOf(
            Sh.Box(16.0f, 16.0f, 68.0f, 68.0f, 4.0f, 0xFFC85C5C.toInt()),
            Sh.Fill("M50 22 L76 50 L50 78 L24 50 Z", 0xFFF4EDE2.toInt()),
            Sh.Fill("M50 34 L64 50 L50 66 L36 50 Z", 0xFF3E6E8E.toInt()),
            Sh.Fill("M50 44 L56 50 L50 56 L44 50 Z", 0xFFF2C14E.toInt()),
            Sh.Line("M20 20 L30 20 M70 20 L80 20 M20 80 L30 80 M70 80 L80 80", 0xFFF4EDE2.toInt(), 3.0f)
        ),
        "keci" to listOf(
            Sh.Fill("M30 40 Q20 30 26 18 Q34 26 38 34 Z", 0xFFF4EDE2.toInt()),
            Sh.Fill("M70 40 Q80 30 74 18 Q66 26 62 34 Z", 0xFFF4EDE2.toInt()),
            Sh.Oval(50.0f, 54.0f, 22.0f, 24.0f, 0xFFE6DCCF.toInt()),
            Sh.Oval(50.0f, 72.0f, 12.0f, 10.0f, 0xFFD9CDBE.toInt()),
            Sh.Fill("M28 48 Q16 52 14 44 Q22 40 30 44 Z", 0xFFE6DCCF.toInt()),
            Sh.Fill("M72 48 Q84 52 86 44 Q78 40 70 44 Z", 0xFFE6DCCF.toInt()),
            Sh.Circle(42.0f, 52.0f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Circle(58.0f, 52.0f, 2.8f, 0xFF4E4A57.toInt()),
            Sh.Oval(50.0f, 72.0f, 3.0f, 2.0f, 0xFFF29BB0.toInt()),
            Sh.Line("M30 40 Q50 30 70 40", 0xFF8E8A99.toInt(), 2.0f)
        ),
        "bugday" to listOf(
            Sh.Line("M50 88 L50 30", 0xFFE0A93B.toInt(), 3.0f),
            Sh.Oval(44.0f, 24.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(56.0f, 24.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(44.0f, 36.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(56.0f, 36.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(44.0f, 48.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(56.0f, 48.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(44.0f, 60.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(56.0f, 60.0f, 5.0f, 8.0f, 0xFFE0A93B.toInt()),
            Sh.Oval(50.0f, 14.0f, 4.0f, 7.0f, 0xFFE0A93B.toInt())
        ),
        "aycicegi" to listOf(
            Sh.Line("M50 60 L50 90", 0xFF7FC29B.toInt(), 4.0f),
            Sh.Oval(72.0f, 46.0f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(69.04814388140719f, 57.00764346593811f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(60.98470775698091f, 65.06137968494735f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(49.97351919588208f, 67.9999840628809f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(38.96943677329787f, 65.03488048036358f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(30.92541212819235f, 56.96175613306045f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(28.00006374845334f, 45.94703843013033f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(30.978410498967047f, 34.94653299393385f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(39.0612113725703f, 26.912231577148297f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(50.07944225888917f, 24.000143433933424f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(61.076354770846514f, 26.991729037328362f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Oval(69.10092131898313f, 35.08419472663534f, 7.0f, 4.0f, 0xFFF2C14E.toInt()),
            Sh.Circle(50.0f, 46.0f, 15.0f, 0xFF7A4E33.toInt()),
            Sh.Circle(44.0f, 40.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(50.0f, 38.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(56.0f, 40.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(42.0f, 46.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(50.0f, 46.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(58.0f, 46.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(44.0f, 52.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(50.0f, 54.0f, 1.6f, 0xFF5A3925.toInt()),
            Sh.Circle(56.0f, 52.0f, 1.6f, 0xFF5A3925.toInt())
        ),
        "ankarakale" to listOf(
            Sh.Box(16.0f, 40.0f, 68.0f, 44.0f, 2.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(16.0f, 32.0f, 10.0f, 10.0f, 1.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(34.0f, 32.0f, 10.0f, 10.0f, 1.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(56.0f, 32.0f, 10.0f, 10.0f, 1.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(74.0f, 32.0f, 10.0f, 10.0f, 1.0f, 0xFFD9CBB8.toInt()),
            Sh.Box(42.0f, 60.0f, 16.0f, 24.0f, 8.0f, 0xFF8A7A66.toInt()),
            Sh.Box(28.0f, 52.0f, 7.0f, 10.0f, 3.0f, 0xFF8A7A66.toInt()),
            Sh.Box(65.0f, 52.0f, 7.0f, 10.0f, 3.0f, 0xFF8A7A66.toInt()),
            Sh.Box(8.0f, 84.0f, 84.0f, 5.0f, 2.0f, 0xFFB8A88F.toInt())
        ),
        "ayva" to listOf(
            Sh.Fill("M50 26 Q66 26 70 44 Q82 60 72 78 Q62 90 50 88 Q38 90 28 78 Q18 60 30 44 Q34 26 50 26 Z", 0xFFF2D25C.toInt()),
            Sh.Line("M50 26 L52 16", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M52 18 Q64 8 74 16 Q62 24 52 18 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(40.0f, 56.0f, 4.0f, 9.0f, 0xFFF8E7A0.toInt())
        ),
        "nemrut" to listOf(
            Sh.Box(26.0f, 70.0f, 48.0f, 16.0f, 2.0f, 0xFFC9B79F.toInt()),
            Sh.Fill("M30 70 Q28 40 50 34 Q72 40 70 70 Z", 0xFFE2D2B8.toInt()),
            Sh.Fill("M30 44 Q34 14 50 12 Q66 14 70 44 Q60 36 50 38 Q40 36 30 44 Z", 0xFFC9B79F.toInt()),
            Sh.Oval(42.0f, 52.0f, 4.0f, 2.0f, 0xFF9C8A72.toInt()),
            Sh.Oval(58.0f, 52.0f, 4.0f, 2.0f, 0xFF9C8A72.toInt()),
            Sh.Line("M50 52 L48 60 L52 60 M44 66 L56 66", 0xFF9C8A72.toInt(), 2.0f)
        ),
        "vankedisi" to listOf(
            Sh.Fill("M24 40 L28 14 L44 30 Z", 0xFFE4E0DC.toInt()),
            Sh.Fill("M76 40 L72 14 L56 30 Z", 0xFFE4E0DC.toInt()),
            Sh.Oval(50.0f, 52.0f, 30.0f, 27.0f, 0xFFECE8E4.toInt()),
            Sh.Oval(62.0f, 36.0f, 10.0f, 7.0f, 0xFFE9B97A.toInt()),
            Sh.Fill("M28 20 L40 32 L31 36 Z", 0xFFF29BB0.toInt()),
            Sh.Fill("M72 20 L60 32 L69 36 Z", 0xFFF29BB0.toInt()),
            Sh.Oval(39.0f, 48.0f, 4.5f, 5.5f, 0xFF6FA8DC.toInt()),
            Sh.Oval(61.0f, 48.0f, 4.5f, 5.5f, 0xFFF2C14E.toInt()),
            Sh.Oval(39.0f, 48.0f, 1.5f, 3.5f, 0xFF4E4A57.toInt()),
            Sh.Oval(61.0f, 48.0f, 1.5f, 3.5f, 0xFF4E4A57.toInt()),
            Sh.Fill("M46 58 L54 58 L50 63 Z", 0xFFF29BB0.toInt()),
            Sh.Line("M50 63 Q45 69 40 66 M50 63 Q55 69 60 66", 0xFF4E4A57.toInt(), 2.0f),
            Sh.Line("M20 56 L33 58 M80 56 L67 58", 0xFF8E8A99.toInt(), 1.6f)
        ),
        "agri" to listOf(
            Sh.Fill("M8 84 L44 24 L56 36 L66 28 L92 84 Z", 0xFF8E9BB0.toInt()),
            Sh.Fill("M36 38 L44 24 L56 36 L52 42 L46 36 L40 44 Z", 0xFFFFFFFF.toInt()),
            Sh.Fill("M60 34 L66 28 L72 40 L66 38 Z", 0xFFFFFFFF.toInt()),
            Sh.Box(8.0f, 82.0f, 84.0f, 6.0f, 3.0f, 0xFFA8D5A2.toInt())
        ),
        "ibrik" to listOf(
            Sh.Fill("M36 40 Q26 60 32 76 Q40 88 50 88 Q62 88 68 76 Q74 60 64 40 Z", 0xFFC08A4A.toInt()),
            Sh.Box(38.0f, 30.0f, 24.0f, 10.0f, 3.0f, 0xFFA8743A.toInt()),
            Sh.Fill("M44 30 L50 18 L56 30 Z", 0xFFA8743A.toInt()),
            Sh.Line("M68 50 Q86 40 86 26", 0xFFA8743A.toInt(), 4.0f),
            Sh.Line("M34 48 Q18 56 30 72", 0xFFA8743A.toInt(), 4.0f),
            Sh.Line("M36 62 Q50 68 64 62", 0xFFF2C14E.toInt(), 2.0f)
        ),
        "kayisi" to listOf(
            Sh.Circle(42.0f, 56.0f, 22.0f, 0xFFF4A447.toInt()),
            Sh.Circle(60.0f, 52.0f, 20.0f, 0xFFF7B25E.toInt()),
            Sh.Line("M52 34 Q54 24 58 20", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M56 24 Q70 12 80 22 Q68 30 56 24 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(38.0f, 52.0f, 4.0f, 7.0f, 0xFFFBD09A.toInt())
        ),
        "kartal" to listOf(
            Sh.Fill("M50 40 Q30 22 8 30 Q24 34 30 44 Q20 46 14 56 Q34 52 42 58 L50 66 L58 58 Q66 52 86 56 Q80 46 70 44 Q76 34 92 30 Q70 22 50 40 Z", 0xFF8A6A4E.toInt()),
            Sh.Circle(50.0f, 34.0f, 8.0f, 0xFFFFFFFF.toInt()),
            Sh.Fill("M56 32 L64 36 L56 38 Z", 0xFFF2C14E.toInt()),
            Sh.Circle(51.0f, 32.0f, 1.6f, 0xFF4E4A57.toInt()),
            Sh.Fill("M44 66 L50 80 L56 66 Z", 0xFF8A6A4E.toInt())
        ),
        "nazar" to listOf(
            Sh.Circle(50.0f, 50.0f, 34.0f, 0xFF2F5FA8.toInt()),
            Sh.Circle(50.0f, 50.0f, 24.0f, 0xFFFFFFFF.toInt()),
            Sh.Circle(50.0f, 50.0f, 16.0f, 0xFF6FA8DC.toInt()),
            Sh.Circle(50.0f, 50.0f, 8.0f, 0xFF4E4A57.toInt()),
            Sh.Circle(46.0f, 46.0f, 2.5f, 0xFFFFFFFF.toInt())
        ),
        "kahve" to listOf(
            Sh.Oval(50.0f, 78.0f, 32.0f, 7.0f, 0xFFE3D3BE.toInt()),
            Sh.Fill("M28 40 L72 40 Q70 72 50 74 Q30 72 28 40 Z", 0xFFDDEAF5.toInt()),
            Sh.Line("M72 46 Q84 48 82 58 Q80 66 70 64", 0xFFDDEAF5.toInt(), 4.0f),
            Sh.Oval(50.0f, 40.0f, 22.0f, 5.0f, 0xFF6B4428.toInt()),
            Sh.Oval(46.0f, 39.0f, 6.0f, 1.6f, 0xFFC8A27C.toInt()),
            Sh.Line("M30 54 Q50 60 70 54", 0xFFE0697A.toInt(), 2.5f)
        ),
        "cezve" to listOf(
            Sh.Fill("M30 36 L62 36 L66 76 Q50 84 34 76 Z", 0xFFC9853F.toInt()),
            Sh.Box(28.0f, 32.0f, 38.0f, 6.0f, 3.0f, 0xFFB06E2F.toInt()),
            Sh.Box(62.0f, 40.0f, 30.0f, 6.0f, 3.0f, 0xFF7A4E33.toInt()),
            Sh.Line("M34 56 L66 56", 0xFFF2C14E.toInt(), 2.0f),
            Sh.Fill("M28 34 L22 28 L32 32 Z", 0xFFB06E2F.toInt())
        ),
        "lokum" to listOf(
            Sh.Box(16.0f, 46.0f, 30.0f, 30.0f, 6.0f, 0xFFF6B6C8.toInt()),
            Sh.Box(54.0f, 46.0f, 30.0f, 30.0f, 6.0f, 0xFFF6B6C8.toInt()),
            Sh.Box(35.0f, 22.0f, 30.0f, 30.0f, 6.0f, 0xFFFBD2DE.toInt()),
            Sh.Circle(24.0f, 54.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(36.0f, 60.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(28.0f, 68.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(62.0f, 54.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(74.0f, 62.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(66.0f, 70.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(44.0f, 30.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(56.0f, 36.0f, 1.6f, 0xFFFFFFFF.toInt()),
            Sh.Circle(48.0f, 44.0f, 1.6f, 0xFFFFFFFF.toInt())
        ),
        "baklava" to listOf(
            Sh.Fill("M50 18 L84 50 L50 82 L16 50 Z", 0xFFE6B65C.toInt()),
            Sh.Fill("M50 26 L76 50 L50 74 L24 50 Z", 0xFFF2CD7A.toInt()),
            Sh.Line("M26 50 L74 50 M50 26 L50 74", 0xFFD4A043.toInt(), 1.5f),
            Sh.Circle(50.0f, 50.0f, 6.0f, 0xFF7FB069.toInt()),
            Sh.Circle(48.0f, 48.0f, 2.0f, 0xFFA8D18D.toInt())
        ),
        "cini" to listOf(
            Sh.Circle(50.0f, 50.0f, 36.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(50.0f, 50.0f, 31.0f, 0xFFFFFFFF.toInt()),
            Sh.Fill("M50 50 Q68.0 58.0 78.0 50.0 Q68.0 42.0 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 50 Q52.1 69.6 64.0 74.2 Q65.9 61.6 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 50 Q34.1 61.6 36.0 74.2 Q47.9 69.6 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 50 Q32.0 42.0 22.0 50.0 Q32.0 58.0 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 50 Q47.9 30.4 36.0 25.8 Q34.1 38.4 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 50 Q65.9 38.4 64.0 25.8 Q52.1 30.4 50 50 Z", 0xFF2F6DB5.toInt()),
            Sh.Circle(50.0f, 50.0f, 6.0f, 0xFFE0697A.toInt())
        ),
        "zar" to listOf(
            Sh.Box(20.0f, 20.0f, 60.0f, 60.0f, 12.0f, 0xFFFFFFFF.toInt()),
            Sh.Line("M32 20 L68 20 Q80 20 80 32 L80 68 Q80 80 68 80 L32 80 Q20 80 20 68 L20 32 Q20 20 32 20 Z", 0xFF8E8A99.toInt(), 2.5f),
            Sh.Circle(34.0f, 34.0f, 5.5f, 0xFF4E4A57.toInt()),
            Sh.Circle(66.0f, 34.0f, 5.5f, 0xFF4E4A57.toInt()),
            Sh.Circle(50.0f, 50.0f, 5.5f, 0xFF4E4A57.toInt()),
            Sh.Circle(34.0f, 66.0f, 5.5f, 0xFF4E4A57.toInt()),
            Sh.Circle(66.0f, 66.0f, 5.5f, 0xFF4E4A57.toInt())
        ),
        "nar" to listOf(
            Sh.Circle(50.0f, 56.0f, 30.0f, 0xFFD2384F.toInt()),
            Sh.Fill("M40 26 L44 16 L50 24 L56 16 L60 26 Z", 0xFFB52A40.toInt()),
            Sh.Oval(40.0f, 48.0f, 5.0f, 8.0f, 0xFFE87A8B.toInt())
        ),
        "bakukale" to listOf(
            Sh.Fill("M30 86 L30 30 Q30 14 50 14 Q70 14 70 30 L70 86 Z", 0xFFD9C3A0.toInt()),
            Sh.Box(62.0f, 30.0f, 18.0f, 56.0f, 2.0f, 0xFFCFB792.toInt()),
            Sh.Box(36.0f, 30.0f, 6.0f, 9.0f, 3.0f, 0xFF8C7458.toInt()),
            Sh.Box(36.0f, 48.0f, 6.0f, 9.0f, 3.0f, 0xFF8C7458.toInt()),
            Sh.Box(36.0f, 66.0f, 6.0f, 9.0f, 3.0f, 0xFF8C7458.toInt()),
            Sh.Box(50.0f, 40.0f, 6.0f, 9.0f, 3.0f, 0xFF8C7458.toInt()),
            Sh.Box(24.0f, 84.0f, 60.0f, 6.0f, 2.0f, 0xFFB8A07A.toInt())
        ),
        "tar" to listOf(
            Sh.Fill("M30 62 Q22 50 32 42 Q40 40 44 48 Q48 40 56 42 Q66 50 58 62 Q50 76 44 76 Q38 76 30 62 Z", 0xFFB0673A.toInt()),
            Sh.Oval(44.0f, 60.0f, 7.0f, 7.0f, 0xFFF4EDE2.toInt()),
            Sh.Box(42.0f, 10.0f, 5.0f, 40.0f, 2.0f, 0xFF7A4528.toInt()),
            Sh.Box(39.0f, 6.0f, 11.0f, 8.0f, 2.0f, 0xFF5E3420.toInt())
        ),
        "armudu" to listOf(
            Sh.Oval(50.0f, 84.0f, 24.0f, 5.0f, 0xFFD9D2C5.toInt()),
            Sh.Fill("M34 20 L66 20 Q60 38 56 48 Q64 62 60 80 L40 80 Q36 62 44 48 Q40 38 34 20 Z", 0xFFF4F1EC.toInt()),
            Sh.Fill("M37 30 L63 30 Q59 40 55 48 Q62 61 58.5 77 L41.5 77 Q38 61 45 48 Q41 40 37 30 Z", 0xFFB5432E.toInt()),
            Sh.Line("M34 20 L66 20", 0xFFE0A93B.toInt(), 3.0f)
        ),
        "azhali" to listOf(
            Sh.Box(16.0f, 16.0f, 68.0f, 68.0f, 4.0f, 0xFF8E2F3A.toInt()),
            Sh.Box(22.0f, 22.0f, 56.0f, 56.0f, 3.0f, 0xFFC9A04A.toInt()),
            Sh.Box(28.0f, 28.0f, 44.0f, 44.0f, 2.0f, 0xFF8E2F3A.toInt()),
            Sh.Fill("M50 32 L66 50 L50 68 L34 50 Z", 0xFF2F5F7A.toInt()),
            Sh.Fill("M50 40 L58 50 L50 60 L42 50 Z", 0xFFF4EDE2.toInt())
        ),
        "kiyizuy" to listOf(
            Sh.Fill("M14 84 L14 54 Q50 18 86 54 L86 84 Z", 0xFFEAD9BF.toInt()),
            Sh.Fill("M14 54 Q50 18 86 54 Q50 40 14 54 Z", 0xFFC8553D.toInt()),
            Sh.Box(42.0f, 60.0f, 16.0f, 24.0f, 2.0f, 0xFFC8553D.toInt()),
            Sh.Line("M20 66 L80 66", 0xFFE0A93B.toInt(), 2.5f),
            Sh.Box(8.0f, 84.0f, 84.0f, 5.0f, 2.0f, 0xFFA8D5A2.toInt())
        ),
        "dombra" to listOf(
            Sh.Fill("M36 60 Q24 72 34 84 Q44 90 54 84 Q64 72 52 60 Q50 56 44 56 Q40 56 36 60 Z", 0xFFB0673A.toInt()),
            Sh.Box(42.0f, 12.0f, 6.0f, 50.0f, 2.0f, 0xFF7A4528.toInt()),
            Sh.Oval(44.0f, 72.0f, 6.0f, 6.0f, 0xFF6B3A22.toInt()),
            Sh.Line("M44 16 L44 80 M46 16 L46 80", 0xFFF4EDE2.toInt(), 1.0f)
        ),
        "elma" to listOf(
            Sh.Fill("M50 34 Q66 22 78 38 Q86 56 72 76 Q62 88 50 82 Q38 88 28 76 Q14 56 22 38 Q34 22 50 34 Z", 0xFFE05A5A.toInt()),
            Sh.Line("M50 34 Q50 24 54 16", 0xFFB07A55.toInt(), 3.0f),
            Sh.Fill("M54 22 Q68 12 76 22 Q64 28 54 22 Z", 0xFF7FC29B.toInt()),
            Sh.Oval(36.0f, 48.0f, 4.0f, 8.0f, 0xFFF29C9C.toInt())
        ),
        "bayterek" to listOf(
            Sh.Box(46.0f, 52.0f, 8.0f, 32.0f, 2.0f, 0xFFC9C2B5.toInt()),
            Sh.Line("M50 52 L36 34", 0xFFC9C2B5.toInt(), 3.0f),
            Sh.Line("M50 52 L44 34", 0xFFC9C2B5.toInt(), 3.0f),
            Sh.Line("M50 52 L56 34", 0xFFC9C2B5.toInt(), 3.0f),
            Sh.Line("M50 52 L64 34", 0xFFC9C2B5.toInt(), 3.0f),
            Sh.Circle(50.0f, 30.0f, 13.0f, 0xFFE0A93B.toInt()),
            Sh.Circle(46.0f, 26.0f, 4.0f, 0xFFF6D27C.toInt()),
            Sh.Box(32.0f, 82.0f, 36.0f, 6.0f, 2.0f, 0xFFA9A296.toInt())
        ),
        "kubbe" to listOf(
            Sh.Box(24.0f, 50.0f, 52.0f, 36.0f, 2.0f, 0xFFE8DCCB.toInt()),
            Sh.Fill("M26 50 Q26 18 50 14 Q74 18 74 50 Z", 0xFF2FA3B5.toInt()),
            Sh.Line("M30 40 Q50 30 70 40", 0xFF7FD0DA.toInt(), 2.5f),
            Sh.Box(48.0f, 6.0f, 4.0f, 10.0f, 1.0f, 0xFFE0A93B.toInt()),
            Sh.Box(42.0f, 62.0f, 16.0f, 24.0f, 8.0f, 0xFF2F6DB5.toInt()),
            Sh.Box(24.0f, 50.0f, 52.0f, 5.0f, 1.0f, 0xFF2F6DB5.toInt())
        ),
        "pilav" to listOf(
            Sh.Fill("M14 46 L86 46 Q84 76 50 80 Q16 76 14 46 Z", 0xFF4E4A57.toInt()),
            Sh.Oval(50.0f, 46.0f, 36.0f, 9.0f, 0xFFF3E6C8.toInt()),
            Sh.Box(30.0f, 42.0f, 6.0f, 3.0f, 1.5f, 0xFFF4A261.toInt()),
            Sh.Box(46.0f, 40.0f, 6.0f, 3.0f, 1.5f, 0xFFF4A261.toInt()),
            Sh.Box(60.0f, 44.0f, 6.0f, 3.0f, 1.5f, 0xFFF4A261.toInt()),
            Sh.Box(38.0f, 48.0f, 6.0f, 3.0f, 1.5f, 0xFFF4A261.toInt()),
            Sh.Box(54.0f, 46.0f, 6.0f, 3.0f, 1.5f, 0xFFF4A261.toInt()),
            Sh.Oval(14.0f, 44.0f, 5.0f, 3.0f, 0xFF4E4A57.toInt()),
            Sh.Oval(86.0f, 44.0f, 5.0f, 3.0f, 0xFF4E4A57.toInt())
        ),
        "ikat" to listOf(
            Sh.Box(16.0f, 16.0f, 68.0f, 68.0f, 6.0f, 0xFFF3E9F7.toInt()),
            Sh.Fill("M26 20 Q36 35 26 50 Q16 65 26 80 Q32 65 38 50 Q32 35 26 20 Z", 0xFFC0459A.toInt()),
            Sh.Fill("M46 20 Q56 35 46 50 Q36 65 46 80 Q52 65 58 50 Q52 35 46 20 Z", 0xFFF2C14E.toInt()),
            Sh.Fill("M66 20 Q76 35 66 50 Q56 65 66 80 Q72 65 78 50 Q72 35 66 20 Z", 0xFF2F6DB5.toInt())
        ),
        "kavun" to listOf(
            Sh.Oval(50.0f, 54.0f, 34.0f, 26.0f, 0xFFE9C46A.toInt()),
            Sh.Line("M20 50 Q50 40 80 50 M18 60 Q50 52 82 60 M24 68 Q50 62 76 68", 0xFFC9A24A.toInt(), 2.0f),
            Sh.Line("M50 28 Q52 18 58 14", 0xFFB07A55.toInt(), 3.0f)
        ),
        "tabak" to listOf(
            Sh.Circle(50.0f, 50.0f, 36.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(50.0f, 50.0f, 30.0f, 0xFFFFFFFF.toInt()),
            Sh.Circle(50.0f, 50.0f, 22.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(50.0f, 50.0f, 16.0f, 0xFFFFFFFF.toInt()),
            Sh.Circle(76.0f, 50.0f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(68.39209499834719f, 68.37745470873952f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(50.02070449447906f, 75.9999917562277f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(31.637197234679864f, 68.40672362485924f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(24.000032975083972f, 50.04140897582866f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(31.578659421000907f, 31.651860822619604f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(49.93788656908068f, 24.000074193919332f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(68.33346395421898f, 31.564054148502365f, 3.0f, 0xFF2F6DB5.toInt()),
            Sh.Circle(50.0f, 50.0f, 6.0f, 0xFF2FA3B5.toInt())
        ),
        "kalpak" to listOf(
            Sh.Fill("M24 80 Q24 40 50 16 Q76 40 76 80 Z", 0xFFE9E1D3.toInt()),
            Sh.Line("M24 80 Q24 40 50 16 Q76 40 76 80", 0xFF8E8A99.toInt(), 2.0f),
            Sh.Fill("M20 78 L80 78 L84 86 L16 86 Z", 0xFF4E4A57.toInt()),
            Sh.Line("M50 20 L50 76", 0xFF4E4A57.toInt(), 2.0f),
            Sh.Line("M36 34 Q40 56 32 78 M64 34 Q60 56 68 78", 0xFF4E4A57.toInt(), 1.6f),
            Sh.Box(48.0f, 10.0f, 4.0f, 8.0f, 2.0f, 0xFF4E4A57.toInt())
        ),
        "komuz" to listOf(
            Sh.Fill("M50 88 Q30 84 30 64 Q30 48 44 42 L44 14 L56 14 L56 42 Q70 48 70 64 Q70 84 50 88 Z", 0xFFA0623A.toInt()),
            Sh.Box(44.0f, 10.0f, 12.0f, 8.0f, 2.0f, 0xFF7A4528.toInt()),
            Sh.Line("M48 16 L48 84 M50 16 L50 84 M52 16 L52 84", 0xFFF4EDE2.toInt(), 1.0f)
        ),
        "tunduk" to listOf(
            Sh.Circle(50.0f, 50.0f, 34.0f, 0xFFC8553D.toInt()),
            Sh.Circle(50.0f, 50.0f, 28.0f, 0xFFF3E6C8.toInt()),
            Sh.Line("M26 40 L74 40 M26 50 L74 50 M26 60 L74 60 M40 24 L40 76 M50 22 L50 78 M60 24 L60 76", 0xFFC8553D.toInt(), 3.5f)
        ),
        "issikgol" to listOf(
            Sh.Fill("M6 60 L28 26 L42 44 L56 20 L80 50 L94 60 Z", 0xFF8EA6C8.toInt()),
            Sh.Fill("M22 36 L28 26 L34 34 Z", 0xFFFFFFFF.toInt()),
            Sh.Fill("M50 30 L56 20 L62 30 Z", 0xFFFFFFFF.toInt()),
            Sh.Oval(50.0f, 72.0f, 42.0f, 14.0f, 0xFF4FA3D1.toInt()),
            Sh.Oval(40.0f, 70.0f, 10.0f, 2.0f, 0xFFBFDDF2.toInt())
        ),
        "shyrdak" to listOf(
            Sh.Box(16.0f, 16.0f, 68.0f, 68.0f, 6.0f, 0xFF2F6DB5.toInt()),
            Sh.Fill("M50 24 Q60 36 50 44 Q40 36 50 24 Z M50 76 Q60 64 50 56 Q40 64 50 76 Z M24 50 Q36 40 44 50 Q36 60 24 50 Z M76 50 Q64 40 56 50 Q64 60 76 50 Z", 0xFFE05A5A.toInt()),
            Sh.Circle(50.0f, 50.0f, 5.0f, 0xFFF2C14E.toInt())
        ),
        "ahalteke" to listOf(
            Sh.Fill("M30 86 L34 56 Q30 40 40 26 L36 14 L46 22 Q60 18 70 34 L80 50 Q82 58 74 58 L62 52 Q58 66 66 86 Z", 0xFFE2B35A.toInt()),
            Sh.Fill("M40 26 Q30 34 30 50 L26 70 Q34 50 42 40 Z", 0xFFC08A2E.toInt()),
            Sh.Circle(58.0f, 34.0f, 2.6f, 0xFF4E4A57.toInt()),
            Sh.Oval(76.0f, 54.0f, 2.0f, 1.5f, 0xFF4E4A57.toInt()),
            Sh.Line("M44 30 Q48 26 52 28", 0xFFFFFFFF.toInt(), 2.0f)
        ),
        "halgol" to listOf(
            Sh.Box(14.0f, 24.0f, 72.0f, 52.0f, 4.0f, 0xFF9C2A2A.toInt()),
            Sh.Fill("M50 30 L78 50 L50 70 L22 50 Z", 0xFFE8D3A8.toInt()),
            Sh.Fill("M50 38 L66 50 L50 62 L34 50 Z", 0xFF9C2A2A.toInt()),
            Sh.Box(46.0f, 46.0f, 8.0f, 8.0f, 1.0f, 0xFF4E4A57.toInt()),
            Sh.Line("M18 28 L18 72 M82 28 L82 72", 0xFFF4EDE2.toInt(), 2.0f)
        ),
        "deve" to listOf(
            Sh.Fill("M18 86 L22 58 Q18 44 30 40 Q34 26 44 38 Q50 24 60 38 Q66 44 66 54 L76 34 Q78 26 86 28 L88 32 L82 36 L72 64 L72 86 L64 86 L62 66 L32 66 L30 86 Z", 0xFFE2B98A.toInt()),
            Sh.Circle(84.0f, 30.0f, 1.4f, 0xFF4E4A57.toInt())
        ),
        "karakum" to listOf(
            Sh.Circle(70.0f, 30.0f, 10.0f, 0xFFF2C14E.toInt()),
            Sh.Fill("M4 70 Q30 46 56 66 Q72 52 96 62 L96 90 L4 90 Z", 0xFFE2B98A.toInt()),
            Sh.Fill("M4 82 Q28 66 50 80 Q70 70 96 78 L96 90 L4 90 Z", 0xFFD4A06A.toInt())
        ),
        "telpek" to listOf(
            Sh.Fill("M24 70 Q20 30 50 20 Q80 30 76 70 Z", 0xFFF4EDE2.toInt()),
            Sh.Circle(34.0f, 36.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(50.0f, 30.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(66.0f, 36.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(30.0f, 52.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(46.0f, 46.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(62.0f, 48.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(72.0f, 56.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(38.0f, 62.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Circle(56.0f, 62.0f, 6.0f, 0xFFE6DCCB.toInt()),
            Sh.Box(22.0f, 68.0f, 56.0f, 12.0f, 4.0f, 0xFFC8553D.toInt())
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
