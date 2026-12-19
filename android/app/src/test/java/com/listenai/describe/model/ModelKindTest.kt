package com.listenai.describe.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ModelKindTest {
    @Test
    fun accessibilityLabelsAreSpeakable() {
        assertEquals("Fast model, about 640 MB download", ModelKind.SMOLVLM2_500M.accessibilityLabel)
        assertEquals("Detailed model, about 1.9 GB download", ModelKind.MOONDREAM2.accessibilityLabel)
        for (kind in ModelKind.entries) assertFalse(kind.accessibilityLabel.contains("~"))
    }
}
