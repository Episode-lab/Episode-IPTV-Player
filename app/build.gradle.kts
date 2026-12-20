plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.tv.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.tv.app"
        minSdk = 24
        // 29: на Android 11 приложение может читать .m3u с флешки и из «Загрузок» обычным разрешением
        targetSdk = 29
        versionCode = 2
        versionName = "v1.1"
        ndk { abiFilters += listOf("armeabi-v7a") }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // приложение ставится на свою приставку, не в магазин
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    // v1 — основная; v1c — то же самое плюс камера видеонаблюдения
    flavorDimensions += "kind"
    productFlavors {
        create("v1") { dimension = "kind"; resValue("string", "app_name", "ETV") }
        create("v1c") { dimension = "kind"; applicationIdSuffix = ".cam"; versionName = "v1.1c"; resValue("string", "app_name", "ETV cam") }
    }
    buildFeatures { compose = true; buildConfig = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    lint { checkReleaseBuilds = false }
}

dependencies {
    val media3 = "1.5.0"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-exoplayer-dash:$media3")
    implementation("androidx.media3:media3-exoplayer-smoothstreaming:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    implementation("org.jellyfin.media3:media3-ffmpeg-decoder:$media3+1")
    implementation("org.videolan.android:libvlc-all:3.6.5")

    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.google.zxing:core:3.5.3")

    testImplementation("junit:junit:4.13.2")
}
