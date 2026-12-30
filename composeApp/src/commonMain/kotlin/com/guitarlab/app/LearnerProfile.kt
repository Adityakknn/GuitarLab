package com.guitarlab.app

enum class Experience { Beginner, Intermediate, Advanced }
enum class Guitar { Acoustic, Classical, Electric }
enum class Hand { Right, Left }
enum class Language(val tag: String?) { Device(null), Indonesian("id"), English("en") }
enum class Interest { Chords, Melody, Rhythm, Fingerstyle }

data class LearnerProfile(
    val experience: Experience = Experience.Beginner,
    val guitar: Guitar = Guitar.Acoustic,
    val hand: Hand = Hand.Right,
    val goalMinutes: Int = 10,
    val interests: Set<Interest> = emptySet(),
    val language: Language = Language.Device
) {
    init { require(goalMinutes in dailyGoals) }

    companion object {
        val dailyGoals = listOf(5, 10, 15, 20, 30, 45, 60)

        fun decode(fields: Map<String, String>): LearnerProfile = LearnerProfile(
            experience = enumOrDefault(fields["experience"], Experience.Beginner),
            guitar = enumOrDefault(fields["guitar"], Guitar.Acoustic),
            hand = enumOrDefault(fields["hand"], Hand.Right),
            goalMinutes = fields["goal"]?.toIntOrNull()?.takeIf { it in dailyGoals } ?: 10,
            interests = fields["interests"].orEmpty().split(',').mapNotNull { name ->
                Interest.entries.find { it.name == name }
            }.toSet(),
            language = enumOrDefault(fields["language"], Language.Device)
        )

        private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
            enumValues<T>().find { it.name == name } ?: default
    }

    fun encode(): Map<String, String> = mapOf(
        "experience" to experience.name, "guitar" to guitar.name, "hand" to hand.name,
        "goal" to goalMinutes.toString(), "interests" to interests.joinToString(",") { it.name },
        "language" to language.name
    )
}
