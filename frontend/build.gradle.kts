plugins {
    kotlin("multiplatform") version "1.9.20"
}

kotlin {
    js(IR) {
        browser {
            commonWebpackConfig {}
        }
        binaries.executable()
    }

    sourceSets {
        val jsMain by getting {
            kotlin.srcDir("src/main/kotlin")
            resources.srcDir("src/main/resources")
            dependencies {
                implementation(project(":shared"))
                implementation("org.jetbrains.kotlin-wrappers:kotlin-react:18.2.0-pre.470")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-react-dom:18.2.0-pre.470")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-emotion:11.10.5-pre.470")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
                // Firebase JS SDK from NPM
                implementation(npm("firebase", "9.23.0"))
            }
        }
    }
}
