package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VibrantKeypadDeleteBg
import com.example.ui.theme.VibrantKeypadDeleteText
import com.example.ui.theme.VibrantKeypadDigitBg
import com.example.ui.theme.VibrantKeypadDigitText
import com.example.ui.theme.VibrantPrimary
import com.example.ui.theme.VibrantPrimaryDark

@Composable
fun KidKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onClearClick: () -> Unit,
    onValidateClick: () -> Unit,
    onHintClick: () -> Unit,
    isValidateEnabled: Boolean = true,
    isNextButton: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Rows 1-2-3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "1", onClick = { onDigitClick("1") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "2", onClick = { onDigitClick("2") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "3", onClick = { onDigitClick("3") }, modifier = Modifier.weight(1f))
            KeypadActionButton(
                icon = { Icon(Icons.Default.Lightbulb, contentDescription = "Indice", tint = MaterialTheme.colorScheme.onTertiaryContainer) },
                label = "Indice",
                onClick = onHintClick,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1.1f)
            )
        }

        // Rows 4-5-6
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "4", onClick = { onDigitClick("4") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "5", onClick = { onDigitClick("5") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "6", onClick = { onDigitClick("6") }, modifier = Modifier.weight(1f))
            KeypadActionButton(
                icon = { Icon(Icons.Default.Delete, contentDescription = "Effacer tout", tint = MaterialTheme.colorScheme.onErrorContainer) },
                label = "Effacer",
                onClick = onClearClick,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1.1f)
            )
        }

        // Rows 7-8-9
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(text = "7", onClick = { onDigitClick("7") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "8", onClick = { onDigitClick("8") }, modifier = Modifier.weight(1f))
            KeypadButton(text = "9", onClick = { onDigitClick("9") }, modifier = Modifier.weight(1f))
            KeypadActionButton(
                icon = { Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Corriger", tint = MaterialTheme.colorScheme.onSecondaryContainer) },
                label = "Retour",
                onClick = onDeleteClick,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1.1f)
            )
        }

        // Row 0 & Big Validate / Next button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeypadButton(
                text = "0",
                onClick = { onDigitClick("0") },
                modifier = Modifier.weight(1f)
            )

            // Validate or Next Question
            Button(
                onClick = onValidateClick,
                enabled = isValidateEnabled,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNextButton) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                    contentColor = if (isNextButton) Color.White else MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(3.2f)
                    .height(58.dp)
                    .testTag("keypad_action_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isNextButton) Icons.Default.Check else Icons.Default.CheckCircle,
                        contentDescription = if (isNextButton) "Suivant" else "Valider",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isNextButton) "Suivant ➔" else "VALIDER LE CALCUL",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 1.dp
        ),
        modifier = modifier
            .height(58.dp)
            .testTag("keypad_digit_$text")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KeypadActionButton(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
            .height(58.dp)
            .testTag("keypad_action_$label")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

