plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release signing (spec §9). The keystore and its passwords live outside the repo, in
// ~/.gradle/gradle.properties. Debug builds, tests and lint don't need them.
val signingKeys = listOf("PJ_KEYSTORE", "PJ_KEYSTORE_PASSWORD", "PJ_KEY_ALIAS", "PJ_KEY_PASSWORD")
val signing = signingKeys.associateWith { providers.gradleProperty(it).orNull }
val missingSigningKeys = signing.filterValues { it.isNullOrBlank() }.keys.toList()

android {
    namespace = "dev.practicejournal"
    // compileSdk only sets which APIs the code can call. Current AndroidX needs 37.1+.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "dev.practicejournal"
        minSdk = 33
        targetSdk = 36

        // versionCode = MAJOR×10000 + MINOR×100 + PATCH. It must always go up.
        versionCode = 201
        versionName = "0.2.1"

        // The Redmi is arm64 (spec §5).
        ndk { abiFilters += "arm64-v8a" }
    }

    // Keep only Mandarin in library resources, to keep the APK small.
    // Add a language here when its values-<lang>/ folder is added.
    androidResources { localeFilters += listOf("zh-rCN") }

    signingConfigs {
        create("release") {
            if (missingSigningKeys.isEmpty()) {
                storeFile = file(signing.getValue("PJ_KEYSTORE")!!)
                storePassword = signing.getValue("PJ_KEYSTORE_PASSWORD")
                keyAlias = signing.getValue("PJ_KEY_ALIAS")
                keyPassword = signing.getValue("PJ_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    lint {
        // Every key in values/ must exist in every values-<lang>/, and no more (spec §8).
        error += listOf("MissingTranslation", "ExtraTranslation")
        abortOnError = true
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(project(":core"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.navigation.compose)
    debugImplementation(libs.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}

// Without the keys, AGP stops with "Keystore file not set". Say which keys are missing
// and where they go instead.
tasks.matching { it.name == "validateSigningRelease" }.configureEach {
    val missing = missingSigningKeys
    doFirst {
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Release signing isn't set up. Add ${missing.joinToString()} to " +
                    "~/.gradle/gradle.properties (see README, Build).",
            )
        }
    }
}
