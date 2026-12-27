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
        // 35: Google Play Protect блокирует приложения, у которых targetSdk ниже уровня Android на устройстве больше чем на 2.
        // Файлы с флешки на Android 11+ открываются ещё и через системный выбор файлов (см. FilePick).
        targetSdk = 35
        versionCode = 5
        versionName = "v1.4"
        // armeabi-v7a — приставки; arm64-v8a — телефоны и новые приставки
        ndk { abiFilters += listOf("armeabi-v7a", "arm64-v8a") }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // приложение ставится на свою приставку, не в магазин.
            // Ключ не менять: обновление ставится поверх v1.0/v1.1 и сохраняет данные только с той же подписью.
            signingConfig = signingConfigs.getByName("debug")
            // бета для проверки на своей приставке: ставится поверх основной (данные сохраняются), имя «… beta»
            if (providers.gradleProperty("beta").isPresent) { versionNameSuffix = "-beta"; resValue("string", "app_name", "Episode IPTV 1.4 beta") }
        }
        // пробная сборка: свой идентификатор и название, ставится рядом с основной программой и не трогает её данные
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".test"
            versionNameSuffix = "-beta"
            matchingFallbacks += "release"
            resValue("string", "app_name", "Episode IPTV 1.4 beta")
        }
    }
    // v1 — основная; v1c — то же самое плюс камера видеонаблюдения
    flavorDimensions += "kind"
    productFlavors {
        // Название для пользователя меняется, идентификатор пакета — нет (иначе обновление не встанет поверх старой версии).
        create("v1") { dimension = "kind"; resValue("string", "app_name", "Episode IPTV") }
        create("v1c") { dimension = "kind"; applicationIdSuffix = ".cam"; resValue("string", "app_name", "Episode IPTV") }
    }
    buildFeatures { compose = true; buildConfig = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    lint { checkReleaseBuilds = false }
    // Библиотеки VLC в APK сжаты: файл для скачивания почти вдвое меньше. Android распаковывает только библиотеки своей архитектуры при установке.
    packaging { jniLibs { useLegacyPackaging = true } }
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
