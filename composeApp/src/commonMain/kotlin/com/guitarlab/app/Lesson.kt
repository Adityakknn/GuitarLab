package com.guitarlab.app

data class Lesson(
    val id: String,
    val title: String,
    val body: String,
    val question: String,
    val choices: List<String>,
    val answer: Int,
    val hint: String,
    val objective: String = "",
    val estimatedMinutes: Int = 0,
    val prerequisites: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank() && choices.distinct().size == choices.size)
        require(choices.size >= 2 && answer in choices.indices)
    }

    fun isAvailable(completed: Set<String>): Boolean = id in completed || completed.containsAll(prerequisites)

    fun isCorrect(choice: Int): Boolean = choice == answer
}
