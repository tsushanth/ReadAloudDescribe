package com.listenai.describe.access.speech

import android.view.accessibility.AccessibilityNodeInfo

/**
 * Builds a spoken utterance from a node's role + label + state, e.g.
 * "Submit, button" or "Remember me, checkbox, checked". This is the
 * ground-truth path and stays entirely independent of the AI describe
 * engine — never delegates to the VLM for on-screen text, per the
 * documented hallucination risk (see engine/DescribePrompts.kt).
 */
object NodeSpeechFormatter {
    /** Stop gathering child text past this depth (deep trees are rare and slow to walk). */
    private const val MAX_CHILD_DEPTH = 4

    fun format(node: AccessibilityNodeInfo): String {
        val label = labelFor(
            text = node.text?.toString(),
            contentDescription = node.contentDescription?.toString(),
            childTexts = { childLabels(node, depth = 1) },
        )
        return listOfNotNull(label, roleForClass(node.className?.toString()), stateFor(node))
            .joinToString(", ")
    }

    /**
     * The node's own text, then its content description, then (like
     * TalkBack) the text of its non-focusable descendants. Compose
     * buttons, radio rows and other merged controls expose their label
     * only on child nodes, so without the last step they came out as
     * "unlabeled".
     */
    internal fun labelFor(
        text: String?,
        contentDescription: String?,
        childTexts: () -> List<String>,
    ): String =
        text?.takeIf { it.isNotBlank() }
            ?: contentDescription?.takeIf { it.isNotBlank() }
            ?: childTexts().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                .joinToString(", ").takeIf { it.isNotEmpty() }
            ?: "unlabeled"

    /**
     * Most specific class names first: "RadioButton" also contains
     * "Button".
     */
    internal fun roleForClass(className: String?): String? {
        if (className == null) return null
        return when {
            className.contains("RadioButton") -> "radio button"
            className.contains("CheckBox") -> "checkbox"
            className.contains("Switch") -> "switch"
            className.contains("Button") -> "button"
            className.contains("EditText") -> "text field"
            className.contains("ImageView") -> "image"
            else -> null
        }
    }

    private fun childLabels(node: AccessibilityNodeInfo, depth: Int): List<String> {
        if (depth > MAX_CHILD_DEPTH) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            // A focusable child is its own stop; the reader will reach it separately.
            if (child.isFocusable || !child.isVisibleToUser) continue
            val own = child.text?.toString()?.takeIf { it.isNotBlank() }
                ?: child.contentDescription?.toString()?.takeIf { it.isNotBlank() }
            if (own != null) out.add(own) else out.addAll(childLabels(child, depth + 1))
        }
        return out
    }

    private fun stateFor(node: AccessibilityNodeInfo): String? = when {
        node.isCheckable && node.isChecked -> "checked"
        node.isCheckable && !node.isChecked -> "not checked"
        !node.isEnabled -> "disabled"
        node.isSelected -> "selected"
        else -> null
    }
}
