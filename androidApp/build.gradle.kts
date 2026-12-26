plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "id.padel.android"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "id.padel.android"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("padel-release.jks")
            storePassword = System.getenv("PADEL_STORE_PASSWORD") ?: "padelrelease2026"
            keyAlias = "padel"
            keyPassword = System.getenv("PADEL_KEY_PASSWORD") ?: "padelrelease2026"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
    // AAR pemain 3D (API 31+); fallback web otomatis di bawah itu
    implementation(files("libs/exercise-player.aar"))
    implementation(compose.material3)
    implementation(compose.foundation)
    implementation(compose.runtime)
}
