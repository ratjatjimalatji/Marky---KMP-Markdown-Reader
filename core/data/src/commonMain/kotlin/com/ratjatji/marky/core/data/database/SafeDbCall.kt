package com.ratjatji.marky.core.data.database

import androidx.sqlite.SQLiteException
import com.ratjatji.marky.core.domain.util.DataError
import com.ratjatji.marky.core.domain.util.Result
import kotlinx.coroutines.CancellationException

/**
 * Runs a database operation and converts SQLite failures into a typed [DataError.Local].
 * Room's bundled driver throws the multiplatform [SQLiteException] on Android and iOS.
 * Coroutine cancellation and non-SQLite exceptions (programming errors) are rethrown.
 */
suspend inline fun <T> safeDbCall(crossinline execute: suspend () -> T): Result<T, DataError.Local> {
    return try {
        Result.Success(execute())
    } catch (e: CancellationException) {
        throw e
    } catch (e: SQLiteException) {
        Result.Error(sqliteErrorFor(e.message))
    }
}

/**
 * Classifies an SQLite error message. The bundled driver formats messages as
 * `"Error code: <code>, message: <text>"`; a full disk is code 13 (`SQLITE_FULL`,
 * "database or disk is full").
 */
@PublishedApi
internal fun sqliteErrorFor(message: String?): DataError.Local {
    val text = message.orEmpty()
    val isDiskFull = SQLITE_FULL_NAME.containsMatchIn(text) ||
        SQLITE_FULL_CODE.containsMatchIn(text) ||
        text.contains("disk is full", ignoreCase = true)
    return if (isDiskFull) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN
}

private val SQLITE_FULL_NAME = Regex("""\bSQLITE_FULL\b""")
private val SQLITE_FULL_CODE = Regex("""\bError code: 13\b""")
