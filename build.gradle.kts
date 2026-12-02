import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.4.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
    id("org.jetbrains.compose") version "1.11.1"
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.xerial:sqlite-jdbc:3.46.1.3")
}

compose.desktop {
    application {
        mainClass = "dev.neopoint.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "NeoPoint"
            packageVersion = "1.0.0"

            modules("java.sql", "jdk.unsupported")
        }
    }
}
