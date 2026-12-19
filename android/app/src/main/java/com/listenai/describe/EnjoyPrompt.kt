package com.listenai.describe

import android.app.Activity
import android.content.Context
import com.kreativekoala.enjoy.Enjoy

/**
 * App glue for "Enjoying ReadAloud Describe?" (RatingKit-Android `:enjoy`). The module owns eligibility (3 descriptions on 3 different
 * days, or 5 in total; once per install; never after an answer or two dismissals) and stays away in a session where the
 * WhatsNew card showed. The card has TalkBack labels (heading + live region, buttons read as buttons).
 *
 * A success is a finished photo description in [DescribeActivity] (the share / home screen). Offered only there, after the
 * description has been generated and read aloud ([PLACEMENT_AFTER_DESCRIBE]). Never from the accessibility service or the
 * screen-reader overlay. Never sends the photo or its description.
 *
 * Sink: EmailSink. Nothing is sent to a server: Yes and Skip go nowhere, and a typed "What could be better?" note opens the
 * mail app addressed to support, which the person sends themselves. HttpSink (kreativekoala.llc/api/feedback) needs Play
 * Data safety to declare App activity for this app first, which was not confirmed on 2026-12-19.
 */
object EnjoyPrompt {
    const val SUPPORT_EMAIL = "support@kreativekoala.llc"

    const val PLACEMENT_AFTER_DESCRIBE = "after_describe"

    /** After speech ends, so the person hears the whole description first. */
    const val SHOW_DELAY_MS = 1500L

    fun recordDescription(context: Context) = Enjoy.recordSuccess(context)

    fun maybeShow(activity: Activity, placement: String): Boolean = Enjoy.maybeShow(activity, placement)
}
