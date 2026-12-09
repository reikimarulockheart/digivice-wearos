package com.digivice.watch.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.digivice.watch.data.DigimonForm
import com.digivice.watch.data.PlayerState

@Composable
fun DigiviceScreen(
    form: DigimonForm,
    state: PlayerState,
    canEvolve: Boolean,
    onEvolveClick: () -> Unit,
    onBattleClick: () -> Unit,
    onBossClick: () -> Unit
) {
    Scaffold(timeText = { TimeText() }) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${form.name} [${form.attribute.name}]",
                style = MaterialTheme.typography.caption1,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Text(
                text = "Steps ${state.steps} | VP ${state.vitalPoints}\nW:${state.wins} L:${state.losses}",
                style = MaterialTheme.typography.caption2,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactChip(
                    onClick = onBattleClick,
                    label = { Text("Hunt") }
                )
                CompactChip(
                    onClick = onBossClick,
                    label = { Text("Boss") }
                )
            }

            if (canEvolve) {
                CompactChip(
                    onClick = onEvolveClick,
                    label = { Text("EVOLVE!") }
                )
            }
        }
    }
}
