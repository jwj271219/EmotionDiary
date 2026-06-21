package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.Emotion
import com.example.model.EmotionCategory
import com.example.style.theme.AppTheme
import com.example.style.theme.backgroundBlue
import com.example.style.theme.buttonBlue
import com.example.style.theme.outLineGrey
import java.io.File

@Composable
fun EmotionItem(
    emotion: Emotion,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
) {
    EmotionIconItem(
        emotionName = emotion.emotionName,
        image = emotion.image,
        onClick = onClick,
        onLongClick = onLongClick,
        selected = selected,
    )
}



