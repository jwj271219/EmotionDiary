package com.example.style.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.style.theme.AppTheme
import com.example.style.theme.buttonBlue

//하단 선택 버튼(파랑)
//기본 높이 44
//날짜 선택창 ,기간 선택창 36
@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
){
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp).fillMaxWidth(),
        enabled = enabled,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = buttonBlue, contentColor = Color.Black,),
        contentPadding = ButtonDefaults.ContentPadding,
        content = content,
    )
}





@Preview
@Composable
private fun AppButtonPreview(){
    AppTheme {
        AppButton(
            onClick = {},
            content = { Text(text = "버튼") }
        )
    }
}