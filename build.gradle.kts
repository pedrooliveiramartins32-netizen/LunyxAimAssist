plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.lunyx.aimassist"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.lunyx.aimassist"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation("com.google.mlkit:object-detection:17.0.2")
}
