package com.ratjatji.marky.core.domain.util

/** Errors shared by data sources. Marky is fully offline, so only local (disk/DB) errors exist. */
sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        UNKNOWN,
    }
}
