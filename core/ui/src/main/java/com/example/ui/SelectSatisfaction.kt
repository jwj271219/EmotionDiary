package com.example.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.model.Satisfaction

@Composable
fun SelectSatisfaction(
    onSelect: (Satisfaction) -> Unit
) {
    val buttonSize = 48.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Satisfaction.entries.forEach { satisfaction ->
            Box(
                modifier = Modifier
                    .combinedClickable(
                        onClick = { onSelect(satisfaction) }
                    )
                    .width(buttonSize)
            ) {
                Icon(
                    modifier = Modifier.width(buttonSize),
                    painter = painterResource(satisfaction.toIcon()),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        }
    }
}





@Preview
@Composable
private fun SelectSatisfactionPreview() {
    SelectSatisfaction(
        onSelect = {}
    )
}