package com.example.style.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.style.theme.bottomBarBlue
import com.example.style.theme.bottomBarImageGrey
import com.example.style.theme.AppTheme
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.example.style.icon.AppIcons
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.layout.WindowInsets

@Composable
fun RowScope.AppNavigationBarItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    icon: @Composable () -> Unit,
){
    NavigationBarItem(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        selected = selected,
        icon = icon,
        enabled = enabled,
        colors =  NavigationBarItemDefaults.colors(
            selectedIconColor = Color.White,
            unselectedIconColor = bottomBarImageGrey,
            indicatorColor = Color.Transparent
        ),
    )
}

@Composable
fun AppNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
){
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        containerColor = bottomBarBlue,
        content = content,
        windowInsets = WindowInsets(0)
    )
}





@Preview
@Composable
private fun AppNavigationBarPreview() {
    val navigationIcon = listOf(
        AppIcons.navigationHome,
        AppIcons.navigationDiaryScroll,
        AppIcons.navigationSummary,
        AppIcons.navigationSetting
    )

    AppTheme {
        AppNavigationBar(
            content = {
                navigationIcon.forEachIndexed { index, icon ->
                    if(index == 2) Spacer(modifier = Modifier.weight(1f))
                    AppNavigationBarItem(
                        onClick = {},
                        icon = {
                            Icon(
                                modifier = Modifier.size(36.dp),
                                painter = painterResource(icon),
                                contentDescription = null,
                            )
                        }
                    )
                }
            }
        )
    }
}