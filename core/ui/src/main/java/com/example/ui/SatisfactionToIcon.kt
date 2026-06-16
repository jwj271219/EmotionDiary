package com.example.ui

import com.example.style.icon.AppIcons
import com.example.model.Satisfaction

fun Satisfaction.toIcon(): Int {
    return when (this) {
        Satisfaction.VERY_BAD -> AppIcons.satisfaction1
        Satisfaction.BAD -> AppIcons.satisfaction2
        Satisfaction.NORMAL -> AppIcons.satisfaction3
        Satisfaction.GOOD -> AppIcons.satisfaction4
        Satisfaction.VERY_GOOD -> AppIcons.satisfaction5
    }
}