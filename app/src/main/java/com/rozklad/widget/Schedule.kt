package com.rozklad.widget

object Schedule {
    data class Seg(val a: Int, val b: Int, val l: String)

    // minutes from midnight
    private val bells = listOf(
        480 to 520, 525 to 565, 570 to 610, 620 to 660,
        690 to 730, 735 to 775, 780 to 820, 850 to 890
    )

    // key: 1=Mon .. 5=Fri
    private val lessons: Map<Int, List<String?>> = mapOf(
        1 to listOf("Фізкультура", "Біологія", "Алгебра", "Фізика", "Англ.(гр1) / Інформ.(гр2)", "Інформ.(гр1) / Англ.(гр2)", "Українська література", null),
        2 to listOf("Технології", "Геометрія", "Алгебра", "Географія", "Укр.мова(гр1) / Англ.(гр2)", "Хімія", "Англ.(гр1) / Укр.мова(гр2)", null),
        3 to listOf("Фізкультура", "Алгебра", "Географія", "Фізика", "Всесвітня історія", "ПФГ", "Зарубіжна література", "ІК «Здоров’я, безпека та добробут»"),
        4 to listOf("Мистецтво", "Геометрія", "Алгебра", "Укр.мова(гр1) / Англ.(гр2)", "Англ.(гр1) / Укр.мова(гр2)", "Українська література", "Історія України", null),
        5 to listOf("Хімія", "Фізкультура", "Англ.(гр1) / Укр.мова(гр2)", "Укр.мова(гр1) / Англ.(гр2)", "Геометрія", "Біологія", "Зарубіжна література", null)
    )

    fun fmt(m: Int) = "%02d:%02d".format((m / 60) % 24, m % 60)

    /** dow: 0 = Sunday ... 6 = Saturday */
    fun build(dow: Int): List<Seg> {
        val s = mutableListOf<Seg>()
        val school = dow in 1..5
        s += Seg(0, 360, "Сон")
        s += Seg(360, 440, if (school) "Збори до школи" else "Ранок, вихідний")
        if (school) {
            s += Seg(440, 480, "Дорога до школи")
            var last = 480
            lessons[dow]!!.forEachIndexed { i, name ->
                if (name != null) {
                    val (a, b) = bells[i]
                    if (a > last) s += Seg(last, a, "Перерва")
                    s += Seg(a, b, "${i + 1} урок: $name")
                    last = b
                }
            }
            if (last < 900) s += Seg(last, 900, "Дорога / обід / вільно")
        } else {
            s += Seg(440, 900, "Вільний час")
        }
        s += Seg(900, 1080, "Програмування")
        if (dow == 2 || dow == 4) {
            s += Seg(1080, 1110, "Відпочинок")
            s += Seg(1110, 1200, "Курс англійської")
        } else {
            s += Seg(1080, 1200, "Вільний час")
        }
        s += Seg(1200, 1320, "Вечеря, д/з, відпочинок")
        s += Seg(1320, 1395, "У ліжку, TikTok")
        s += Seg(1395, 1440, "Сон")
        return s
    }
}
