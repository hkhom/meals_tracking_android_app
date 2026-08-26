package com.chasposty.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chasposty.app.R
import com.chasposty.app.data.MealRepository
import kotlinx.coroutines.launch

private data class SosTier(val labelRes: Int, val items: List<String>)

private val TIERS = listOf(
    SosTier(
        R.string.sos_tier_1,
        listOf("пластівці + молоко + банан", "йогурт + банан", "бутерброд із сиром", "хліб + сир + овочі")
    ),
    SosTier(
        R.string.sos_tier_2,
        listOf("яєчня", "омлет", "сосиски + хліб", "пельмені", "макарони + сир")
    ),
    SosTier(
        R.string.sos_tier_3,
        listOf("макарони з сосискою", "гречка + яйце", "рис + щось із морозилки")
    )
)

@Composable
fun SosScreen(repository: MealRepository, onDone: () -> Unit) {
    var showLogForm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showLogForm) {
        LogMealScreen(
            onSave = { source, description ->
                scope.launch {
                    repository.createSosLog(source, description, System.currentTimeMillis())
                    onDone()
                }
            },
            onCancel = { showLogForm = false }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.sos_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            TIERS.forEach { tier ->
                Text(stringResource(tier.labelRes), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                tier.items.forEach { item ->
                    Text("• $item", modifier = Modifier.padding(vertical = 4.dp))
                }
                Spacer(Modifier.height(20.dp))
            }
        }

        Button(
            onClick = { showLogForm = true },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(stringResource(R.string.sos_ate_something))
        }
    }
}
