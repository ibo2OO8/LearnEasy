package com.ibrohimapk3.learneasy.presentation.core.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Нижняя панель навигации лежит поверх экрана (чтобы за её скруглёнными углами
// был виден сам экран), поэтому прокручиваемый контент должен заканчиваться
// пустым местом высотой с панель (80dp) плюс запас под системную навигацию.
@Composable
fun BottomBarSpacer() {
    Spacer(Modifier.height(112.dp))
}
