package com.ratjatji.marky.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Shared KMP setup for every library module: Android (KMP library target) + iOS
 * (arm64 device, arm64 simulator). Phones only — no desktop/web targets.
 *
 * @param iosFrameworkName base name of the iOS framework; defaults to one derived from the module path.
 * @param isStaticFramework whether the iOS framework is static (only the app entry module needs it).
 */
internal fun Project.configureKotlinMultiplatform(
    iosFrameworkName: String = pathToFrameworkName(),
    isStaticFramework: Boolean = false,
) {
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            compileSdk = libs.versionInt("projectCompileSdkVersion")
            minSdk = libs.versionInt("projectMinSdkVersion")
            namespace = pathToPackageName()
            androidResources {
                enable = true
            }
            // Host (JVM) tests: commonTest + androidHostTest → testAndroidHostTest.
            // No device tests: unit tests only (see AGENTS.md §6).
            withHostTest {
                isIncludeAndroidResources = true
            }
        }

        listOf(
            iosArm64(),
            iosSimulatorArm64(),
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = iosFrameworkName
                isStatic = isStaticFramework
            }
        }

        applyDefaultHierarchyTemplate()

        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
            optIn.add("kotlin.RequiresOptIn")
            optIn.add("kotlin.time.ExperimentalTime")
        }
    }

    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    tasks.withType<Test>().configureEach {
        filter {
            isFailOnNoMatchingTests = false
        }
    }
}
