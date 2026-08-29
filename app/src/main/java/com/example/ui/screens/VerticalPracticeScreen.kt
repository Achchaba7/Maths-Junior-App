package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AvatarItem
import com.example.ui.components.ConfettiEffect
import com.example.ui.components.KidKeypad
import com.example.ui.components.MascotSpeechCard
import com.example.ui.components.VerticalOperationCard
import com.example.viewmodel.PracticeSessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerticalPracticeScreen(
    state: PracticeSessionState,
    mascotAvatar: AvatarItem,
    mascotMessage: String,
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onClearClick: () -> Unit,
    onValidateClick: () -> Unit,
    onNextQuestion: () -> Unit,
    onToggleHint: () -> Unit,
    onSetCarry: (columnIndex: Int, value: String) -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var carryDialogColumn by remember { mutableStateOf<Int?>(null) }
    var showScratchpad by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${state.operationType.title} • ${state.difficultyLevel.gradeHint}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Question ${state.currentQuestionIndex + 1} / ${state.totalQuestions}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("practice_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                actions = {
                    // Scratchpad toggle
                    IconButton(
                        onClick = { showScratchpad = !showScratchpad },
                        modifier = Modifier.testTag("practice_scratchpad_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Draw,
                            contentDescription = "Brouillon",
                            tint = if (showScratchpad) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Score indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFD1FAE5),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = "${state.correctCount} / ${state.totalQuestions} ✓",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Progress Bar
                LinearProgressIndicator(
                    progress = { (state.currentQuestionIndex + 1).toFloat() / state.totalQuestions },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color(state.operationType.colorHex),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                // Optional Scratchpad note area
                if (showScratchpad) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF9C3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("scratchpad_area")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "📝 Zone de Brouillon / Notes :",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF854D0E)
                            )
                            Text(
                                text = "Unités: ${(state.currentProblem?.topNumber ?: 0) % 10} ${state.operationType.symbol} ${(state.currentProblem?.bottomNumber ?: 0) % 10} = ?",
                                fontSize = 14.sp,
                                color = Color(0xFF713F12)
                            )
                        }
                    }
                }

                // Main Vertical Operation Card
                state.currentProblem?.let { problem ->
                    VerticalOperationCard(
                        problem = problem,
                        userAnswer = state.currentAnswerInput,
                        carries = state.carryInputs,
                        onCarryClick = { col ->
                            carryDialogColumn = col
                        },
                        isAnswerChecked = state.isAnswerChecked,
                        isCorrect = state.isLastAnswerCorrect,
                        showHint = state.showHint
                    )
                }

                // Kid Keypad
                KidKeypad(
                    onDigitClick = onDigitClick,
                    onDeleteClick = onDeleteClick,
                    onClearClick = onClearClick,
                    onValidateClick = {
                        if (state.isAnswerChecked) {
                            onNextQuestion()
                        } else {
                            onValidateClick()
                        }
                    },
                    onHintClick = onToggleHint,
                    isValidateEnabled = state.currentAnswerInput.isNotEmpty() || state.isAnswerChecked,
                    isNextButton = state.isAnswerChecked
                )

                // Mascot Feedback Message (déplacé en bas sous le clavier)
                MascotSpeechCard(
                    message = mascotMessage,
                    avatar = mascotAvatar
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Confetti animation on correct answers or completion
            if (state.showConfetti) {
                ConfettiEffect(modifier = Modifier.fillMaxSize())
            }

            // Dialog for setting Carry digit (Retenue)
            carryDialogColumn?.let { col ->
                AlertDialog(
                    onDismissRequest = { carryDialogColumn = null },
                    title = {
                        Text(
                            text = "Ajouter une Retenue",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Choisis le chiffre de retenue pour cette colonne :",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf("1", "2", "3", "4", "Effacer").forEach { option ->
                                    Button(
                                        onClick = {
                                            if (option == "Effacer") {
                                                onSetCarry(col, "")
                                            } else {
                                                onSetCarry(col, option)
                                            }
                                            carryDialogColumn = null
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (option == "Effacer") Color(0xFFEF4444) else Color(0xFFF59E0B)
                                        ),
                                        modifier = Modifier.testTag("btn_carry_$option")
                                    ) {
                                        Text(
                                            text = option,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (option == "Effacer") 12.sp else 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        OutlinedButton(onClick = { carryDialogColumn = null }) {
                            Text("Fermer")
                        }
                    }
                )
            }

            // Session Complete Modal
            if (state.isSessionComplete) {
                AlertDialog(
                    onDismissRequest = { },
                    title = {
                        Text(
                            text = if (state.correctCount >= 4) "🎉 Félicitations !" else "👏 Bon travail !",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_trophy_rewards),
                                contentDescription = "Trophée",
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Stars earned
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                repeat(3) { starIndex ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Étoile",
                                        tint = if (starIndex < state.starsEarnedThisSession) Color(0xFFEAB308) else Color(0xFFCBD5E1),
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "+${state.starsEarnedThisSession} Étoiles gagnées !",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Score : ${state.correctCount} / ${state.totalQuestions} calculs posés réussis !",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )

                            if (state.correctCount >= 4) {
                                Text(
                                    text = "🌟 Niveau suivant débloqué !",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = onRestart,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("btn_session_replay")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Rejouer", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rejouer")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("btn_session_home")
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "Menu", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Menu")
                        }
                    }
                )
            }
        }
    }
}
