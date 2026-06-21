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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmotionIconItem(
    emotionName: String,
    image: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
) {
    val buttonSize = 52.dp
    val cornerRadius = 8.dp
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .size(buttonSize)
                .clip(RoundedCornerShape(cornerRadius))
                .border(
                    1.dp,
                    if (selected) buttonBlue else outLineGrey,
                    RoundedCornerShape(cornerRadius),
                )
                .background(if (selected) backgroundBlue else Color.White)
        ) {
            when {
                image == null -> {}

                image.startsWith("default:") -> {
                    Icon(
                        painter = painterResource(image.toEmotionIcon()),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }

                image.startsWith("file:") -> {
                    val path = image.removePrefix("file:")

                    AsyncImage(
                        model = File(context.filesDir, path),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
            }
        }

        Text(
            text = emotionName,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}