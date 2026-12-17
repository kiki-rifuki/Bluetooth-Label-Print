plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseKeystore = System.getenv("RELEASE_KEYSTORE")
    ?.let { file(it) }
    ?.takeIf { it.isFile && it.length() > 0 }

val githubDescription = providers.gradleProperty("githubDescription").orNull
    ?.takeIf { it.isNotBlank() }
    ?: "Dibikin pas lagi gabut gabutnya, print resi cuman kok gabisa batch + gabisa batch crop, nah aplikasi ini jadi deh"

val preReleaseNumber = providers.gradleProperty("preReleaseNumber").orNull
    ?.trim()
    .orEmpty()

fun quoted(value: String): String = "\"" + value
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\r", "")
    .replace("\n", "\\n") + "\""

android {
    namespace = "com.labelprint.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.labelprint.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "GITHUB_DESCRIPTION", quoted(githubDescription))
        buildConfigField("String", "PRE_RELEASE_NUMBER", quoted(preReleaseNumber))
        buildConfigField(
            "String",
            "GITHUB_REPO_URL",
            "\"https://github.com/kiki-rifuki/Bluetooth-Label-Print\"",
        )
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = releaseKeystore
                storeType = "PKCS12"
                storePassword = System.getenv("RELEASE_STORE_PASSWORD")
                keyAlias = "labelprint"
                keyPassword = System.getenv("RELEASE_STORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // shortcut: fallback ke debug key kalau secret CI tidak ada (PR dari fork), isi KEYSTORE_BASE64 dan KEYSTORE_PASSWORD untuk rilis asli
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.compose.material3:material3:1.5.0-alpha18")
    implementation("androidx.compose.ui:ui:1.11.0-beta02")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")

    testImplementation("junit:junit:4.13.2")
}
