package com.ratjatji.marky.feature.notes.data.sample

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class SampleNotesTest {

    private val notes = SampleNotes.all

    @Test
    fun `exactly one note is pinned and it is the welcome note`() {
        assertThat(notes.filter { it.pinned }.map { it.title }).containsExactly("Welcome to Marky")
    }

    @Test
    fun `titles are unique and not blank`() {
        assertThat(notes.all { it.title.isNotBlank() }, name = "no blank titles").isTrue()
        assertThat(notes.map { it.title }.toSet().size).isEqualTo(notes.size)
    }

    @Test
    fun `last-edited offsets are distinct so the list order is stable`() {
        assertThat(notes.map { it.minutesAgo }.toSet().size).isEqualTo(notes.size)
        assertThat(notes.sortedBy { it.minutesAgo }.map { it.title }).isEqualTo(notes.map { it.title })
    }

    @Test
    fun `bodies do not repeat the title as a leading heading`() {
        notes.forEach { note ->
            assertThat(note.body.lineSequence().first().trimStart().startsWith("#"), name = note.title).isFalse()
        }
    }

    @Test
    fun `bodies carry no margin pipes or indentation left over from trimMargin`() {
        notes.forEach { note ->
            assertThat(note.body.lines().any { it.startsWith("|") || it.startsWith("    ") }, name = note.title).isFalse()
        }
    }

    @Test
    fun `no out-of-scope markdown is used`() {
        // Spec excludes images; design decisions exclude strikethrough and tables.
        val outOfScope = mapOf(
            "strikethrough" to Regex("~~"),
            "image" to Regex("!\\["),
            "table row" to Regex("(?m)^\\s*\\|.*\\|\\s*$"),
            "horizontal rule" to Regex("(?m)^\\s*(-{3,}|\\*{3,})\\s*$"),
        )
        notes.forEach { note ->
            outOfScope.forEach { (what, regex) ->
                assertThat(regex.containsMatchIn(note.body), name = "${note.title}: $what").isFalse()
            }
        }
    }

    @Test
    fun `every comment opener has a closer on the same line`() {
        notes.forEach { note ->
            note.body.lines().filter { "<!--" in it }.forEach { line ->
                assertThat(line.indexOf("-->") > line.indexOf("<!--"), name = "${note.title}: $line").isTrue()
            }
        }
    }

    @Test
    fun `code fences are balanced`() {
        notes.forEach { note ->
            val fences = note.body.lines().count { it.trimStart().startsWith("```") }
            assertThat(fences % 2, name = note.title).isEqualTo(0)
        }
    }

    @Test
    fun `together the notes demonstrate every in-scope element`() {
        val all = notes.joinToString("\n") { it.body }
        mapOf(
            "heading" to Regex("(?m)^#{1,3} "),
            "bold" to Regex("\\*\\*[^*]+\\*\\*"),
            "italic" to Regex("(?<![*\\w])\\*[^*\\s][^*]*\\*(?!\\*)"),
            "inline code" to Regex("`[^`\\n]+`"),
            "quote" to Regex("(?m)^> "),
            "bullet" to Regex("(?m)^- (?!\\[)"),
            "numbered" to Regex("(?m)^\\d+\\. "),
            "unchecked task" to Regex("(?m)^- \\[ \\] "),
            "checked task" to Regex("(?m)^- \\[x\\] "),
            "code block" to Regex("(?m)^```"),
            "link" to Regex("\\[[^]]+]\\(https://[^)]+\\)"),
            "comment" to Regex("<!--.+?-->"),
        ).forEach { (what, regex) ->
            assertThat(regex.containsMatchIn(all), name = what).isTrue()
        }
    }
}
