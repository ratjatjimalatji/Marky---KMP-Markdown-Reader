package com.ratjatji.marky.core.designsystem.components

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class FirstMatchTest {

    private fun matched(text: String, query: String?): String? =
        firstMatch(text, query)?.let { text.substring(it) }

    @Test
    fun `null empty and whitespace-only queries highlight nothing`() {
        listOf(null, "", "   ", "\n\t").forEach { query ->
            assertThat(firstMatch("The river changed course", query), name = "query=\"$query\"").isNull()
        }
    }

    @Test
    fun `query padding is trimmed before matching`() {
        assertThat(firstMatch("The river", "  river ")).isEqualTo(4..8)
    }

    @Test
    fun `matching ignores case and keeps the text's original casing`() {
        assertThat(matched("The River changed", "rIVER")).isEqualTo("River")
    }

    @Test
    fun `no occurrence returns null`() {
        assertThat(firstMatch("Meeting notes", "zebra")).isNull()
    }

    @Test
    fun `only the first of several occurrences is returned`() {
        assertThat(firstMatch("river, river, river", "river")).isEqualTo(0..4)
    }

    @Test
    fun `a match at the very end of the text has an inclusive last index`() {
        val text = "Cross the river"
        val range = firstMatch(text, "river")!!
        assertThat(range.last).isEqualTo(text.lastIndex)
    }

    @Test
    fun `a query longer than the text never matches`() {
        assertThat(firstMatch("riv", "river")).isNull()
    }

    @Test
    fun `regex metacharacters are matched literally`() {
        assertThat(firstMatch("axb", "a.b")).isNull()
        assertThat(matched("call f(x) here", "f(x)")).isEqualTo("f(x)")
    }

    @Test
    fun `emoji surrogate pairs are never split`() {
        assertThat(matched("Ideas 📝 and 👨‍👩‍👧‍👦 trips", "👨‍👩‍👧‍👦")).isEqualTo("👨‍👩‍👧‍👦")
        assertThat(matched("📝 river notes", "river")).isEqualTo("river")
    }

    @Test
    fun `characters whose lowercase form is longer do not shift offsets`() {
        // "İ".lowercase() is two chars; lowercasing the whole text first would misplace the match.
        assertThat(matched("İİİ river", "river")).isEqualTo("river")
    }

    @Test
    fun `precomposed and decomposed accents are not treated as equal`() {
        // Documented behaviour: no Unicode normalisation is applied.
        assertThat(firstMatch("café", "café")).isNull()
    }
}
