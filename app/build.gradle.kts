plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// An empty endpoint keeps the public build completely disconnected from ride sync.
val rideSyncHost = providers.gradleProperty("digitalTachoSyncBaseUrl").orElse("").get().trim()
require(rideSyncHost.isEmpty() || rideSyncHost.matches(Regex("https://[A-Za-z0-9.-]+(?::[0-9]{1,5})?/?"))) {
    "digitalTachoSyncBaseUrl must be an HTTPS origin without credentials or path"
}
val rideSyncBaseUrl = if (rideSyncHost.isEmpty()) "" else rideSyncHost.trimEnd('/') + "/"

android {
    namespace = "de.nest84.digitaltacho"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "de.nest84.digitaltacho"
        minSdk = 26
        targetSdk = 36
        versionCode = 13
        versionName = "0.4.9-oss-preview"
        buildConfigField("String", "RIDE_SYNC_BASE_URL", "\"$rideSyncBaseUrl\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.google.android.gms:play-services-location:21.2.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
