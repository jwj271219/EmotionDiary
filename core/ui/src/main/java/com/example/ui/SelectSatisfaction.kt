package com.example.ui

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.res.painterResource
import com.example.model.Satisfaction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button

@Composable
fun SelectSatisfaction(
    onSelect: (Satisfaction) -> Unit
) {
    val buttonSize = 48.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Satisfaction.entries.forEach { satisfaction ->
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                onClick = { onSelect(satisfaction) },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(0.dp)

            ) {
                Icon(
                    modifier = Modifier.size(buttonSize),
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