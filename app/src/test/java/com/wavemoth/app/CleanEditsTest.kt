package com.wavemoth.app

import com.grack.nanojson.JsonParser
import com.wavemoth.app.data.YouTubeSource
import org.junit.Assert.assertEquals
import org.junit.Test

class CleanEditsTest {
    private fun row(id: String, title: String, artist: String, explicit: Boolean) = """
        {"musicResponsiveListItemRenderer": {
          "playlistItemData": {"videoId": "$id"},
          "flexColumns": [
            {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "$title"}]}}},
            {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "$artist"}, {"text": " • Album"}]}}}
          ],
          "badges": [${if (explicit) """{"musicInlineBadgeRenderer": {"icon": {"iconType": "MUSIC_EXPLICIT_BADGE"}}}""" else ""}]
        }}
    """

    @Test
    fun dropsOnlyCleanEditsThatHaveAnExplicitTwin() {
        val json = JsonParser.`object`().from(
            """{"contents": [
                ${row("clean000001", "Starboy", "The Weeknd", explicit = false)},
                ${row("explicit001", "Starboy", "The Weeknd", explicit = true)},
                ${row("cover000001", "Starboy", "Someone Else", explicit = false)},
                ${row("onlyclean01", "Blinding Lights", "The Weeknd", explicit = false)}
            ]}""",
        )
        assertEquals(setOf("clean000001"), YouTubeSource.cleanEdits(json))
    }
}
