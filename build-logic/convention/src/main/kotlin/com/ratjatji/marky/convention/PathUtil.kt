package com.ratjatji.marky.convention

import org.gradle.api.Project
import java.util.Locale

private const val BASE_PACKAGE = "com.ratjatji.marky"

/** `:core:domain` → `com.ratjatji.marky.core.domain` */
fun Project.pathToPackageName(): String {
    val relativePackageName = path
        .replace(':', '.')
        .replace('-', '_')
        .lowercase()
    return "$BASE_PACKAGE$relativePackageName"
}

/** `:feature:notes:data` → `FeatureNotesData` */
fun Project.pathToFrameworkName(): String {
    val parts = path.split(":", "-", "_", " ")
    return parts.joinToString("") { part ->
        part.replaceFirstChar { it.titlecase(Locale.ROOT) }
    }
}
