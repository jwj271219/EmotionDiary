package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.style.theme.AppTheme
import com.example.style.theme.outLineGrey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border


@Composable
fun DiaryCardItem(
    emotionName: String,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    content: @Composable () -> Unit
){
    val cardCornerRadius = 8.dp
    val labelConerRadius = 4.dp
    val border = BorderStroke(1.dp, outLineGrey)

    Box(
        modifier = Modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
    ){
        //일기 내용 카드
        Card(
            shape = RoundedCornerShape(cardCornerRadius),
            colors = CardDefaults.cardColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            border = border,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ){
            Box(
                modifier = Modifier.padding(16.dp)
            ){
                content()
            }
        }

        //감정 이름 라벨
        Card(
            shape = RoundedCornerShape(labelConerRadius),
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            modifier = Modifier.padding(start = 16.dp)
        ){
            Text(
                text = emotionName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }
    }
}





@Composable
fun DiaryCardVariant(
    emotionName: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
){
    Box(
        modifier = Modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, outLineGrey, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ){
        Text(
            modifier = Modifier.padding(vertical = 8.dp),
            text = emotionName,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}



@Preview
@Composable
fun DiaryCardItemPreview() {
    AppTheme {
        DiaryCardItem(
            emotionName = "기쁨",
        ){
            Text(
                text = "동해물과 백두산이 마르고 닳도록\n" +
                    "하느님이 보우하사 우리나라만세\n" +
                    "\n" +
                    "남산위에 저 소나무 철갑을 두른듯\n" +
                    "바람서리 불변함은 우리기상 일세\n" +
                    "\n" +
                    "가을하늘 공활한데 높고 구름없이 \n" +
                    "밝은달은 우리가슴 일편단심일세\n" +
                    "\n" +
                    "이 기상과 이 맘으로 충성을 다하여\n" +
                    "괴로우나 즐거우나 나라사랑하세\n" +
                    "\n" +
                    "무궁화 삼천리 화려강산 대한사람 대한으로 길이보전하세",
                style = MaterialTheme.typography.bodySmall,

            )
        }
    }
}

@Preview
@Composable
fun DiaryCardVariantPreView(){
    AppTheme{
        DiaryCardVariant(
            emotionName = "기쁨",
            onClick = {}
        )
    }
}