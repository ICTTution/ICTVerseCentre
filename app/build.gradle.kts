plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
// Config lookup: environment variable first, then Gradle property (~/.gradle/gradle.properties).
fun config(name: String) = System.getenv(name) ?: project.findProperty(name) as String?
android {
    namespace = "com.ictverse.lab"
    compileSdk = 35
    defaultConfig { applicationId = "com.ictverse.lab"; minSdk = 26; targetSdk = 35; versionCode = config("VERSION_CODE")?.toInt() ?: 1; versionName = config("VERSION_NAME") ?: "1.0" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    signingConfigs {
        create("release") {
            storeFile = file(config("RELEASE_STORE_FILE")!!)
            storePassword = config("RELEASE_PASSWORD")
            keyAlias = "ictverse"
            keyPassword = config("RELEASE_PASSWORD")
        }
    }
    buildTypes { release { signingConfig = signingConfigs.getByName("release") } }
    flavorDimensions += "role"
    productFlavors {
        create("student") {
            dimension = "role"
            manifestPlaceholders["label"] = "ICTVerse"
            buildConfigField("String", "ADMIN_KEY", "\"${config("ADMIN_PUBLIC_KEY") ?: ""}\"")
        }
        create("admin") {
            dimension = "role"; applicationIdSuffix = ".admin"; manifestPlaceholders["label"] = "ICTVerse Admin"
            buildConfigField("String", "ADMIN_PRIVATE_KEY", "\"${config("ADMIN_PRIVATE_KEY") ?: ""}\"")
        }
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
}
