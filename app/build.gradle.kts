plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.facecheck.offline"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.facecheck.offline"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    // Bundled model: included in the APK; no first-run model download.
    implementation("com.google.mlkit:face-detection:16.1.7")
}
