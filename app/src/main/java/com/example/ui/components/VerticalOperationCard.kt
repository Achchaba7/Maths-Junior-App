package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OperationType
import com.example.model.VerticalProblem
import com.example.ui.theme.VibrantBackground
import com.example.ui.theme.VibrantOnBackground
import com.example.ui.theme.VibrantOnPrimaryContainer
import com.example.ui.theme.VibrantOnTertiaryContainer
import com.example.ui.theme.VibrantOutline
import com.example.ui.theme.VibrantPrimary
import com.example.ui.theme.VibrantPrimaryContainer
import com.example.ui.theme.VibrantTertiaryContainer

@Composable
fun VerticalOperationCard(
    problem: VerticalProblem,
    userAnswer: String,
    carries: Map<Int, String>,
    onCarryClick: (columnIndex: Int) -> Unit = {},
    isAnswerChecked: Boolean = false,
    isCorrect: Boolean = false,
    showHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val topStr = problem.topNumber.toString()
    val botStr = problem.bottomNumber.toString()
    val numColumns = maxOf(topStr.length, botStr.length, problem.columnDigits, userAnswer.length, problem.expectedResult.toString().length)

    val columnHeaders = listOf("U", "D", "C", "M", "DM").take(numColumns).reversed()
    val headerColors = listOf(
        Color(0xFF6750A4), // DM - Vibrant Violet
        Color(0xFF7D5260), // M - Rose
        Color(0xFF006874), // C - Teal
        Color(0xFF10B981), // D - Vert
        Color(0xFFF59E0B)  // U - Orange
    ).takeLast(numColumns)

    val scale by animateFloatAsState(
        targetValue = if (isAnswerChecked && isCorrect) 1.03f else 1f,
        animationSpec = spring(),
        label = "scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("vertical_operation_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Header Top Bar: Operation Badge Pill (e.g., ADDITION)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = problem.operation.title.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                // Column labels (M C D U)
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    columnHeaders.forEachIndexed { index, label ->
                        Box(
                            modifier = Modifier
                                .width(50.dp)
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = headerColors[index].copy(alpha = 0.2f),
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headerColors[index],
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Retenues (Carries) Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Retenues",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.padding(end = 8.dp)
                )

                for (col in (numColumns - 1) downTo 0) {
                    val carryText = carries[col] ?: ""
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (carryText.isNotEmpty()) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (carryText.isNotEmpty()) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { onCarryClick(col) }
                                .testTag("carry_box_$col"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (carryText.isNotEmpty()) carryText else "+",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (carryText.isNotEmpty()) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Top Operand Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(48.dp))

                val paddedTop = topStr.padStart(numColumns, ' ')
                paddedTop.forEach { char ->
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (char != ' ') char.toString() else "",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Operator and Bottom Operand Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Operator badge
                Text(
                    text = problem.operation.symbol,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp)
                )

                val paddedBot = botStr.padStart(numColumns, ' ')
                paddedBot.forEach { char ->
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (char != ' ') char.toString() else "",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Operation Bar (Thick bold line adaptively styled)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.onSurface)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Result Row (Interactive Dashed / Solid Boxes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val resultPadded = userAnswer.padStart(numColumns, ' ')

                resultPadded.forEachIndexed { index, char ->
                    val isCurrentFocused = index == (resultPadded.length - 1) && userAnswer.isEmpty()
                    val boxBorderColor = when {
                        isAnswerChecked && isCorrect -> Color(0xFF10B981)
                        isAnswerChecked && !isCorrect -> Color(0xFFEF4444)
                        char != ' ' -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    }

                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isAnswerChecked && isCorrect -> Color(0xFF10B981).copy(alpha = 0.25f)
                                isAnswerChecked && !isCorrect -> Color(0xFFEF4444).copy(alpha = 0.25f)
                                char != ' ' -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (char != ' ' || isAnswerChecked) 2.dp else 1.5.dp,
                                color = boxBorderColor
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("result_digit_box_$index")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (char != ' ') char.toString() else if (isCurrentFocused) "?" else "",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = when {
                                        isAnswerChecked && isCorrect -> Color(0xFF10B981)
                                        isAnswerChecked && !isCorrect -> Color(0xFFEF4444)
                                        char != ' ' -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Hint panel
            AnimatedVisibility(visible = showHint && problem.hint.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Astuce",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = problem.hint,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

