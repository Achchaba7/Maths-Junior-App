package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.MathDatabase
import com.example.data.entity.UserProgressEntity
import com.example.data.repository.MathRepository
import com.example.model.ActiveScreen
import com.example.model.AvatarItem
import com.example.model.BadgeItem
import com.example.model.DifficultyLevel
import com.example.model.OperationType
import com.example.model.VerticalProblem
import com.example.util.MathProblemGenerator
import com.example.util.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class BalloonItem(
    val id: Int,
    val value: Long,
    val isCorrect: Boolean,
    val colorHex: Long,
    val offsetXPercent: Float,
    val isPopped: Boolean = false
)

data class PracticeSessionState(
    val operationType: OperationType = OperationType.ADDITION,
    val difficultyLevel: DifficultyLevel = DifficultyLevel.LEVEL_1,
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 5,
    val correctCount: Int = 0,
    val currentProblem: VerticalProblem? = null,
    val currentAnswerInput: String = "",
    val carryInputs: Map<Int, String> = emptyMap(), // column index -> carry text
    val isAnswerChecked: Boolean = false,
    val isLastAnswerCorrect: Boolean = false,
    val showHint: Boolean = false,
    val isSessionComplete: Boolean = false,
    val starsEarnedThisSession: Int = 0,
    val showConfetti: Boolean = false
)

data class SpeedChallengeState(
    val timeLeftSeconds: Int = 60,
    val isRunning: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val currentProblem: VerticalProblem? = null,
    val currentAnswerInput: String = "",
    val isFinished: Boolean = false,
    val starsEarned: Int = 0,
    val totalAnswered: Int = 0
)

data class BalloonGameState(
    val currentProblem: VerticalProblem? = null,
    val balloons: List<BalloonItem> = emptyList(),
    val score: Int = 0,
    val combo: Int = 0,
    val lives: Int = 3,
    val isGameOver: Boolean = false,
    val starsEarned: Int = 0
)

data class CustomWorkshopState(
    val topInput: String = "48",
    val bottomInput: String = "27",
    val operationType: OperationType = OperationType.ADDITION,
    val problem: VerticalProblem? = null,
    val userAnswer: String = "",
    val carries: Map<Int, String> = emptyMap(),
    val isVerified: Boolean = false,
    val isCorrect: Boolean = false,
    val explanation: String = ""
)

class MathViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MathRepository
    val soundManager = SoundManager(application)

    val userProgress: StateFlow<UserProgressEntity>
    val historyRecords = MutableStateFlow<List<com.example.data.entity.HistoryRecordEntity>>(emptyList())

    private val _currentScreen = MutableStateFlow(ActiveScreen.WELCOME)
    val currentScreen: StateFlow<ActiveScreen> = _currentScreen.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeSessionState())
    val practiceState: StateFlow<PracticeSessionState> = _practiceState.asStateFlow()

    private val _speedState = MutableStateFlow(SpeedChallengeState())
    val speedState: StateFlow<SpeedChallengeState> = _speedState.asStateFlow()

    private val _balloonState = MutableStateFlow(BalloonGameState())
    val balloonState: StateFlow<BalloonGameState> = _balloonState.asStateFlow()

    private val _workshopState = MutableStateFlow(CustomWorkshopState())
    val workshopState: StateFlow<CustomWorkshopState> = _workshopState.asStateFlow()

    private val _mascotMessage = MutableStateFlow("Salut champion ! Prêt à calculer ensemble ?")
    val mascotMessage: StateFlow<String> = _mascotMessage.asStateFlow()

    private val _showCelebrationDialog = MutableStateFlow(false)
    val showCelebrationDialog: StateFlow<Boolean> = _showCelebrationDialog.asStateFlow()

    private val _celebrationTitle = MutableStateFlow("")
    val celebrationTitle: StateFlow<String> = _celebrationTitle.asStateFlow()

    private val _celebrationSubtitle = MutableStateFlow("")
    val celebrationSubtitle: StateFlow<String> = _celebrationSubtitle.asStateFlow()

    private var speedTimerJob: Job? = null

    init {
        val database = MathDatabase.getDatabase(application)
        repository = MathRepository(database.mathDao())
        userProgress = repository.userProgress.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgressEntity()
        )

        viewModelScope.launch {
            repository.historyRecords.collect {
                historyRecords.value = it
            }
        }
    }

    fun navigateTo(screen: ActiveScreen) {
        _currentScreen.value = screen
        if (screen == ActiveScreen.CUSTOM_WORKSHOP && _workshopState.value.problem == null) {
            setupCustomProblem()
        } else if (screen == ActiveScreen.SPEED_CHALLENGE) {
            startSpeedChallenge()
        } else if (screen == ActiveScreen.BALLOON_GAME) {
            startBalloonGame()
        }
    }

    // --- PRACTICE / ADVENTURE MODE ---
    fun startPracticeSession(operationType: OperationType, level: DifficultyLevel) {
        val firstProblem = MathProblemGenerator.generateProblem(operationType, level)
        _practiceState.value = PracticeSessionState(
            operationType = operationType,
            difficultyLevel = level,
            currentQuestionIndex = 0,
            totalQuestions = 5,
            correctCount = 0,
            currentProblem = firstProblem,
            currentAnswerInput = "",
            carryInputs = emptyMap(),
            isAnswerChecked = false,
            isLastAnswerCorrect = false,
            showHint = false,
            isSessionComplete = false,
            starsEarnedThisSession = 0,
            showConfetti = false
        )
        _mascotMessage.value = "Regarde bien l'opération posée en colonne et commence par les unités !"
        _currentScreen.value = ActiveScreen.VERTICAL_PRACTICE
    }

    fun appendAnswerDigit(digit: String) {
        val current = _practiceState.value
        if (current.isAnswerChecked) return
        if (current.currentAnswerInput.length < 7) {
            _practiceState.value = current.copy(currentAnswerInput = current.currentAnswerInput + digit)
        }
    }

    fun deleteAnswerDigit() {
        val current = _practiceState.value
        if (current.isAnswerChecked) return
        if (current.currentAnswerInput.isNotEmpty()) {
            _practiceState.value = current.copy(currentAnswerInput = current.currentAnswerInput.dropLast(1))
        }
    }

    fun clearAnswer() {
        val current = _practiceState.value
        if (current.isAnswerChecked) return
        _practiceState.value = current.copy(currentAnswerInput = "", carryInputs = emptyMap())
    }

    fun setCarry(columnIndex: Int, value: String) {
        val current = _practiceState.value
        val updated = current.carryInputs.toMutableMap()
        if (value.isEmpty()) {
            updated.remove(columnIndex)
        } else {
            updated[columnIndex] = value
        }
        _practiceState.value = current.copy(carryInputs = updated)
    }

    fun toggleHint() {
        _practiceState.value = _practiceState.value.copy(showHint = !_practiceState.value.showHint)
    }

    fun checkAnswer() {
        val current = _practiceState.value
        val problem = current.currentProblem ?: return
        if (current.currentAnswerInput.isEmpty()) return

        val userNum = current.currentAnswerInput.toLongOrNull() ?: return
        val isCorrect = userNum == problem.expectedResult
        val newCorrectCount = if (isCorrect) current.correctCount + 1 else current.correctCount

        _practiceState.value = current.copy(
            isAnswerChecked = true,
            isLastAnswerCorrect = isCorrect,
            correctCount = newCorrectCount,
            showConfetti = isCorrect
        )

        soundManager.playEncouragement(isSuccess = isCorrect)

        if (isCorrect) {
            val compliments = listOf(
                "Bravo ! C'est exactement le bon résultat !",
                "Bien ! Tu me surprends !",
                "Waw, magnifique calcul posé !",
                "Super travail ! Continue comme ça !"
            )
            _mascotMessage.value = compliments.random()
        } else {
            val encouragement = listOf(
                "Hein ? Regarde bien la solution (${problem.expectedResult}) et continue !",
                "Presque ! Tu vas y arriver au prochain !",
                "Courage ! Prends ton temps pour recompter les retenues."
            )
            _mascotMessage.value = encouragement.random()
        }
    }

    fun nextQuestion() {
        val current = _practiceState.value
        val nextIndex = current.currentQuestionIndex + 1

        if (nextIndex >= current.totalQuestions) {
            // Finish session
            val starsEarned = when (current.correctCount) {
                5 -> 3
                4 -> 2
                3 -> 1
                else -> 0
            }
            _practiceState.value = current.copy(
                isSessionComplete = true,
                starsEarnedThisSession = starsEarned,
                showConfetti = starsEarned > 0
            )

            recordCompletedPractice(current.operationType, current.difficultyLevel, current.correctCount, starsEarned)
        } else {
            val nextProblem = MathProblemGenerator.generateProblem(current.operationType, current.difficultyLevel)
            _practiceState.value = current.copy(
                currentQuestionIndex = nextIndex,
                currentProblem = nextProblem,
                currentAnswerInput = "",
                carryInputs = emptyMap(),
                isAnswerChecked = false,
                isLastAnswerCorrect = false,
                showHint = false,
                showConfetti = false
            )
            _mascotMessage.value = "À toi de jouer pour l'opération ${nextIndex + 1}/${current.totalQuestions} !"
        }
    }

    private fun recordCompletedPractice(
        operationType: OperationType,
        level: DifficultyLevel,
        correctCount: Int,
        starsEarned: Int
    ) {
        viewModelScope.launch {
            val current = userProgress.value
            val newTotalStars = current.totalStars + starsEarned
            val newTotalSolved = current.totalOperationsSolved + 5
            val newTotalCorrect = current.totalCorrect + correctCount

            val newAddStars = if (operationType == OperationType.ADDITION) current.additionStars + starsEarned else current.additionStars
            val newSubStars = if (operationType == OperationType.SUBTRACTION) current.subtractionStars + starsEarned else current.subtractionStars
            val newMulStars = if (operationType == OperationType.MULTIPLICATION) current.multiplicationStars + starsEarned else current.multiplicationStars

            var addLevel = current.additionLevel
            var subLevel = current.subtractionLevel
            var mulLevel = current.multiplicationLevel

            if (correctCount >= 4) {
                when (operationType) {
                    OperationType.ADDITION -> if (level.levelNumber == addLevel && addLevel < 5) addLevel++
                    OperationType.SUBTRACTION -> if (level.levelNumber == subLevel && subLevel < 5) subLevel++
                    OperationType.MULTIPLICATION -> if (level.levelNumber == mulLevel && mulLevel < 5) mulLevel++
                }
            }

            // Check badges
            val currentBadges = current.unlockedBadgesList.split(",").filter { it.isNotBlank() }.toMutableSet()
            currentBadges.add("first_step")
            if (newAddStars >= 15) currentBadges.add("addition_star")
            if (newSubStars >= 15) currentBadges.add("subtraction_star")
            if (newMulStars >= 15) currentBadges.add("multiplication_star")
            if (newTotalSolved >= 100) currentBadges.add("hundred_club")
            if (addLevel == 5 && subLevel == 5 && mulLevel == 5) currentBadges.add("grand_master")

            val updatedEntity = current.copy(
                totalStars = newTotalStars,
                totalOperationsSolved = newTotalSolved,
                totalCorrect = newTotalCorrect,
                additionLevel = addLevel,
                subtractionLevel = subLevel,
                multiplicationLevel = mulLevel,
                additionStars = newAddStars,
                subtractionStars = newSubStars,
                multiplicationStars = newMulStars,
                unlockedBadgesList = currentBadges.joinToString(","),
                lastPlayedTimestamp = System.currentTimeMillis()
            )

            repository.saveProgress(updatedEntity)
            repository.addHistory(
                modeName = "Aventure (${level.nameFr})",
                operationType = operationType.title,
                levelNumber = level.levelNumber,
                score = correctCount,
                totalQuestions = 5,
                starsEarned = starsEarned
            )
        }
    }

    // --- SPEED CHALLENGE MODE ---
    fun startSpeedChallenge() {
        speedTimerJob?.cancel()
        val problem = MathProblemGenerator.generateProblem(
            listOf(OperationType.ADDITION, OperationType.SUBTRACTION, OperationType.MULTIPLICATION).random(),
            DifficultyLevel.LEVEL_2
        )
        _speedState.value = SpeedChallengeState(
            timeLeftSeconds = 60,
            isRunning = true,
            score = 0,
            streak = 0,
            currentProblem = problem,
            currentAnswerInput = "",
            isFinished = false,
            starsEarned = 0,
            totalAnswered = 0
        )
        _currentScreen.value = ActiveScreen.SPEED_CHALLENGE
        _mascotMessage.value = "60 secondes ! Résous un maximum d'opérations posées !"

        speedTimerJob = viewModelScope.launch {
            while (_speedState.value.timeLeftSeconds > 0 && _speedState.value.isRunning) {
                delay(1000)
                val newTime = _speedState.value.timeLeftSeconds - 1
                if (newTime <= 0) {
                    finishSpeedChallenge()
                } else {
                    _speedState.value = _speedState.value.copy(timeLeftSeconds = newTime)
                }
            }
        }
    }

    fun appendSpeedDigit(digit: String) {
        val current = _speedState.value
        if (!current.isRunning || current.isFinished) return
        if (current.currentAnswerInput.length < 6) {
            _speedState.value = current.copy(currentAnswerInput = current.currentAnswerInput + digit)
        }
    }

    fun deleteSpeedDigit() {
        val current = _speedState.value
        if (!current.isRunning || current.isFinished) return
        if (current.currentAnswerInput.isNotEmpty()) {
            _speedState.value = current.copy(currentAnswerInput = current.currentAnswerInput.dropLast(1))
        }
    }

    fun validateSpeedAnswer() {
        val current = _speedState.value
        val problem = current.currentProblem ?: return
        if (current.currentAnswerInput.isEmpty()) return

        val userNum = current.currentAnswerInput.toLongOrNull() ?: return
        val isCorrect = userNum == problem.expectedResult

        val newScore = if (isCorrect) current.score + 10 + (current.streak * 2) else current.score
        val newStreak = if (isCorrect) current.streak + 1 else 0
        val newTotal = current.totalAnswered + 1

        if (isCorrect) {
            if (newStreak >= 3) {
                soundManager.playStreakEncouragement()
            } else {
                soundManager.playEncouragement(isSuccess = true, customPhrase = listOf("Bien !", "Bravo !", "Continue !", "Waw !", "Trop fort !").random())
            }
        } else {
            soundManager.playEncouragement(isSuccess = false, customPhrase = listOf("Courage !", "Continue !", "Presque !").random())
        }

        val nextOp = listOf(OperationType.ADDITION, OperationType.SUBTRACTION, OperationType.MULTIPLICATION).random()
        val nextLevel = if (newScore > 50) DifficultyLevel.LEVEL_3 else DifficultyLevel.LEVEL_2
        val nextProblem = MathProblemGenerator.generateProblem(nextOp, nextLevel)

        _speedState.value = current.copy(
            score = newScore,
            streak = newStreak,
            totalAnswered = newTotal,
            currentProblem = nextProblem,
            currentAnswerInput = ""
        )
    }

    private fun finishSpeedChallenge() {
        speedTimerJob?.cancel()
        val current = _speedState.value
        val stars = when {
            current.score >= 80 -> 5
            current.score >= 50 -> 3
            current.score >= 20 -> 2
            current.score > 0 -> 1
            else -> 0
        }

        _speedState.value = current.copy(
            isRunning = false,
            isFinished = true,
            timeLeftSeconds = 0,
            starsEarned = stars
        )

        viewModelScope.launch {
            val user = userProgress.value
            val newHighScore = maxOf(user.speedChallengeHighScore, current.score)
            val updatedBadges = user.unlockedBadgesList.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (current.score >= 50) updatedBadges.add("speed_demon")
            if (current.streak >= 5) updatedBadges.add("streak_master")

            val updated = user.copy(
                totalStars = user.totalStars + stars,
                speedChallengeHighScore = newHighScore,
                totalOperationsSolved = user.totalOperationsSolved + current.totalAnswered,
                unlockedBadgesList = updatedBadges.joinToString(","),
                lastPlayedTimestamp = System.currentTimeMillis()
            )
            repository.saveProgress(updated)
            repository.addHistory(
                modeName = "Défi Chrono (60s)",
                operationType = "Mixte",
                levelNumber = 2,
                score = current.score,
                totalQuestions = current.totalAnswered,
                starsEarned = stars,
                durationSeconds = 60
            )
        }
    }

    // --- BALLOON POPPING GAME ---
    fun startBalloonGame() {
        val op = listOf(OperationType.ADDITION, OperationType.SUBTRACTION, OperationType.MULTIPLICATION).random()
        val problem = MathProblemGenerator.generateProblem(op, DifficultyLevel.LEVEL_2)
        val balloons = createBalloons(problem.expectedResult)

        _balloonState.value = BalloonGameState(
            currentProblem = problem,
            balloons = balloons,
            score = 0,
            combo = 0,
            lives = 3,
            isGameOver = false,
            starsEarned = 0
        )
        _currentScreen.value = ActiveScreen.BALLOON_GAME
        _mascotMessage.value = "Calcule l'opération posée et fais éclater le bon ballon !"
    }

    private fun createBalloons(correctValue: Long): List<BalloonItem> {
        val colors = listOf(0xFF3B82F6, 0xFFEC4899, 0xFF10B981, 0xFFF59E0B, 0xFF8B5CF6)
        val wrongValues = mutableSetOf<Long>()
        while (wrongValues.size < 3) {
            val delta = listOf(-10, -2, -1, 1, 2, 10, 5, -5).random()
            val candidate = correctValue + delta
            if (candidate >= 0 && candidate != correctValue) {
                wrongValues.add(candidate)
            }
        }
        val allValues = (wrongValues.toList() + correctValue).shuffled()
        val offsets = listOf(0.15f, 0.38f, 0.62f, 0.85f).shuffled()

        return allValues.mapIndexed { index, value ->
            BalloonItem(
                id = index,
                value = value,
                isCorrect = value == correctValue,
                colorHex = colors[index % colors.size],
                offsetXPercent = offsets[index]
            )
        }
    }

    fun popBalloon(balloon: BalloonItem) {
        val current = _balloonState.value
        if (current.isGameOver) return

        if (balloon.isCorrect) {
            val newScore = current.score + 10 + (current.combo * 2)
            val newCombo = current.combo + 1
            val nextOp = listOf(OperationType.ADDITION, OperationType.SUBTRACTION, OperationType.MULTIPLICATION).random()
            val nextProblem = MathProblemGenerator.generateProblem(nextOp, DifficultyLevel.LEVEL_2)
            val newBalloons = createBalloons(nextProblem.expectedResult)

            _balloonState.value = current.copy(
                score = newScore,
                combo = newCombo,
                currentProblem = nextProblem,
                balloons = newBalloons
            )
            _mascotMessage.value = "Boum ! Ballon éclaté ! Continue !"
            soundManager.playEncouragement(isSuccess = true, customPhrase = listOf("Bien !", "Bravo !", "Waw !", "Génial !").random())
        } else {
            soundManager.playEncouragement(isSuccess = false, customPhrase = listOf("Presque !", "Courage !", "Continue !").random())
            val newLives = current.lives - 1
            if (newLives <= 0) {
                val stars = when {
                    current.score >= 60 -> 3
                    current.score >= 30 -> 2
                    current.score > 0 -> 1
                    else -> 0
                }
                _balloonState.value = current.copy(
                    lives = 0,
                    isGameOver = true,
                    starsEarned = stars
                )
                viewModelScope.launch {
                    val user = userProgress.value
                    val updated = user.copy(
                        totalStars = user.totalStars + stars,
                        balloonGameHighScore = maxOf(user.balloonGameHighScore, current.score)
                    )
                    repository.saveProgress(updated)
                }
                _mascotMessage.value = "Partie terminée ! Tu as marqué ${current.score} points !"
            } else {
                _balloonState.value = current.copy(
                    lives = newLives,
                    combo = 0,
                    balloons = current.balloons.map { if (it.id == balloon.id) it.copy(isPopped = true) else it }
                )
                _mascotMessage.value = "Aïe, ce n'était pas le bon ! Il te reste $newLives vies !"
            }
        }
    }

    // --- CUSTOM WORKSHOP (POSER MON OPÉRATION) ---
    fun updateWorkshopTop(input: String) {
        val filtered = input.filter { it.isDigit() }.take(5)
        _workshopState.value = _workshopState.value.copy(topInput = filtered, isVerified = false)
        setupCustomProblem()
    }

    fun updateWorkshopBottom(input: String) {
        val filtered = input.filter { it.isDigit() }.take(5)
        _workshopState.value = _workshopState.value.copy(bottomInput = filtered, isVerified = false)
        setupCustomProblem()
    }

    fun setWorkshopOperation(op: OperationType) {
        _workshopState.value = _workshopState.value.copy(operationType = op, isVerified = false)
        setupCustomProblem()
    }

    fun updateWorkshopUserAnswer(answer: String) {
        _workshopState.value = _workshopState.value.copy(userAnswer = answer)
    }

    fun setWorkshopCarry(columnIndex: Int, carry: String) {
        val carries = _workshopState.value.carries.toMutableMap()
        if (carry.isBlank()) carries.remove(columnIndex) else carries[columnIndex] = carry
        _workshopState.value = _workshopState.value.copy(carries = carries)
    }

    private fun setupCustomProblem() {
        val state = _workshopState.value
        val top = state.topInput.toLongOrNull() ?: 10L
        val bot = state.bottomInput.toLongOrNull() ?: 5L
        val op = state.operationType

        val expected = when (op) {
            OperationType.ADDITION -> top + bot
            OperationType.SUBTRACTION -> if (top >= bot) top - bot else 0L
            OperationType.MULTIPLICATION -> top * bot
        }

        val digits = maxOf(top.toString().length, bot.toString().length, expected.toString().length)

        _workshopState.value = state.copy(
            problem = VerticalProblem(
                id = "custom",
                topNumber = top,
                bottomNumber = bot,
                operation = op,
                expectedResult = expected,
                columnDigits = digits,
                hint = "Vérifie chaque colonne de droite à gauche."
            ),
            userAnswer = "",
            carries = emptyMap(),
            isVerified = false
        )
    }

    fun verifyWorkshop() {
        val state = _workshopState.value
        val problem = state.problem ?: return
        val userNum = state.userAnswer.toLongOrNull() ?: return
        val isCorrect = userNum == problem.expectedResult

        val explanation = if (isCorrect) {
            "Bravo ! $userNum est le résultat exact !"
        } else {
            "Le résultat attendu est ${problem.expectedResult}. Recompte chaque colonne étape par étape."
        }

        _workshopState.value = state.copy(
            isVerified = true,
            isCorrect = isCorrect,
            explanation = explanation
        )

        soundManager.playEncouragement(isSuccess = isCorrect)

        if (isCorrect) {
            viewModelScope.launch {
                val user = userProgress.value
                repository.saveProgress(user.copy(totalStars = user.totalStars + 1))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.destroy()
    }

    // --- REWARDS & AVATARS ---
    fun selectAvatar(avatar: AvatarItem) {
        val user = userProgress.value
        val unlockedList = user.unlockedAvatarsList.split(",").filter { it.isNotBlank() }

        if (unlockedList.contains(avatar.id)) {
            viewModelScope.launch {
                repository.saveProgress(user.copy(selectedAvatarId = avatar.id))
            }
            _mascotMessage.value = "${avatar.name} est maintenant ton compagnon d'apprentissage !"
        } else if (user.totalStars >= avatar.requiredStars) {
            // Unlock avatar
            val newUnlocked = (unlockedList + avatar.id).joinToString(",")
            val newStars = user.totalStars - avatar.requiredStars
            viewModelScope.launch {
                repository.saveProgress(
                    user.copy(
                        totalStars = newStars,
                        selectedAvatarId = avatar.id,
                        unlockedAvatarsList = newUnlocked
                    )
                )
            }
            _celebrationTitle.value = "Nouveau Compagnon Débloqué !"
            _celebrationSubtitle.value = "Tu as débloqué ${avatar.name} (${avatar.iconEmoji}) !"
            _showCelebrationDialog.value = true
        }
    }

    fun dismissCelebration() {
        _showCelebrationDialog.value = false
    }

    fun getBadgesList(): List<BadgeItem> {
        val user = userProgress.value
        val unlockedSet = user.unlockedBadgesList.split(",").filter { it.isNotBlank() }.toSet()
        return repository.allBadges.map { badge ->
            badge.copy(isUnlocked = unlockedSet.contains(badge.id))
        }
    }

    fun getAvatarsList(): List<AvatarItem> {
        val user = userProgress.value
        val unlockedSet = user.unlockedAvatarsList.split(",").filter { it.isNotBlank() }.toSet()
        return repository.allAvatars.map { avatar ->
            avatar.copy(isUnlocked = unlockedSet.contains(avatar.id) || avatar.id == "owl_mathi")
        }
    }

    fun getSelectedAvatar(): AvatarItem {
        val user = userProgress.value
        return repository.allAvatars.find { it.id == user.selectedAvatarId } ?: repository.allAvatars.first()
    }
}
