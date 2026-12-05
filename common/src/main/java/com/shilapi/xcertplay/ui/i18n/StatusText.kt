package com.shilapi.xcertplay.ui.i18n

import java.util.Locale

/**
 * LibreHU: the connection stage line of the home screen in the user's language.
 *
 * The stages stay plain English where they are produced, because the same text goes to the logs. Here a fixed stage
 * is looked up as `status.<words>` (lower case, words joined by `_`, like the hotspot states), and the few stages
 * that carry a value keep it inside a translated template. A stage without a translation is shown as it is.
 */
fun statusText(stage: String): String {
    trOr("status." + slug(stage), "").let { if (it.isNotEmpty()) return it }
    STOPPED.matchEntire(stage)?.let { m ->
        return tr("status.stopped_after", "reason" to statusText(m.groupValues[1]), "count" to m.groupValues[2])
    }
    for ((prefix, key) in TEMPLATES) {
        if (stage.startsWith(prefix)) return tr(key, "value" to statusText(stage.removePrefix(prefix)))
    }
    return stage
}

private val STOPPED = Regex("^(.*); stopped after (\\d+) attempts$")

private val TEMPLATES =
    listOf(
        "Failed: " to "status.failed",
        "Hotspot ready: " to "status.hotspot_ready",
        "Reconnecting after " to "status.reconnecting_after",
    )

private fun slug(text: String): String =
    text.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_')
