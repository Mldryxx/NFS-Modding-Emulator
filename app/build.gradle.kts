plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.nfsmodding.emulator"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.nfsmodding.emulator"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }

}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
