plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.kotak.loveconnect"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.kotak.loveconnect"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("${rootDir}/release.keystore")
            storePassword = System.getenv("RELEASE_STORE_PASSWORD") ?: "loveconnect123"
            keyAlias = System.getenv("RELEASE_KEY_ALIAS") ?: "loveconnect"
            keyPassword = System.getenv("RELEASE_KEY_PASSWORD
