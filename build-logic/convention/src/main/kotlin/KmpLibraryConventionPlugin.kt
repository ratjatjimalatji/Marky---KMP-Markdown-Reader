import com.ratjatji.marky.convention.configureKotlinMultiplatform
import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Base plugin for every KMP module without Compose. */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            configureKotlinMultiplatform()

            dependencies {
                "commonMainImplementation"(libs.library("kotlinx-serialization-json"))
                "commonMainImplementation"(libs.library("kotlinx-coroutines-core"))

                "commonTestImplementation"(libs.library("kotlin-test"))
                "commonTestImplementation"(libs.library("assertk"))
                "commonTestImplementation"(libs.library("turbine"))
                "commonTestImplementation"(libs.library("kotlinx-coroutines-test"))
            }
        }
    }
}
