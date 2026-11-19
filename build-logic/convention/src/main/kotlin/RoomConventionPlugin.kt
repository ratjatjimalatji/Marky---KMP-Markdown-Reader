import androidx.room.gradle.RoomExtension
import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Room KMP + KSP for Android and both iOS targets. Apply on top of kmp.library. */
class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.devtools.ksp")
                apply("androidx.room")
            }

            extensions.configure<RoomExtension> {
                schemaDirectory("$projectDir/schemas")
            }

            dependencies {
                "commonMainApi"(libs.library("androidx-room-runtime"))
                "commonMainApi"(libs.library("androidx-sqlite-bundled"))
                "kspAndroid"(libs.library("androidx-room-compiler"))
                "kspIosArm64"(libs.library("androidx-room-compiler"))
                "kspIosSimulatorArm64"(libs.library("androidx-room-compiler"))
            }
        }
    }
}
