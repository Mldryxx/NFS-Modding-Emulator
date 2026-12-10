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
        versionCode = 2
        versionName = "0.2.0"
    }

}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
