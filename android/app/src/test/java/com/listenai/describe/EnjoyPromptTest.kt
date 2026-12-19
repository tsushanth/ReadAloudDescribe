package com.listenai.describe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EnjoyPromptTest {
    private val src = File("src/main/java/com/listenai/describe")

    @Test fun askedOnlyFromDescribeActivityNeverFromTheAccessibilityService() {
        val callers = src.walkTopDown().filter { it.extension == "kt" && it.name != "EnjoyPrompt.kt" }
            .filter { it.readText().contains("maybeShow(") && it.readText().contains("EnjoyPrompt") }.map { it.name }.toSet()
        assertEquals(setOf("DescribeActivity.kt"), callers)
        val access = File(src, "access").walkTopDown().filter { it.extension == "kt" }
        for (f in access) assertTrue(f.name, !f.readText().contains("Enjoy"))
    }

    @Test fun waitsUntilTheDescriptionHasBeenSpoken() {
        val a = File(src, "DescribeActivity.kt").readText()
        assertTrue(a.contains("val enjoySafe = describedCount > 0 && !describing && ttsState !is DescribeTts.State.Speaking"))
    }

    @Test fun placementIsAValidId() {
        assertTrue(Regex("[a-z0-9_]{1,40}").matches(EnjoyPrompt.PLACEMENT_AFTER_DESCRIBE))
    }
}
