package com.listenai.describe

/**
 * What the describe screen says when describing a shared image could not finish (unresponsive-tap audit 2026-12-29). Before, a
 * failed engine load or an empty/failed stream left "The description will appear here once the model is ready." up for good.
 * Plain English like the rest of this English-only screen.
 */
object DescribeOutcome {
    const val ENGINE_FAILED =
        "Couldn't start the description model on this phone. Pick the other model above, or close the app and share the image again." // i18n-ok: English-only app
    const val NOTHING_DESCRIBED = "Couldn't describe this image. Share it again to try once more." // i18n-ok: English-only app

    /** The message to show after a stream ended, or null when the screen already shows a description or an error. */
    fun messageAfterStream(generated: Int, text: String, shown: String?): String? = when {
        generated > 0 && text.isNotBlank() -> null
        !shown.isNullOrBlank() -> null // an "(error: ...)" from the engine, or a partial description
        else -> NOTHING_DESCRIBED
    }
}
