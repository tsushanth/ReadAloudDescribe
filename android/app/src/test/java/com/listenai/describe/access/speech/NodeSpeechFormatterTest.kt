package com.listenai.describe.access.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class NodeSpeechFormatterTest {
    @Test
    fun ownTextWins() {
        assertEquals("Submit", NodeSpeechFormatter.labelFor("Submit", "desc") { listOf("child") })
    }

    @Test
    fun contentDescriptionBeforeChildren() {
        assertEquals(
            "Fast model, about 640 MB download",
            NodeSpeechFormatter.labelFor(null, "Fast model, about 640 MB download") { listOf("Fast — ~640 MB") },
        )
    }

    @Test
    fun mergedControlUsesChildText() {
        // A Compose button: the focusable node has no text, its child Text does.
        assertEquals("Next item", NodeSpeechFormatter.labelFor("", null) { listOf("Next item", " ", "") })
    }

    @Test
    fun childTextsJoinedAndDeduplicated() {
        assertEquals("A, B", NodeSpeechFormatter.labelFor(null, null) { listOf("A", "B", "A") })
    }

    @Test
    fun nothingAnywhereIsUnlabeled() {
        assertEquals("unlabeled", NodeSpeechFormatter.labelFor(null, " ") { emptyList() })
    }

    @Test
    fun radioButtonIsNotPlainButton() {
        assertEquals("radio button", NodeSpeechFormatter.roleForClass("android.widget.RadioButton"))
        assertEquals("button", NodeSpeechFormatter.roleForClass("android.widget.Button"))
        assertEquals("checkbox", NodeSpeechFormatter.roleForClass("android.widget.CheckBox"))
        assertEquals(null, NodeSpeechFormatter.roleForClass("android.view.View"))
    }
}
