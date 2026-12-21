import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val localProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) localProps.load(localPropsFile.inputStream())

android {
    namespace = "com.pegasusinvesment.configurador"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pegasusinvesment.configurador"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../empresa-setup.jks")
            storePassword = (localProps["STORE_PASSWORD"] as? String) ?: System.getenv("STORE_PASSWORD") ?: ""
            keyAlias    = (localProps["KEY_ALIAS"]      as? String) ?: System.getenv("KEY_ALIAS")      ?: ""
            keyPassword = (localProps["KEY_PASSWORD"]   as? String) ?: System.getenv("KEY_PASSWORD")   ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.jakewharton.timber:timber:4.7.1")
}
