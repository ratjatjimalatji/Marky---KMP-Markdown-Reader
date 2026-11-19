plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(libs.androidx.sqlite)
            implementation(libs.androidx.datastore.preferences.core)
        }
    }
}
