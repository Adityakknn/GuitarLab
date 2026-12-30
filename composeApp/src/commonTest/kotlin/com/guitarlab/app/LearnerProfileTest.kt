package com.guitarlab.app

import kotlin.test.*

class LearnerProfileTest {
    @Test fun freshInstallUsesDeviceLanguageAndTenMinuteGoal() {
        assertEquals(LearnerProfile(), LearnerProfile.decode(emptyMap()))
    }

    @Test fun editedProfileRoundTrips() {
        val edited = LearnerProfile(Experience.Advanced, Guitar.Electric, Hand.Left, 30,
            setOf(Interest.Melody, Interest.Fingerstyle), Language.English)
        assertEquals(edited, LearnerProfile.decode(edited.encode()))
    }

    @Test fun unknownStoredValuesKeepValidFields() {
        val fields = mapOf("language" to "obsolete", "goal" to "-1", "interests" to "Melody,unknown",
            "hand" to "Left")
        assertEquals(LearnerProfile(hand = Hand.Left, interests = setOf(Interest.Melody)),
            LearnerProfile.decode(fields))
    }
}
