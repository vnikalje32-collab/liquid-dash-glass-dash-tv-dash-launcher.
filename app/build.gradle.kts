plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}
android {
    namespace = "com.liquidglass.tv"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.liquidglass.tv"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1-alpha"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
