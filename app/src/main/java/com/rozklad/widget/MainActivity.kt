package com.rozklad.widget

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Розклад встановлено.\n\nЩоб додати віджет: затисни пусте місце на головному екрані → Віджети → Розклад."
            setTextColor(Color.parseColor("#E8ECF3"))
            setBackgroundColor(Color.parseColor("#0E1116"))
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        setContentView(tv)
        WidgetUpdater.update(this)
    }
}
