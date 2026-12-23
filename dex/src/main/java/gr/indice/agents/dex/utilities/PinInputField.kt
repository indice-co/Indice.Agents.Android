package gr.indice.agents.dex.utilities

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults.Container
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

object PinInputField {

    @Composable
    fun View(
        modifier: Modifier = Modifier,
        titleText: @Composable (() -> Unit)? = null,
        helperText: @Composable (() -> Unit)? = null,
        keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        numberCount: Int = 6,
        disableBox: List<Int> = emptyList(),
        value: TextFieldValue,
        onValueChange: (TextFieldValue) -> Unit,
        isEnable: Boolean = true,
        isPin: Boolean = false,
        isError: Boolean = false,
        pinMaskChar: Char = '•',
        showCursor: Boolean = false
    ) {

        val colors = LocalColors.current
        var hasFocus by remember { mutableStateOf(false) }

        Column(modifier = modifier,
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Top)
        ) {
            if (titleText != null) {
                Column(modifier = Modifier
                    .padding(end = 2.dp, bottom = 1.dp)
                    .fillMaxWidth()
                ) {
                    titleText()
                }
            }

            val interactionSource = remember { MutableInteractionSource() }

            BasicTextField(
                modifier = Modifier
                    .onFocusChanged { focusState -> hasFocus = focusState.hasFocus }
                ,
                value = value,
                enabled = isEnable,
                keyboardOptions = keyboardOptions,
                interactionSource = interactionSource,
                onValueChange = {
                    if (it.text.length <= numberCount - disableBox.size) {
                        onValueChange(it)
                    }
                },
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        var charIndex = remember { 0 }
                        var bulletIndex = remember { 0 }
                        repeat(numberCount) { i ->
//                            if (i == numberCount / 2 && (numberCount % 2 == 0)) {
//                                Text(
//                                    text = "-",
//                                    modifier = Modifier
//                                        .align(Alignment.CenterVertically),
//                                    style = MaterialTheme.typography
//                                        .displayLarge
//                                        .copy(fontWeight = FontWeight.Normal)
//                                )
//                            }

                            Column(
                                modifier = Modifier
                                    .weight(1F)
                                    .height(72.dp)
                            ) {
                                val enabled = when (value.text.isEmpty()) {
                                    true -> i == bulletIndex && !disableBox.contains(i) && hasFocus
                                    false -> i <= value.text.length + bulletIndex && !disableBox.contains(i) && hasFocus
                                }
                                val enableCursor = when (value.text.isEmpty()) {
                                    true -> i == bulletIndex && !disableBox.contains(i) && hasFocus
                                    false -> i == value.text.length + bulletIndex && !disableBox.contains(i) && hasFocus
                                }

                                val textValue =
                                    when(disableBox.contains(i)) {
                                        true -> '•'.also { bulletIndex++ }
                                        else ->
                                            if(value.text.getOrNull(charIndex) != null && isPin) {
                                                pinMaskChar
                                            } else { value.text.getOrNull(charIndex) ?: ' ' }
                                    .apply { charIndex++ }
                                    }.toString()

                                OutlinedTextFieldDefaults.DecorationBox(
                                    value = textValue,
                                    innerTextField = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (showCursor && enableCursor) {
                                                val infiniteTransition = rememberInfiniteTransition(label = "blink")

                                                val heartbeatAnimation by infiniteTransition.animateFloat(
                                                    initialValue = 0f,
                                                    targetValue = 1f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(500, easing = FastOutLinearInEasing),
                                                        repeatMode = RepeatMode.Reverse
                                                    ), label = "blink"
                                                )
                                                Box(modifier = Modifier
                                                    .width(2.dp)
                                                    .padding(vertical = 10.dp)
                                                    .fillMaxHeight()
                                                    .background(colors.primary.copy(heartbeatAnimation))
                                                )
                                            }

                                            Text(
                                                modifier = Modifier.align(Alignment.Center),
                                                text = textValue,
                                                color = colors.primary,
                                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Normal),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    },
                                    enabled = enabled,
                                    singleLine = true,
                                    visualTransformation = VisualTransformation.None,
                                    interactionSource = interactionSource,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        focusedBorderColor = if (enabled) colors.primary else Color.Transparent,
                                        unfocusedBorderColor = if (enabled) colors.primary else Color.Transparent,
                                        cursorColor = Color.Red,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ),
                                    isError = isError,
                                    contentPadding = PaddingValues(
                                        vertical = 0.dp,
                                        horizontal = 0.dp
                                    ),
                                    container = {
                                        Container(
                                            enabled = enabled,
                                            isError = isError,
                                            interactionSource = interactionSource,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                focusedBorderColor = if (enabled) colors.primary else Color.Transparent,
                                                unfocusedBorderColor = if (enabled) colors.primary else Color.Transparent,
                                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                cursorColor = Color.Red
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                })
            helperText?.invoke()
        }

    }
}
