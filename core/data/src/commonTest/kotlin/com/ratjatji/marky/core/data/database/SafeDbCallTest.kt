package com.ratjatji.marky.core.data.database

import androidx.sqlite.SQLiteException
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.ratjatji.marky.core.domain.util.DataError
import com.ratjatji.marky.core.domain.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class SafeDbCallTest {

    @Test
    fun `returns the value on success`() = runTest {
        val result = safeDbCall { "📝 note" }

        assertThat(result).isEqualTo(Result.Success("📝 note"))
    }

    @Test
    fun `null value is a success and not an error`() = runTest {
        val result = safeDbCall<String?> { null }

        assertThat(result).isEqualTo(Result.Success(null))
    }

    @Test
    fun `sqlite exception becomes a local error instead of escaping`() = runTest {
        val result = safeDbCall<Unit> { throw SQLiteException("Error code: 1, message: boom") }

        assertThat(result).isInstanceOf<Result.Error<DataError.Local>>()
    }

    @Test
    fun `cancellation is rethrown and never converted to an error`() = runTest {
        assertFailure { safeDbCall<Unit> { throw CancellationException("cancelled") } }
            .isInstanceOf<CancellationException>()
    }

    @Test
    fun `non-sqlite exceptions are not swallowed`() = runTest {
        assertFailure { safeDbCall<Unit> { throw IllegalStateException("bug") } }
            .isInstanceOf<IllegalStateException>()
    }

    @Test
    fun `disk full messages classify as DISK_FULL`() {
        listOf(
            "Error code: 13, message: database or disk is full",
            "Error code: 13, message: ",
            "SQLITE_FULL",
            "DATABASE OR DISK IS FULL",
        ).forEach { message ->
            assertThat(sqliteErrorFor(message), name = "message=\"$message\"")
                .isEqualTo(DataError.Local.DISK_FULL)
        }
    }

    @Test
    fun `other messages classify as UNKNOWN`() {
        listOf(
            null,
            "",
            "Error code: 19, message: UNIQUE constraint failed",
            "Error code: 130, message: something else",
            "Error code: 1, message: full text search unavailable",
            "SQLITE_FULLTEXT_DISABLED",
        ).forEach { message ->
            assertThat(sqliteErrorFor(message), name = "message=\"$message\"")
                .isEqualTo(DataError.Local.UNKNOWN)
        }
    }
}
