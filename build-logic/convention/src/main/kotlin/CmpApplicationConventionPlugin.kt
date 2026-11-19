import com.ratjatji.marky.convention.configureKotlinMultiplatform
import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * The shared `:composeApp` module: a KMP *library* (Gradle 9 forbids the Android application
 * plugin in KMP modules) that holds the root UI, navigation and DI wiring, and produces the
 * static `ComposeApp` framework consumed by the Xcode project.
 */
class CmpApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            configureKotlinMultiplatform(
                iosFrameworkName = "ComposeApp",
                isStaticFramework = true,
            )
            configureComposeResources()

            dependencies {
                "commonMainImplementation"(libs.library("compose-runtime"))
                "commonMainImplementation"(libs.library("compose-foundation"))
                "commonMainImplementation"(libs.library("compose-ui"))
                "commonMainImplementation"(libs.library("compose-material3"))
                "commonMainImplementation"(libs.library("compose-components-resources"))
                "commonMainImplementation"(libs.library("compose-uiToolingPreview"))
                "commonMainImplementation"(libs.library("kotlinx-serialization-json"))
                "commonMainImplementation"(libs.library("kotlinx-coroutines-core"))

                "androidMainImplementation"(libs.library("compose-uiTooling"))

                "commonTestImplementation"(libs.library("kotlin-test"))
                "commonTestImplementation"(libs.library("assertk"))
                "commonTestImplementation"(libs.library("turbine"))
                "commonTestImplementation"(libs.library("kotlinx-coroutines-test"))
            }
        }
    }
}
