plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.cyberos.launcher.settings"
    compileSdk = 36

    defaultConfig {
        minSdk = 29
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(project(":launcher-core"))
    api(project(":launcher-themes"))
    api(project(":launcher-fonts"))
    api(project(":launcher-icons"))
    api(project(":launcher-wallpapers"))
    api(project(":launcher-widgets"))
    api(project(":launcher-gestures"))
    api(project(":launcher-backup"))
    api(libs.androidx.activity.compose)
    api(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
}
