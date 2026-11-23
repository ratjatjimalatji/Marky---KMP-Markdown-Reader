package com.ratjatji.marky.core.designsystem.components

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class GroupThousandsTest {

    @Test
    fun `values below one thousand have no separator`() {
        listOf(0 to "0", 7 to "7", 999 to "999").forEach { (value, expected) ->
            assertThat(groupThousands(value), name = "value=$value").isEqualTo(expected)
        }
    }

    @Test
    fun `exactly one thousand gets its first separator`() {
        assertThat(groupThousands(1000)).isEqualTo("1,000")
    }

    @Test
    fun `every three digits from the right are grouped`() {
        assertThat(groupThousands(1_204)).isEqualTo("1,204")
        assertThat(groupThousands(12_345_678)).isEqualTo("12,345,678")
    }

    @Test
    fun `negative values keep the sign outside the groups`() {
        assertThat(groupThousands(-1_204)).isEqualTo("-1,204")
        assertThat(groupThousands(-999)).isEqualTo("-999")
    }

    @Test
    fun `Int MIN_VALUE does not overflow when taking the absolute value`() {
        assertThat(groupThousands(Int.MIN_VALUE)).isEqualTo("-2,147,483,648")
    }

    @Test
    fun `Int MAX_VALUE is grouped fully`() {
        assertThat(groupThousands(Int.MAX_VALUE)).isEqualTo("2,147,483,647")
    }
}
