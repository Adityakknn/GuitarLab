package com.guitarlab.app

import kotlin.test.*

class LessonTest {
    private val lesson = Lesson("strings", "Senar", "Setelan standar", "Senar 5?", listOf("D", "A"), 1, "Hitung dari senar 6.")

    @Test fun onlyKeyedAnswerPasses() {
        assertTrue(lesson.isCorrect(1))
        assertFalse(lesson.isCorrect(0))
        assertFalse(lesson.isCorrect(-1))
    }

    @Test fun chordLessonRequiresBothFoundationsButLegacyCompletionCanBeReviewed() {
        val chord = lesson.copy(id = "em", prerequisites = setOf("strings", "fretting"))
        assertFalse(chord.isAvailable(setOf("strings")))
        assertTrue(chord.isAvailable(setOf("strings", "fretting")))
        assertTrue(chord.isAvailable(setOf("em")))
        assertTrue(lesson.isAvailable(emptySet()))
    }

    @Test fun rejectsInvalidAnswerKey() {
        assertFailsWith<IllegalArgumentException> { lesson.copy(answer = 2) }
    }
}
