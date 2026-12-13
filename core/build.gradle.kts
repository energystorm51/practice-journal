plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "dev.practicejournal.core"
    // compileSdk only sets which APIs the code can call. Current AndroidX needs 37.1+.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig { minSdk = 33 }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint { abortOnError = true }

    // Robolectric runs repository tests against a real in-memory Room database (spec §8).
    testOptions { unitTests.isIncludeAndroidResources = true }

    // Migration tests read the exported schemas as test assets.
    sourceSets { getByName("test").assets.directories.add("$projectDir/schemas") }
}

// Room writes each schema version here, for migration tests (never lose data).
room { schemaDirectory("$projectDir/schemas") }

dependencies {
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.room.testing)
}
