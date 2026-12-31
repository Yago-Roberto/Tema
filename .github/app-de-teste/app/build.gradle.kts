plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "teste.app"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { applicationId = "teste.app"; minSdk = 31; targetSdk = 37 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
}
dependencies {
    implementation(project(":tema-ui"))
    implementation("androidx.activity:activity-compose:1.13.1")
}
