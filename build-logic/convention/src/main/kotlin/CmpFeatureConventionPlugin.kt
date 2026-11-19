import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Feature presentation modules: CMP + Koin + Navigation + Lifecycle + core UI modules. */
class CmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.ratjatji.marky.convention.cmp.library")
            }

            dependencies {
                "commonMainImplementation"(project(":core:domain"))
                "commonMainImplementation"(project(":core:presentation"))
                "commonMainImplementation"(project(":core:designsystem"))

                "commonMainImplementation"(platform(libs.library("koin-bom")))
                "commonMainImplementation"(libs.library("koin-core"))
                "commonMainImplementation"(libs.library("koin-compose"))
                "commonMainImplementation"(libs.library("koin-compose-viewmodel"))

                "commonMainImplementation"(libs.library("jetbrains-lifecycle-viewmodel"))
                "commonMainImplementation"(libs.library("jetbrains-lifecycle-viewmodel-compose"))
                "commonMainImplementation"(libs.library("jetbrains-lifecycle-viewmodel-savedstate"))
                "commonMainImplementation"(libs.library("jetbrains-lifecycle-runtime-compose"))
                "commonMainImplementation"(libs.library("jetbrains-savedstate"))
                "commonMainImplementation"(libs.library("jetbrains-navigation-compose"))
            }
        }
    }
}
