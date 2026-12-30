plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingStoreFile = System.getenv("DELTRASH_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }?.let { file(it) }
val signingStorePassword = System.getenv("DELTRASH_STORE_PASSWORD")
val signingKeyAlias = System.getenv("DELTRASH_KEY_ALIAS")
val signingKeyPassword = System.getenv("DELTRASH_KEY_PASSWORD")

android {
    namespace = "com.example.deltrash"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "io.github.kibgamer03.deltrash"
        minSdk = 26
        targetSdk = 35
        versionCode = 1012
        versionName = "1.12"
    }

    signingConfigs {
        create("release") {
            if (signingStoreFile != null) {
                storeFile = signingStoreFile
                storePassword = signingStorePassword
                keyAlias = signingKeyAlias
                keyPassword = signingKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (signingStoreFile != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures {
        compose = true
        aidl = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
