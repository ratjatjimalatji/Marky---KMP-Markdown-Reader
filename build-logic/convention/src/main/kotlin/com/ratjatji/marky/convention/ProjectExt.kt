package com.ratjatji.marky.convention

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

private const val CATALOG_FILE = "gradle/libs.versions.toml"

val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * Looks up a library alias in the version catalog.
 *
 * @throws GradleException if the alias is not declared, naming the alias and the catalog file
 *   instead of surfacing a bare `NoSuchElementException`.
 */
internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow {
        GradleException("Library alias '$alias' is not declared in [libraries] of $CATALOG_FILE.")
    }

/**
 * Looks up a version alias and parses it as an integer (SDK levels, version code).
 *
 * @throws GradleException if the alias is missing or its value is not an integer.
 */
internal fun VersionCatalog.versionInt(alias: String): Int {
    val value = versionString(alias)
    return value.toIntOrNull()
        ?: throw GradleException("Version alias '$alias' in $CATALOG_FILE must be an integer, but was '$value'.")
}

/**
 * Looks up a version alias in the version catalog.
 *
 * @throws GradleException if the alias is not declared in `[versions]`.
 */
internal fun VersionCatalog.versionString(alias: String): String =
    findVersion(alias).orElseThrow {
        GradleException("Version alias '$alias' is not declared in [versions] of $CATALOG_FILE.")
    }.requiredVersion
