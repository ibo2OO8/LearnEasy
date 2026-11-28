package com.ibrohimapk3.learneasy.presentation.screen.home.view.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.StreakModel

/** Карточка серии: «🔥 3 дня подряд» и подсказка, что делать дальше. */
@Composable
fun StreakCard(
    streak: StreakModel,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current

    val title = if (streak.days > 0) {
        // plurals подбирает правильную форму: 1 день, 2 дня, 5 дней
        resources.getQuantityString(R.plurals.streak_days, streak.days, streak.days)
    } else {
        stringResource(R.string.streak_none)
    }

    val hint = when {
        streak.playedToday -> stringResource(R.string.streak_done_today)
        streak.days > 0 -> stringResource(R.string.streak_keep_going)
        else -> stringResource(R.string.streak_start)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFB8D9FF)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFFFF3D6), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "🔥", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hint,
                    fontSize = 13.sp,
                    color = Color(0xFF6B6B6B),
                )
            }
        }
    }
}
