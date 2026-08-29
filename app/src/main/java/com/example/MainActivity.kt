package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ActiveScreen
import com.example.ui.screens.AdventureSelectScreen
import com.example.ui.screens.BalloonGameScreen
import com.example.ui.screens.CustomWorkshopScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RewardsTrophiesScreen
import com.example.ui.screens.SpeedChallengeScreen
import com.example.ui.screens.StatsProfileScreen
import com.example.ui.screens.VerticalPracticeScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MathViewModel
import androidx.compose.foundation.layout.height

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MathJuniorApp()
      }
    }
  }
}

@Composable
fun MathJuniorApp(
    viewModel: MathViewModel = viewModel()
) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val progress by viewModel.userProgress.collectAsStateWithLifecycle()
  val mascotMessage by viewModel.mascotMessage.collectAsStateWithLifecycle()
  val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
  val speedState by viewModel.speedState.collectAsStateWithLifecycle()
  val balloonState by viewModel.balloonState.collectAsStateWithLifecycle()
  val workshopState by viewModel.workshopState.collectAsStateWithLifecycle()
  val history by viewModel.historyRecords.collectAsStateWithLifecycle()

  val showCelebration by viewModel.showCelebrationDialog.collectAsStateWithLifecycle()
  val celebrationTitle by viewModel.celebrationTitle.collectAsStateWithLifecycle()
  val celebrationSubtitle by viewModel.celebrationSubtitle.collectAsStateWithLifecycle()

  val activeAvatar = viewModel.getSelectedAvatar()

  val isTopLevelScreen = currentScreen in listOf(
      ActiveScreen.HOME,
      ActiveScreen.CUSTOM_WORKSHOP,
      ActiveScreen.REWARDS_TROPHIES,
      ActiveScreen.STATS_PROFILE
  )

  Scaffold(
      modifier = Modifier.fillMaxSize(),
      bottomBar = {
        if (isTopLevelScreen) {
          NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              tonalElevation = 4.dp,
              modifier = Modifier
                  .height(64.dp)
                  .testTag("main_bottom_nav")
          ) {
            NavigationBarItem(
                selected = currentScreen == ActiveScreen.HOME,
                onClick = { viewModel.navigateTo(ActiveScreen.HOME) },
                icon = {
                  Icon(
                      if (currentScreen == ActiveScreen.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                      contentDescription = "Accueil",
                      modifier = Modifier.height(22.dp)
                  )
                },
                label = { Text("Jouer", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_home")
            )

            NavigationBarItem(
                selected = currentScreen == ActiveScreen.CUSTOM_WORKSHOP,
                onClick = { viewModel.navigateTo(ActiveScreen.CUSTOM_WORKSHOP) },
                icon = {
                  Icon(
                      if (currentScreen == ActiveScreen.CUSTOM_WORKSHOP) Icons.Filled.EditCalendar else Icons.Outlined.EditCalendar,
                      contentDescription = "Atelier",
                      modifier = Modifier.height(22.dp)
                  )
                },
                label = { Text("Atelier", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_workshop")
            )

            NavigationBarItem(
                selected = currentScreen == ActiveScreen.REWARDS_TROPHIES,
                onClick = { viewModel.navigateTo(ActiveScreen.REWARDS_TROPHIES) },
                icon = {
                  Icon(
                      if (currentScreen == ActiveScreen.REWARDS_TROPHIES) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents,
                      contentDescription = "Trophées",
                      modifier = Modifier.height(22.dp)
                  )
                },
                label = { Text("Trophées", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_rewards")
            )

            NavigationBarItem(
                selected = currentScreen == ActiveScreen.STATS_PROFILE,
                onClick = { viewModel.navigateTo(ActiveScreen.STATS_PROFILE) },
                icon = {
                  Icon(
                      if (currentScreen == ActiveScreen.STATS_PROFILE) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                      contentDescription = "Progrès",
                      modifier = Modifier.height(22.dp)
                  )
                },
                label = { Text("Progrès", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_stats")
            )
          }
        }
      }
  ) { innerPadding ->
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        color = MaterialTheme.colorScheme.background
    ) {
      AnimatedContent(
          targetState = currentScreen,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "screen_transition"
      ) { screen ->
        when (screen) {
          ActiveScreen.WELCOME -> {
            WelcomeScreen(
                progress = progress,
                mascotAvatar = activeAvatar,
                mascotMessage = mascotMessage,
                onStartClick = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.HOME -> {
            HomeScreen(
                progress = progress,
                mascotAvatar = activeAvatar,
                mascotMessage = mascotMessage,
                onNavigate = { viewModel.navigateTo(it) }
            )
          }
          ActiveScreen.ADVENTURE_SELECT -> {
            AdventureSelectScreen(
                progress = progress,
                onStartPractice = { op, level ->
                  viewModel.startPracticeSession(op, level)
                },
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.VERTICAL_PRACTICE -> {
            VerticalPracticeScreen(
                state = practiceState,
                mascotAvatar = activeAvatar,
                mascotMessage = mascotMessage,
                onDigitClick = { viewModel.appendAnswerDigit(it) },
                onDeleteClick = { viewModel.deleteAnswerDigit() },
                onClearClick = { viewModel.clearAnswer() },
                onValidateClick = { viewModel.checkAnswer() },
                onNextQuestion = { viewModel.nextQuestion() },
                onToggleHint = { viewModel.toggleHint() },
                onSetCarry = { col, value -> viewModel.setCarry(col, value) },
                onRestart = {
                  viewModel.startPracticeSession(practiceState.operationType, practiceState.difficultyLevel)
                },
                onBack = { viewModel.navigateTo(ActiveScreen.ADVENTURE_SELECT) }
            )
          }
          ActiveScreen.SPEED_CHALLENGE -> {
            SpeedChallengeScreen(
                state = speedState,
                onDigitClick = { viewModel.appendSpeedDigit(it) },
                onDeleteClick = { viewModel.deleteSpeedDigit() },
                onValidateClick = { viewModel.validateSpeedAnswer() },
                onRestart = { viewModel.startSpeedChallenge() },
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.BALLOON_GAME -> {
            BalloonGameScreen(
                state = balloonState,
                onPopBalloon = { viewModel.popBalloon(it) },
                onRestart = { viewModel.startBalloonGame() },
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.CUSTOM_WORKSHOP -> {
            CustomWorkshopScreen(
                state = workshopState,
                onTopChange = { viewModel.updateWorkshopTop(it) },
                onBottomChange = { viewModel.updateWorkshopBottom(it) },
                onOpChange = { viewModel.setWorkshopOperation(it) },
                onDigitClick = {
                  if (workshopState.userAnswer.length < 6) {
                    viewModel.updateWorkshopUserAnswer(workshopState.userAnswer + it)
                  }
                },
                onDeleteClick = {
                  if (workshopState.userAnswer.isNotEmpty()) {
                    viewModel.updateWorkshopUserAnswer(workshopState.userAnswer.dropLast(1))
                  }
                },
                onClearClick = { viewModel.updateWorkshopUserAnswer("") },
                onVerify = { viewModel.verifyWorkshop() },
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.REWARDS_TROPHIES -> {
            RewardsTrophiesScreen(
                progress = progress,
                avatars = viewModel.getAvatarsList(),
                badges = viewModel.getBadgesList(),
                onSelectAvatar = { viewModel.selectAvatar(it) },
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
          ActiveScreen.STATS_PROFILE -> {
            StatsProfileScreen(
                progress = progress,
                history = history,
                onBack = { viewModel.navigateTo(ActiveScreen.HOME) }
            )
          }
        }
      }
    }

    if (showCelebration) {
      AlertDialog(
          onDismissRequest = { viewModel.dismissCelebration() },
          title = {
            Text(
                text = celebrationTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
          },
          text = {
            Text(
                text = celebrationSubtitle,
                fontSize = 15.sp
            )
          },
          confirmButton = {
            Button(onClick = { viewModel.dismissCelebration() }) {
              Text("Génial !")
            }
          }
      )
    }
  }
}


