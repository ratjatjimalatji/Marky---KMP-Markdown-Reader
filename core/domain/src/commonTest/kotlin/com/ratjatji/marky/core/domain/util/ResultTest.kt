package com.ratjatji.marky.core.domain.util

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

class ResultTest {

    private enum class TestError : Error { FIRST, SECOND }

    private fun success(value: String): Result<String, TestError> = Result.Success(value)
    private fun failure(error: TestError): Result<String, TestError> = Result.Error(error)

    @Test
    fun `map transforms success data`() {
        val result = success("note").map { it.length }

        assertThat(result).isEqualTo(Result.Success(4))
    }

    @Test
    fun `map keeps the exact error and never invokes the transform`() {
        var invoked = false

        val result = failure(TestError.SECOND).map { invoked = true; it.length }

        assertThat(result).isEqualTo(Result.Error(TestError.SECOND))
        assertThat(invoked).isEqualTo(false)
    }

    @Test
    fun `map may produce null data`() {
        val result: Result<String?, TestError> = success("x").map { null }

        assertThat(result).isEqualTo(Result.Success(null))
    }

    @Test
    fun `map preserves emoji and ZWJ payloads untouched`() {
        val family = "👨‍👩‍👧‍👦 notes 👍🏽"

        val result = success(family).map { it }

        assertThat((result as Result.Success).data).isEqualTo(family)
    }

    @Test
    fun `exception thrown by map lambda propagates instead of becoming an error`() {
        assertFailure { success("a").map { error("boom") } }
            .isInstanceOf<IllegalStateException>()
    }

    @Test
    fun `onSuccess fires once with the data and returns the same instance`() {
        val original = success("hello")
        val seen = mutableListOf<String>()

        val returned = original.onSuccess { seen += it }

        assertThat(seen).containsExactly("hello")
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onSuccess does not fire for an error`() {
        val original = failure(TestError.FIRST)
        val seen = mutableListOf<String>()

        val returned = original.onSuccess { seen += it }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onFailure fires once with the error and returns the same instance`() {
        val original = failure(TestError.FIRST)
        val seen = mutableListOf<TestError>()

        val returned = original.onFailure { seen += it }

        assertThat(seen).containsExactly(TestError.FIRST)
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `onFailure does not fire for a success`() {
        val original = success("ok")
        val seen = mutableListOf<TestError>()

        val returned = original.onFailure { seen += it }

        assertThat(seen).isEmpty()
        assertThat(returned).isSameInstanceAs(original)
    }

    @Test
    fun `chained onSuccess and onFailure run exactly one branch`() {
        val calls = mutableListOf<String>()

        success("a").onSuccess { calls += "success" }.onFailure { calls += "failure" }
        failure(TestError.FIRST).onSuccess { calls += "success" }.onFailure { calls += "failure" }

        assertThat(calls).containsExactly("success", "failure")
    }

    @Test
    fun `asEmptyResult turns success data into Unit`() {
        val result: EmptyResult<TestError> = success("dropped").asEmptyResult()

        assertThat(result).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun `asEmptyResult keeps the error`() {
        val result: EmptyResult<TestError> = failure(TestError.SECOND).asEmptyResult()

        assertThat(result).isEqualTo(Result.Error(TestError.SECOND))
    }
}
