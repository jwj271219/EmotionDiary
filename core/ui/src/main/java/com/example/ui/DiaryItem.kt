package com.example.ui

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.model.DiaryCard
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import com.example.model.Satisfaction
import androidx.compose.material3.Icon
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.style.theme.AppTheme
import java.nio.file.WatchEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.material3.HorizontalDivider
import com.example.style.theme.buttonBlue
import androidx.compose.foundation.layout.size
import com.example.style.theme.backgroundBlue
import com.example.style.theme.bottomBarBlue

@Composable
fun DiaryItem(
    date: String,
    satisfaction: Satisfaction,
    diaryCards: List<DiaryCard> = emptyList(),

){
    Column(
        modifier = Modifier.background(backgroundBlue)
    ){
        HorizontalDivider(thickness = 1.dp, color = bottomBarBlue)
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 8.dp,
                alignment = Alignment.CenterHorizontally
            ),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {
            //"yyyy년 MM월 dd일 (E)
            Text(text = date, style = MaterialTheme.typography.headlineMedium)
            Icon(
                modifier = Modifier.size(32.dp),
                painter = painterResource(satisfaction.toIcon()),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        HorizontalDivider(thickness = 1.dp, color = bottomBarBlue)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            diaryCards.forEach { diaryCard ->
                DiaryCardItem(
                    emotionName = diaryCard.emotionName
                ) {
                    Text(text = diaryCard.content.orEmpty())
                }
            }
        }
    }
}


@Preview
@Composable
private fun DiaryItemPreview() {
    AppTheme {
        DiaryItem(
            date ="",
            satisfaction = Satisfaction.VERY_BAD
        )
    }
}
