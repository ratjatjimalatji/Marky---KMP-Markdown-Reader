package com.ratjatji.marky.feature.settings.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.ratjatji.marky.feature.settings.domain.model.EditorTextSize
import kotlin.test.Test

class EditorTextSizeFontSizeTest {

    @Test
    fun `default size matches the editor body token of 16sp`() {
        assertThat(EditorTextSize.Default.fontSize.value).isEqualTo(16f)
    }

    @Test
    fun `sizes strictly increase from small to large`() {
        val sizes = EditorTextSize.entries.map { it.fontSize.value }
        assertThat(sizes.zipWithNext().all { (a, b) -> a < b }, name = sizes.toString()).isTrue()
    }
}
