package gr.indice.agents.dex.ui.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import gr.indice.agents.dex.models.OperationType
import gr.indice.agents.dex.utilities.LocalColors

object ChatOperationView {

    @Composable
    fun View(
        modifier: Modifier = Modifier,
        text: String?,
        operations: List<OperationType.OperationInfo>,
        enabled: Boolean,
        onPick: (String) -> Unit,
    ) {
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        val locked = !enabled || selected != null
        val colors = LocalColors.current
        Column(
            modifier = modifier.alpha(if (locked) 0.6f else 1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!text.isNullOrBlank()) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                operations.forEach { item ->
                    val onClick = {
                        if (!locked) {
                            selected = item.operation
                            onPick(item.description)
                        }
                    }
                    if (selected == item.operation) {
                        Button(
                            onClick = onClick,
                            enabled = !locked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.background,
                                disabledContainerColor = colors.primary.copy(alpha = 0.1f),
                                disabledContentColor = colors.contentColor.copy(alpha = 0.1f)
                            )
                        ) {
                            Text(item.description)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onClick, enabled = !locked,
                            border = BorderStroke(1.dp, if (!locked) colors.primary else colors.primary.copy(0.1f)),
                            ) {
                            Text(item.description)
                        }
                    }
                }
            }

        }
    }
}