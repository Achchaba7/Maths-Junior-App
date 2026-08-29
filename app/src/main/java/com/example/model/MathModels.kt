package com.example.model

enum class OperationType(val symbol: String, val title: String, val colorHex: Long) {
    ADDITION("+", "Addition", 0xFF6750A4),
    SUBTRACTION("-", "Soustraction", 0xFFD81B60),
    MULTIPLICATION("×", "Multiplication", 0xFF00897B)
}

enum class DifficultyLevel(
    val levelNumber: Int,
    val nameFr: String,
    val gradeHint: String,
    val description: String,
    val requiredStars: Int
) {
    LEVEL_1(1, "Niveau 1 : Débutant", "CP - CE1", "Nombres de 1 à 20, sans retenue", 0),
    LEVEL_2(2, "Niveau 2 : Apprenti", "CE1 - CE2", "Nombres à 2 chiffres, retenues simples", 15),
    LEVEL_3(3, "Niveau 3 : Champion", "CE2 - CM1", "Nombres à 3 chiffres, retenues & tables 2 à 9", 40),
    LEVEL_4(4, "Niveau 4 : Génie", "CM1 - CM2", "Nombres jusqu'à 1 000, calculs posés avancés", 80),
    LEVEL_5(5, "Niveau 5 : Maître Maths", "CM2 & Plus", "Grands nombres et défis chronométrés", 130)
}

data class VerticalProblem(
    val id: String,
    val topNumber: Long,
    val bottomNumber: Long,
    val operation: OperationType,
    val expectedResult: Long,
    val hasCarrying: Boolean = false,
    val columnDigits: Int = 3,
    val hint: String = ""
)

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val requiredProgress: Int,
    val isUnlocked: Boolean = false
)

data class AvatarItem(
    val id: String,
    val name: String,
    val title: String,
    val iconEmoji: String,
    val requiredStars: Int,
    val isUnlocked: Boolean = false,
    val catchphrase: String
)

enum class ActiveScreen {
    WELCOME,
    HOME,
    ADVENTURE_SELECT,
    VERTICAL_PRACTICE,
    SPEED_CHALLENGE,
    BALLOON_GAME,
    CUSTOM_WORKSHOP,
    REWARDS_TROPHIES,
    STATS_PROFILE
}

