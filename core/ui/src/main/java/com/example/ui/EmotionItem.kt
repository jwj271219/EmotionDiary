package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.example.model.Emotion
import androidx.compose.ui.Modifier
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.model.EmotionCategory
import com.example.style.theme.AppTheme
import com.example.style.icon.AppIcons
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import com.example.style.theme.outLineGrey
import androidx.compose.ui.graphics.Color
import com.example.style.theme.backgroundBlue
import androidx.compose.foundation.layout.padding
import com.example.style.theme.buttonBlue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmotionItem(
    emotion: Emotion,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
){
    val buttonSize = 52.dp
    val cornerRadius = 8.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ){
        Box(
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .size(buttonSize)
                .clip(RoundedCornerShape(cornerRadius),)
                .border(
                    1.dp,
                    if (selected) buttonBlue else outLineGrey,
                    RoundedCornerShape(cornerRadius),
                )
                .background(if (selected) backgroundBlue else Color.White)
        ){
            if(emotion.image != null){
                Icon(
                    painter = painterResource(emotion.image!!),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
        }

        Text(
            text = emotion.emotionName,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Preview
@Composable
private fun EmotionItemPreview(){
    AppTheme {
        EmotionItem(
            emotion = Emotion(
                emotionId = 1,
                isActive = true,
                emotionName = "기쁨",
                image = null,
                category = EmotionCategory.Positive,
                createdTime = 0,
                updatedTime = 0
            ),
            onClick = {},
            selected = true,
        )
    }
}




