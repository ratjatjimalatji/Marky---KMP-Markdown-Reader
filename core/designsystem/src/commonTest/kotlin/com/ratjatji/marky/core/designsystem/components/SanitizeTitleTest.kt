package com.ratjatji.marky.core.designsystem.components

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlin.test.Test

class SanitizeTitleTest {

    @Test
    fun `empty input stays empty`() {
        assertThat(sanitizeTitle("")).isEqualTo("")
    }

    @Test
    fun `each line break becomes exactly one space`() {
        listOf("Book\noutline", "Book\r\noutline", "Book\routline").forEach { input ->
            assertThat(sanitizeTitle(input), name = input.replace("\r", "\\r").replace("\n", "\\n")).isEqualTo("Book outline")
        }
    }

    @Test
    fun `pasted multi-line text keeps every line on one line`() {
        assertThat(sanitizeTitle("a\n\nb\r\n")).isEqualTo("a  b ")
    }

    @Test
    fun `exactly the max length is kept whole`() {
        val title = "x".repeat(NoteTitleMaxLength)
        assertThat(sanitizeTitle(title)).isEqualTo(title)
    }

    @Test
    fun `one char past the max length is cut to the max`() {
        assertThat(sanitizeTitle("x".repeat(NoteTitleMaxLength + 1)).length).isEqualTo(NoteTitleMaxLength)
    }

    @Test
    fun `a surrogate pair straddling the cap is dropped whole and never split`() {
        // 199 chars + "📝" (2 UTF-16 units) puts the high surrogate at index 199.
        val input = "x".repeat(NoteTitleMaxLength - 1) + "📝" + "tail"
        val out = sanitizeTitle(input)
        assertThat(out).isEqualTo("x".repeat(NoteTitleMaxLength - 1))
        assertThat(out.last().isHighSurrogate()).isEqualTo(false)
    }

    @Test
    fun `emoji and non-Latin titles under the cap are untouched`() {
        listOf("📝 Ideas", "👨‍👩‍👧‍👦 trip", "مذكرات", "読書リスト", "café").forEach { title ->
            assertThat(sanitizeTitle(title) == title, name = title).isTrue()
        }
    }
}
