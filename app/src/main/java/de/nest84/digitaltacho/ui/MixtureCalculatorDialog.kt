package de.nest84.digitaltacho.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import de.nest84.digitaltacho.mixture.calculateOilMilliliters
import de.nest84.digitaltacho.theme.TachoGold
import de.nest84.digitaltacho.theme.TachoGraphite
import java.util.Locale

@Composable
fun MixtureCalculatorDialog(
    visible: Boolean,
    initialFuelLiters: Float,
    initialSelectedRatio: Int,
    initialCustomRatio: Int,
    orbitron: FontFamily,
    onSave: (Float, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val focusManager = LocalFocusManager.current
    var fuelText by rememberSaveable {
        mutableStateOf(formatInputNumber(initialFuelLiters.toDouble()))
    }
    var selectedRatio by rememberSaveable {
        mutableIntStateOf(
            if (initialSelectedRatio in listOf(25, 33, 50)) {
                initialSelectedRatio
            } else {
                0
            }
        )
    }
    var customRatioText by rememberSaveable {
        mutableStateOf(initialCustomRatio.coerceAtLeast(1).toString())
    }

    val fuelLiters = fuelText.replace(',', '.').toDoubleOrNull()
    val customRatio = customRatioText.toIntOrNull()
    val effectiveRatio = if (selectedRatio == 0) customRatio else selectedRatio
    val oilMilliliters = if (fuelLiters != null && effectiveRatio != null) {
        calculateOilMilliliters(fuelLiters, effectiveRatio)
    } else {
        null
    }

    val inputTextStyle = TextStyle(
        color = Color.White,
        fontFamily = orbitron,
        fontSize = 25.sp,
        fontWeight = FontWeight.ExtraBold
    )
    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        cursorColor = TachoGold,
        focusedBorderColor = TachoGold,
        unfocusedBorderColor = Color(0xFF8A6B10),
        focusedLabelColor = Color(0xFFFFD75A),
        unfocusedLabelColor = Color(0xFFE8D9A0),
        focusedSupportingTextColor = Color(0xFFE8D9A0),
        unfocusedSupportingTextColor = Color(0xFFB8A875),
        focusedSuffixColor = Color.White,
        unfocusedSuffixColor = Color(0xFFB5C0CC),
        focusedPrefixColor = Color.White,
        unfocusedPrefixColor = Color(0xFFB5C0CC),
        focusedContainerColor = Color(0xFF050608),
        unfocusedContainerColor = Color(0xFF050608)
    )
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = Color(0xFF141416),
        labelColor = Color.White,
        selectedContainerColor = TachoGold,
        selectedLabelColor = Color(0xFF121212)
    )

    fun saveAndClose() {
        focusManager.clearFocus()
        if (fuelLiters != null && effectiveRatio != null && oilMilliliters != null) {
            onSave(
                fuelLiters.toFloat(),
                selectedRatio,
                (customRatio ?: initialCustomRatio).coerceAtLeast(1)
            )
        }
        onDismiss()
    }

    AlertDialog(
        containerColor = TachoGraphite,
        onDismissRequest = ::saveAndClose,
        modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Text(
                text = "GEMISCHRECHNER",
                color = TachoGold,
                fontFamily = orbitron,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = fuelText,
                    onValueChange = { value ->
                        fuelText = value.filter {
                            it.isDigit() || it == ',' || it == '.'
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Benzinmenge in Litern") },
                    suffix = { Text("L", fontFamily = orbitron, fontWeight = FontWeight.Bold) },
                    supportingText = { Text("Zum Beispiel 5 oder 5,5 Liter.") },
                    textStyle = inputTextStyle,
                    colors = inputColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Mischungsverhältnis",
                    color = Color.White,
                    fontFamily = orbitron,
                    fontSize = 12.sp
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(50, 33, 25).forEach { ratio ->
                        FilterChip(
                            selected = selectedRatio == ratio,
                            onClick = { selectedRatio = ratio },
                            colors = chipColors,
                            label = { Text("1:$ratio", fontWeight = FontWeight.Bold) }
                        )
                    }
                    FilterChip(
                        selected = selectedRatio == 0,
                        onClick = { selectedRatio = 0 },
                        colors = chipColors,
                        label = { Text("1:X", fontWeight = FontWeight.Bold) }
                    )
                }
                if (selectedRatio == 0) {
                    OutlinedTextField(
                        value = customRatioText,
                        onValueChange = { value ->
                            customRatioText = value.filter(Char::isDigit)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Individuelles Verhältnis 1:X") },
                        prefix = { Text("1:", fontFamily = orbitron, fontWeight = FontWeight.Bold) },
                        textStyle = inputTextStyle,
                        colors = inputColors,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (oilMilliliters != null) {
                    Text(
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        text = String.format(
                            Locale.GERMANY,
                            "Du brauchst %.1f ml\nZweitaktöl.",
                            oilMilliliters
                        ),
                        color = TachoGold,
                        fontFamily = orbitron,
                        fontSize = 20.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Bitte gültige Werte größer als 0 eingeben.",
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = ::saveAndClose,
                enabled = oilMilliliters != null
            ) {
                Text(text = "FERTIG", fontFamily = orbitron)
            }
        }
    )
}

private fun formatInputNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}
