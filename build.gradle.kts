plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.projectaura.assistant"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.projectaura.assistant"
        minSdk = 23
        targetSdk = 30
        versionCode = 2
        versionName = "0.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
