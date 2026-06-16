package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.style.theme.AppTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.Alignment
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.style.icon.AppIcons.search
import com.example.style.icon.AppIcons.arrowFold
import com.example.style.theme.imageGrey
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width

@Composable
fun CollapsibleBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFolded: Boolean,
    content: @Composable () -> Unit
){
    val buttonWidth = 52.dp
    val height = 44.dp
    val imageSize = 36.dp
    val cornerRadius = 8.dp
    val shadowElevation = 4.dp

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        shadowElevation = shadowElevation,
        modifier = modifier
            .height(height)
            .then(
                if (isFolded)
                    Modifier.width(buttonWidth)
                else
                    Modifier.fillMaxWidth()
            )
    ){
        Box{
            //펼친 막대
            if (!isFolded) {
                Box(
                    modifier = Modifier
                        .height(height)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 60.dp,
                                top = 4.dp,
                                end = 8.dp,
                                bottom = 4.dp
                            )
                    ){
                        content()
                    }
                }
            }

            //접고 펼치는 버튼
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(cornerRadius),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier.size(width = buttonWidth, height = height)
            ) {
                Row{
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(height)
                            .clip(
                                RoundedCornerShape(
                                    topStart = cornerRadius,
                                    bottomStart = cornerRadius
                                )
                            )
                    ){
                        Icon(
                            painter = painterResource(search),
                            contentDescription = null,
                            tint = imageGrey,
                            modifier = Modifier.size(imageSize)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(height)
                            .weight(1f)
                            .clip(
                                RoundedCornerShape(
                                    topEnd = cornerRadius,
                                    bottomEnd = cornerRadius
                                )
                            )
                            .background(imageGrey)
                    ) {
                        Icon(
                            painter = painterResource(arrowFold),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(12.dp)
                                .rotate(if (!isFolded) 180f else 0f)
                        )
                    }
                }
            }
        }
    }
}





@Preview
@Composable
private fun CollapsableBarPreview() {
    AppTheme {
        CollapsibleBar(
            isFolded = false,
            onClick = {},
        ) {
            Text("")
        }
    }
}