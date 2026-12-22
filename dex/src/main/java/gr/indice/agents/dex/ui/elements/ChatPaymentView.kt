package gr.indice.agents.dex.ui.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import gr.indice.agents.dex.R
import gr.indice.agents.dex.ui.theme.default
import gr.indice.agents.dex.ui.theme.small
import gr.indice.agents.dex.utilities.LocalColors

object ChatPaymentView {

    @Composable
    fun View(
        modifier: Modifier = Modifier,
        methods: List<String>,
        enable: Boolean,
        onPick: (String) -> Unit
    ) {
        var selected by rememberSaveable { mutableStateOf<String?>(null) }

        Column(
            modifier,
            verticalArrangement = Arrangement.spacedBy(default)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .alpha(if (!enable) 0.6f else 1f)
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.paymethod_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
                methods.forEach { method ->
                    PaymentMethodRow(
                        method = method,
                        selected = selected == method,
                        enabled = enable,
                        onClick = { selected = method },
                    )
                }
            }
            val colors = LocalColors.current
            Button(
                enabled = enable && selected != null,
                onClick = { onPick(selected!!) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.background,
                    disabledContainerColor = colors.primary.copy(alpha = 0.1f),
                    disabledContentColor = colors.contentColor.copy(alpha = 0.1f)
                )
            ) {
                Text(stringResource(R.string.pay_btn))
            }
        }
    }

    @Composable
    private fun PaymentMethodRow(
        method: String,
        selected: Boolean,
        enabled: Boolean,
        onClick: () -> Unit,
    ) {
        val colors = LocalColors.current
        Surface(
            shape = RoundedCornerShape(small),
            color = colors.background,
            border = BorderStroke(1.dp, if (selected) colors.primary else colors.secondary),
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
                    .padding(horizontal = default, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(default),
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = colors.primary
                    )
                )
                Text(method, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)

                val iconModifier = Modifier.height(28.dp)
                when {
                    method.contains("apple", ignoreCase = true) ->
                        Image(painterResource(R.drawable.apple_pay_mark), null, iconModifier)
                    method.contains("google", ignoreCase = true) ->
                        Image(painterResource(R.drawable.google_pay_mark), null, iconModifier)
                    else ->
                        Icon(
                           imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            modifier = iconModifier
                        )
                }
            }
        }
    }
}