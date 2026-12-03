package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.remember
import kotlin.math.roundToInt

/**
 * App-wide settings. Compose state, so any screen that reads a value
 * recomposes when it changes.
 */
object AppSettings {
    var useSystemTheme by mutableStateOf(true)
    var darkMode by mutableStateOf(false)
    var dynamicColor by mutableStateOf(false)
    var textScale by mutableStateOf(1f)
    var notifications by mutableStateOf(true)
}

@Composable
fun isAppDark(): Boolean =
    if (AppSettings.useSystemTheme) isSystemInDarkTheme() else AppSettings.darkMode
/**
 * The Settings page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Page5(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text("Appearance", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        SettingSwitchRow(
            label = "Use device theme",
            checked = AppSettings.useSystemTheme,
            onCheckedChange = { AppSettings.useSystemTheme = it }
        )

        SettingSwitchRow(
            label = "Dark mode",
            checked = isAppDark(),
            onCheckedChange = { AppSettings.darkMode = it },
            enabled = !AppSettings.useSystemTheme
        )

        SettingSwitchRow(
            label = "Use device colors",
            checked = AppSettings.dynamicColor,
            onCheckedChange = { AppSettings.dynamicColor = it }
        )

        Spacer(Modifier.height(5.dp))

        Text("Text size")
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("50%")
            Slider(
                value = AppSettings.textScale,
                onValueChange = { AppSettings.textScale = it },
                valueRange = 0.5f..1.5f,
                steps = 5,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                thumb = {
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        thumbTrackGapSize = 0.dp,

                        )
                }
            )
            Text("150%")
        }
        Spacer(Modifier.height(24.dp))

        Text("General", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        SettingSwitchRow(
            label = "Notifications",
            checked = AppSettings.notifications,
            onCheckedChange = { AppSettings.notifications = it }
        )
    }
}

/** One setting: a label that flexes, and a switch. Reports changes, owns no state. */
//@Composable
//private fun SettingSwitchRow(
//    label: String,
//    checked: Boolean,
//    onCheckedChange: (Boolean) -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Row(
//        modifier
//            .fillMaxWidth()
//            .clickable { onCheckedChange(!checked) }
//            .padding(vertical = 3.dp),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Text(label, Modifier.weight(1f))
//        Switch(checked = checked, onCheckedChange = onCheckedChange)
//    }
//}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun TextSizeChip(label: String, scale: Float) {
    FilterChip(
        selected = AppSettings.textScale == scale,
        onClick = { AppSettings.textScale = scale },
        label = { Text(label) }
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingScreenPreview() {
    MaterialTheme { Page5() }
}