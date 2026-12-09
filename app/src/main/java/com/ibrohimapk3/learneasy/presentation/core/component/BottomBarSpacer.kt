package com.ibrohimapk3.learneasy.presentation.core.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Высота плавающей панели навигации (AppNavGraph) и её отступ от нижнего края
val BottomBarHeight = 60.dp
val BottomBarMargin = 12.dp

// Панель лежит поверх экрана, поэтому прокручиваемый контент должен заканчиваться
// пустым местом высотой с панель, её отступ и небольшой запас.
@Composable
fun BottomBarSpacer() {
    Spacer(Modifier.height(BottomBarHeight + BottomBarMargin * 2 + 8.dp))
}
