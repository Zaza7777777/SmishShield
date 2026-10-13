package com.example.replit_smish

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

fun applySystemBarPadding(view: View, top: Boolean = false, bottom: Boolean = false) {
    val basePaddingTop = view.paddingTop
    val basePaddingBottom = view.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.updatePadding(
            top = if (top) basePaddingTop + bars.top else basePaddingTop,
            bottom = if (bottom) basePaddingBottom + bars.bottom else basePaddingBottom
        )
        insets
    }
}
