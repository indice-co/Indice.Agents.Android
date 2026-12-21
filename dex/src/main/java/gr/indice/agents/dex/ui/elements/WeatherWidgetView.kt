package gr.indice.agents.dex.ui.elements

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dehaze
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gr.indice.agents.dex.R
import gr.indice.agents.dex.models.WeatherModel
import gr.indice.agents.dex.ui.theme.DexTheme
import gr.indice.agents.dex.ui.theme.default
import gr.indice.agents.dex.utilities.AgentUiDefault.defaultColors
import gr.indice.agents.dex.utilities.LocalColors
import kotlin.math.roundToInt

object WeatherWidgetView {

    @Composable
    fun View(
        modifier: Modifier = Modifier,
        weather: WeatherModel
    ) {
        val colors = LocalColors.current

        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(default),
            color = Color.Transparent,
            border = BorderStroke(1.dp, colors.contentColor),

        ) {
            Column(
                modifier = Modifier.padding(default),
                verticalArrangement = Arrangement.spacedBy(default)
            ) {
                Text(
                    text = listOfNotNull(weather.city, weather.country).joinToString(", "),
                    fontSize = 14.sp,
                    color = colors.contentColor.copy(alpha = 0.8f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(default)
                ) {
                    Icon(
                        imageVector = weatherIcon(weather.icon),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                    Column {
                        Text(
                            text = formatValue(R.string.weather_temperature_value, weather.temperature?.roundToInt()),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = weather.condition.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    }
                }

                HorizontalDivider()

                Row {
                    WeatherDetail(
                        label = stringResource(R.string.weather_feels_like),
                        value = formatValue(R.string.weather_temperature_value, weather.feelsLike?.roundToInt()),
                        modifier = Modifier.weight(1f)
                    )
                    WeatherDetail(
                        label = stringResource(R.string.weather_humidity),
                        value = formatValue(R.string.weather_humidity_value, weather.humidity),
                        modifier = Modifier.weight(1f)
                    )
                    WeatherDetail(
                        label = stringResource(R.string.weather_wind),
                        value = formatValue(R.string.weather_wind_value, weather.windSpeed?.roundToInt()),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = AnnotatedString.fromHtml(
                        htmlString = stringResource(R.string.weather_attribution),
                        linkStyles = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.contentColor.copy(alpha = 0.7f)
                )

            }

        }


    }

    @Composable
    private fun WeatherDetail(label: String, value: String, modifier: Modifier = Modifier) {
        Column(modifier) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }

    @Composable
    private fun formatValue(@StringRes format: Int, value: Int?): String =
        if (value != null) stringResource(format, value) else "--"

    private fun weatherIcon(icon: String?): ImageVector = when (icon) {
        "sun" -> Icons.Outlined.WbSunny
        "moon" -> Icons.Outlined.DarkMode
        "fog" -> Icons.Outlined.Dehaze
        "storm" -> Icons.Outlined.Thunderstorm
        "snow" -> Icons.Outlined.AcUnit
        "rain" -> Icons.Outlined.WaterDrop
        else -> Icons.Outlined.Cloud
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherCardPreview() {
    DexTheme {
        CompositionLocalProvider(LocalColors provides defaultColors()) {
            WeatherWidgetView.View(
                weather = WeatherModel(
                    city = "Samos",
                    country = "Greece",
                    condition = "Patchy rain nearby",
                    icon = "rain",
                    temperature = 17.0,
                    feelsLike = 12.0,
                    humidity = 71,
                    windSpeed = 30.0,
                    observedAt = null
                ),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}