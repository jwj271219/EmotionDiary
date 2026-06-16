package com.example.style.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.tooling.preview.Preview
import com.example.style.theme.AppTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import com.example.style.icon.AppIcons.arrowLeft
import androidx.compose.material3.Icon
import com.example.style.theme.imageGrey
import com.example.style.theme.backgroundBlue
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.WindowInsets


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    isBackButton: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = backgroundBlue,
    onClick: () -> Unit = {}
){
    CenterAlignedTopAppBar(
        title = title,
        modifier = modifier.fillMaxWidth(),
        navigationIcon = {
            if(isBackButton){
                    IconButton(onClick = onClick) {
                        Icon(
                            painter = painterResource(id = arrowLeft),
                            contentDescription = null,
                            tint = imageGrey,
                            modifier = Modifier.size(24.dp)
                        )
                    }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = Color.Black,
        ),
        windowInsets = WindowInsets(0)
    )
}




@Preview
@Composable
private fun TopAppBarPreview() {
    AppTheme{
        AppTopAppBar(
            title = {
                Text(text = "TopAppBar")
            }
        )
    }
}