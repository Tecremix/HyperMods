plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.custom.hypermods"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.custom.hypermods"
        minSdk = 34
        targetSdk = 35
        versionCode = 1
        versionName = "4.0-TecRemix"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("top.canyie.pine:core:0.3.0")
}
android.lint {
    checkReleaseBuilds = false
    abortOnError = false
}

val smaliTool by configurations.creating
dependencies {
    smaliTool("com.android.tools.smali:smali:3.0.9")
    smaliTool("com.android.tools.smali:smali-baksmali:3.0.9")
}
tasks.register<Copy>("copySmali") {
    from(smaliTool)
    into("${rootProject.projectDir}/smali_libs")
}
