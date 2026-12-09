package com.ibrohimapk3.learneasy.presentation.core.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Высота нижней панели навигации (AppNavGraph)
val BottomBarHeight = 60.dp

// Нижняя панель лежит поверх экрана (чтобы за её скруглёнными углами был виден
// сам экран), поэтому прокручиваемый контент должен заканчиваться пустым местом
// высотой с панель плюс небольшой запас.
@Composable
fun BottomBarSpacer() {
    Spacer(Modifier.height(BottomBarHeight + 16.dp))
}
