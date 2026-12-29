plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.custom.hypermods"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.custom.hypermods"
        minSdk = 34
        targetSdk = 36
        versionCode = 4
        versionName = "4.0-NativeHOS4"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging {
        jniLibs { useLegacyPackaging = true }
    }
}

dependencies {
    implementation("top.canyie.pine:core:0.3.0")
    implementation("top.canyie.pine:xposed:0.2.0")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation(platform("androidx.compose:compose-bom:2025.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("top.yukonga.miuix.kmp:miuix:0.3.4")
}

val smaliTool by configurations.creating
dependencies {
    smaliTool("com.android.tools.smali:smali:3.0.8")
    smaliTool("com.android.tools.smali:smali-baksmali:3.0.8")
}
tasks.register<Copy>("copySmaliJars") {
    from(smaliTool)
    into(layout.buildDirectory.dir("smali"))
}
