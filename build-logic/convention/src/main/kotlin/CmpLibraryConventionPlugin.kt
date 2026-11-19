import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import com.ratjatji.marky.convention.pathToPackageName
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/** KMP library + Compose Multiplatform. */
class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.ratjatji.marky.convention.kmp.library")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.compose")
            }

            configureComposeResources()

            dependencies {
                "commonMainImplementation"(libs.library("compose-runtime"))
                "commonMainImplementation"(libs.library("compose-foundation"))
                "commonMainImplementation"(libs.library("compose-ui"))
                "commonMainImplementation"(libs.library("compose-material3"))
                "commonMainImplementation"(libs.library("compose-components-resources"))
                "commonMainImplementation"(libs.library("compose-uiToolingPreview"))

                // Android previews: KMP modules have no build types, so debugImplementation
                // is unavailable — androidMainImplementation is the only way to get tooling.
                "androidMainImplementation"(libs.library("compose-uiTooling"))
            }
        }
    }
}

/** Generated `Res` class lives at `<module package>.generated.resources`. */
internal fun Project.configureComposeResources() {
    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            packageOfResClass = "${pathToPackageName()}.generated.resources"
        }
    }
}
