package com.example.style.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.style.theme.AppTheme
import com.example.style.theme.outLineGrey

@Composable
fun DateCell(
    date: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    border: BorderStroke? = BorderStroke(1.dp, outLineGrey),
    containerColor: Color = Color.White,
    dateCellContent: @Composable () -> Unit = {}
){
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.Black,
        ),
        border = border,
        contentPadding = PaddingValues(0.dp),
        content = {
            Box(
                modifier = Modifier.background(Color.Transparent)
            ){
                Text(
                    text = "$date",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 1.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 10.dp,
                            end = 4.dp,
                            bottom = 4.dp
                        ),
                    contentAlignment = Alignment.BottomCenter
                ){
                    dateCellContent()
                }
            }
        }
    )
}





@Preview
@Composable
private fun DateCellPreview(){
    AppTheme {
        DateCell(
            date = 22,
            onClick = {},
        )
    }
}