import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.sqldelight)
}

// signing credentials are kept out of version control (see android-app/.gitignore)
val keystoreProperties = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

android {
    namespace = "com.hungngo.hannomdicts"
    compileSdk = 35

    signingConfigs {
        create("release") {
            keystoreProperties.getProperty("storeFile")?.let { storeFile = rootProject.file(it) }
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }

    defaultConfig {
        applicationId = "com.hungngo.hannomdicts"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // The ML Kit digital-ink model ships native libraries for four ABIs. Real devices
        // overwhelmingly use these two; dropping x86/emulator libs saves ~20 MB per APK.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }

        // Compress assets — disable for core_dict.db so it can be memory-mapped
        aaptOptions {
            noCompress("db")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    // KSP/Hilt needs SQLDelight's generated sources at symbol-processing time.
    // Register them per variant (not in `main`, which would leak debug sources
    // into the release compilation and cause duplicate declarations).
    sourceSets {
        named("debug") {
            java.srcDirs(
                "build/generated/sqldelight/code/DictDatabase/debug",
                "build/generated/sqldelight/code/UserDatabase/debug",
            )
        }
        named("release") {
            java.srcDirs(
                "build/generated/sqldelight/code/DictDatabase/release",
                "build/generated/sqldelight/code/UserDatabase/release",
            )
        }
    }

    // Explicit dependency for KSP on SQLDelight generated sources
    tasks.matching { it.name.startsWith("ksp") }.configureEach {
        dependsOn(tasks.matching { it.name.startsWith("generate") && it.name.contains("DatabaseInterface") })
    }

    // Needed for Hilt
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

sqldelight {
    databases {
        // Dictionary DB (read-only, opened from assets)
        create("DictDatabase") {
            packageName.set("com.hungngo.hannomdicts.data.db.dict")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.0.2")
            srcDirs.setFrom(file("src/main/sqldelight/dict"))
            verifyMigrations.set(false)
        }
        // User data DB (read/write, in filesDir/no_backup)
        create("UserDatabase") {
            packageName.set("com.hungngo.hannomdicts.data.db.user")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.0.2")
            srcDirs.setFrom(file("src/main/sqldelight/user"))
            verifyMigrations.set(false)
        }
    }
}

dependencies {
    // Kotlin
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.core)

    // Compose BOM — all Compose versions locked here
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    debugImplementation(libs.compose.ui.tooling)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // SQLDelight
    implementation(libs.sqldelight.android)
    implementation(libs.sqldelight.coroutines)
    // Bundled SQLite with FTS5 — required because platform SQLite on many
    // Android 10-13 devices is compiled without the FTS5 extension.
    implementation(libs.sqlite.android)

    // DataStore
    implementation(libs.datastore.preferences)

    // ML Kit — Handwriting Recognition
    implementation(libs.mlkit.digital.ink)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    androidTestImplementation(libs.junit.android)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
