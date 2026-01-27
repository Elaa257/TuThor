import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    kotlin("plugin.serialization") version "2.0.21"
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
            implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation("io.ktor:ktor-client-websockets:2.3.0")

            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

            implementation("io.ktor:ktor-client-core:2.3.0")
            implementation("io.ktor:ktor-client-cio:2.3.0")
            implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
            implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
            implementation("io.ktor:ktor-client-auth:2.3.0")

            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

            val paging_version = "3.3.6"

            implementation("androidx.paging:paging-runtime:$paging_version")

            //testImplementation("androidx.paging:paging-common:$paging_version")

            implementation("androidx.paging:paging-rxjava2:$paging_version")

            implementation("androidx.paging:paging-rxjava3:$paging_version")

            implementation("androidx.paging:paging-guava:$paging_version")

            implementation("androidx.paging:paging-compose:3.4.0-beta01")

            implementation("androidx.datastore:datastore-preferences:1.1.0")

            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
        }
    }
}

android {
    namespace = "de.thm.mni.tuthor.shared"
    compileSdkVersion(libs.versions.android.compileSdk.get().toInt())
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
