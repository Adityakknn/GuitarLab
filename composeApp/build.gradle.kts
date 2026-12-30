plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.compiler)
}

kotlin {
    androidTarget {
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
        }
        androidMain.dependencies {
            implementation(libs.activity)
            dependencies.constraints {
                add("androidMainImplementation", libs.lifecycle)
                add("androidMainImplementation", libs.profileinstaller)
            }
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}

android {
    namespace = "com.guitarlab.app"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    compileSdk = 35
    defaultConfig {
        applicationId = "com.guitarlab.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
