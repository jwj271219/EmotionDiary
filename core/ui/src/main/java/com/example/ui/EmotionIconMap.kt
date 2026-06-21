package com.example.ui

import com.example.style.icon.AppIcons

fun String?.toEmotionIcon(): Int {
    val key = this?.removePrefix("default:")

    return when (key) {
        "joy" -> AppIcons.joy
        "happiness" -> AppIcons.happiness
        "excitement" -> AppIcons.excitement
        "energized" -> AppIcons.energized
        "gratitude" -> AppIcons.gratitude
        "proud" -> AppIcons.proud
        "impressed" -> AppIcons.impressed

        "calm" -> AppIcons.calm
        "complicated" -> AppIcons.complicated
        "so_so" -> AppIcons.soSo

        "sadness" -> AppIcons.sadness
        "anger" -> AppIcons.anger
        "anxiety" -> AppIcons.anxiety
        "depressed" -> AppIcons.depressed
        "annoyed" -> AppIcons.annoyed
        "fear" -> AppIcons.fear
        "discomfort" -> AppIcons.discomfort
        "embarrassed" -> AppIcons.embarrassed

        else -> AppIcons.selectEmotionImage
    }
}
