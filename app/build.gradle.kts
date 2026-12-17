plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.ictverse.lab"
    compileSdk = 35
    defaultConfig { applicationId = "com.ictverse.lab"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    flavorDimensions += "role"
    productFlavors {
        create("student") {
            dimension = "role"
            manifestPlaceholders["label"] = "ICTVerse"
            buildConfigField("String", "ADMIN_KEY", "\"${project.findProperty("ADMIN_PUBLIC_KEY") ?: ""}\"")
        }
        create("admin") { dimension = "role"; applicationIdSuffix = ".admin"; manifestPlaceholders["label"] = "ICTVerse Admin" }
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
}
