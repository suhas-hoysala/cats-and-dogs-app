plugins {
    kotlin("multiplatform") version "1.9.20"
}

kotlin {
    jvm()
    js(IR) {
        browser {
            commonWebpackConfig {}
        }
        binaries.executable()
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
            }
        }
        val commonTest by getting
        val jvmMain by getting
        val jsMain by getting
    }
}
