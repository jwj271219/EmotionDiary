package com.example.edit

import android.content.Context
import android.net.Uri
import java.io.File

fun copyEmotionImageToInternalStorage(
    context: Context,
    uri: Uri
): String {
    val directory = File(context.filesDir, "emotions")
    if (!directory.exists()) {
        directory.mkdirs()
    }

    val fileName = "emotion_${System.currentTimeMillis()}.jpg"
    val outputFile = File(directory, fileName)

    context.contentResolver.openInputStream(uri).use { input ->
        outputFile.outputStream().use { output ->
            input?.copyTo(output)
        }
    }

    return "emotions/$fileName"
}