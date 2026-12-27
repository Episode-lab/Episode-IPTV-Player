import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.13.0"
}

val appVersion = "1.4.0"
// TEST=1 — test build: own id, name and data folder; does not touch the main app.
val test = providers.environmentVariable("TEST").orNull == "1"

group = "dev.tv.app"
version = appVersion

kotlin { jvmToolchain(17) }

// Code shared with the Android app, copied as is from app/src/main/java.
val shared = listOf(
    "dev/tv/app/data/Models.kt",
    "dev/tv/app/data/M3u.kt",
    "dev/tv/app/data/Links.kt",
    "dev/tv/app/data/Catchup.kt",
    "dev/tv/app/data/Update.kt",
    "dev/tv/app/ui/L.kt",
    "dev/tv/app/ui/Kit.kt",
    "dev/tv/app/ui/Home.kt",
    "dev/tv/app/ui/Guide.kt",
    "dev/tv/app/ui/Player.kt",
    "dev/tv/app/remote/RemoteServer.kt",
    "dev/tv/app/remote/RemoteBridge.kt",
    "dev/tv/app/ui/RemoteUi.kt",
)
val sharedSrc = tasks.register<Sync>("sharedSources") {
    from("../app/src/main/java") { include(shared) }
    into(layout.buildDirectory.dir("shared/kotlin"))
}
val buildInfo = tasks.register("buildInfo") {
    val out = layout.buildDirectory.dir("generated/buildinfo")
    val v = appVersion; val t = test
    inputs.property("v", v); inputs.property("t", t)
    outputs.dir(out)
    doLast {
        val f = out.get().file("dev/tv/app/BuildInfo.kt").asFile
        f.parentFile.mkdirs()
        f.writeText("package dev.tv.app\n\nobject BuildInfo {\n    const val VERSION = \"v${v.removeSuffix(".0")}\"\n    const val TEST = $t\n}\n")
    }
}
sourceSets.main {
    kotlin.srcDir(sharedSrc)
    kotlin.srcDir(buildInfo)
    resources.srcDir("../app/src/main/res/font")
    resources.srcDir("../app/src/main/resources")
}

val target = (findProperty("target") as String?) ?: "current"

dependencies {
    when (target) {
        "linux" -> implementation(compose.desktop.linux_x64)
        "windows" -> implementation(compose.desktop.windows_x64)
        else -> implementation(compose.desktop.currentOs)
    }
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation("uk.co.caprica:vlcj:4.12.1")
    implementation("org.json:json:20250517")
    implementation("com.google.zxing:core:3.5.3")
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
}

compose.desktop {
    application {
        mainClass = "dev.tv.app.desktop.MainKt"
        jvmArgs += listOf("-Xmx512m")
        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-rules.pro"))
            obfuscate.set(false)
        }
        nativeDistributions {
            modules("java.sql", "java.xml", "java.naming", "jdk.unsupported")
            // packaging/resources/windows/vlc: VLC for the Windows installer; filled at build time, not kept in git
            appResourcesRootDir.set(project.layout.projectDirectory.dir("packaging/resources"))
            targetFormats(TargetFormat.Deb, TargetFormat.Msi)
            // Linux packages are lower case; on Windows the name is shown in Start and in Apps
            val onWindows = target == "windows" || (target == "current" && System.getProperty("os.name").startsWith("Windows"))
            packageName = when { onWindows && test -> "Episode IPTV test"; onWindows -> "Episode IPTV"; test -> "episode-iptv-test"; else -> "episode-iptv" }
            packageVersion = appVersion
            vendor = "Episode Lab"
            description = "Episode IPTV"
            linux {
                appCategory = "AudioVideo"; debMaintainer = "370634488+Episode-lab@users.noreply.github.com"; shortcut = true
                menuGroup = "AudioVideo"; iconFile.set(project.file("src/main/resources/icon.png"))
            }
            windows {
                menuGroup = "Episode Lab"; shortcut = true; menu = true; dirChooser = true
                iconFile.set(project.file("packaging/icon.ico"))
                upgradeUuid = if (test) "6f1f6d55-3c4e-4c58-9a0e-7a1f7b0c2e11" else "0c7c2a5e-8f2b-4d0f-b1a7-5f6e4b9d3a20"
            }
        }
    }
}

// jpackage cannot add package dependencies or a display name: repack the .deb with VLC as a dependency,
// the menu name "Episode IPTV" and the window class, so the dock groups the window with its icon.
val fixDeb = tasks.register("fixDeb") {
    val dir = layout.buildDirectory.dir("compose/binaries")
    val name = if (test) "Episode IPTV test" else "Episode IPTV"
    doLast {
        dir.get().asFile.walk().filter { it.extension == "deb" && !it.name.endsWith(".fixed.deb") }.forEach { deb ->
            val root = File(temporaryDir, "root").apply { deleteRecursively() }
            fun run(vararg c: String) { val p = ProcessBuilder(*c).inheritIO().start(); check(p.waitFor() == 0) { c.joinToString(" ") } }
            run("dpkg-deb", "-R", deb.path, root.path)
            val control = File(root, "DEBIAN/control")
            control.writeText(control.readText().replace(Regex("(?m)^(Depends: .*)$"), "$1, libvlc5, vlc-plugin-base, ffmpeg"))
            root.walk().filter { it.isFile && it.extension == "desktop" }.forEach { d ->
                d.writeText(d.readText().replace(Regex("(?m)^Name=.*$"), "Name=$name")
                    .let { if ("StartupWMClass=" in it) it else it.trimEnd() + "\nStartupWMClass=dev-tv-app-desktop-MainKt\n" })
            }
            run("dpkg-deb", "--root-owner-group", "--build", root.path, deb.path)
            root.deleteRecursively()
        }
    }
}
tasks.matching { it.name == "packageDeb" || it.name == "packageReleaseDeb" }.configureEach { finalizedBy(fixDeb) }
