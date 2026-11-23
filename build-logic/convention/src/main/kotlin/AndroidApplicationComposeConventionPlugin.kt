import com.android.build.api.dsl.ApplicationExtension
import com.ratjatji.marky.convention.library
import com.ratjatji.marky.convention.libs
import com.ratjatji.marky.convention.versionInt
import com.ratjatji.marky.convention.versionString
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByName
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/** The thin `:androidApp` shell (pure Android application + Compose). */
class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            extensions.configure<ApplicationExtension> {
                namespace = libs.versionString("projectApplicationId")
                compileSdk = libs.versionInt("projectCompileSdkVersion")

                defaultConfig {
                    applicationId = libs.versionString("projectApplicationId")
                    minSdk = libs.versionInt("projectMinSdkVersion")
                    targetSdk = libs.versionInt("projectTargetSdkVersion")
                    versionCode = libs.versionInt("projectVersionCode")
                    versionName = libs.versionString("projectVersionName")
                }
                packaging {
                    resources {
                        excludes += "/META-INF/{AL2.0,LGPL2.1}"
                    }
                }
                buildTypes {
                    getByName("release") {
                        isMinifyEnabled = false
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
                buildFeatures {
                    compose = true
                }
            }

            tasks.withType<KotlinJvmCompile>().configureEach {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }

            dependencies {
                "implementation"(libs.library("compose-uiToolingPreview"))
                "debugImplementation"(libs.library("compose-uiTooling"))
            }
        }
    }
}
