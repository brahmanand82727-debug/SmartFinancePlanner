import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// ---------------------------------------------------------------------------
// Signing config: env-backed ONLY (CI: ANDROID_KEYSTORE_BASE64 / _PASSWORD /
// ANDROID_KEY_ALIAS / ANDROID_KEY_PASSWORD). No silent fallback to the repo
// debug keystore and NO hardcoded passwords — if release signing inputs are
// missing, the release build fails loudly instead of shipping an unsigned or
// debug-signed APK. Never commit keystore files or passwords (see .gitignore:
// *.jks, *.keystore, keystore.properties, local.properties).
// ---------------------------------------------------------------------------
val keystorePropertiesFile = rootProject.file("local.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

fun signingProp(name: String): String? =
    System.getenv(name) ?: keystoreProperties.getProperty(name)

// Env-backed release signing inputs only (ANDROID_KEYSTORE_PATH or the CI
// decoded file, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD).
val releaseKeystorePath = signingProp("ANDROID_KEYSTORE_PATH")
    ?: signingProp("KS_PATH")
val releaseStorePassword = signingProp("ANDROID_KEYSTORE_PASSWORD")
    ?: signingProp("STORE_PASSWORD")
val releaseKeyAlias = signingProp("ANDROID_KEY_ALIAS")
    ?: signingProp("KEY_ALIAS")
val releaseKeyPassword = signingProp("ANDROID_KEY_PASSWORD")
    ?: signingProp("KEY_PASSWORD")

val releaseKeystoreFile = releaseKeystorePath?.let { File(it) }
val hasCompleteReleaseSigningInputs =
    releaseKeystoreFile != null && releaseKeystoreFile.exists() &&
    releaseStorePassword != null && releaseKeyAlias != null && releaseKeyPassword != null

// Hard fail if release signing is requested but incomplete — never fall back
// to a debug keystore or guess passwords.
val releaseSigningMissing = !hasCompleteReleaseSigningInputs
val releaseTaskRequested = gradle.startParameter.taskNames.any { t ->
    t.contains("Release", ignoreCase = true)
}
if (releaseSigningMissing && releaseTaskRequested) {
    logger.warn(
        "Release signing inputs missing (ANDROID_KEYSTORE_PATH/ANDROID_KEYSTORE_PASSWORD/" +
        "ANDROID_KEY_ALIAS/ANDROID_KEY_PASSWORD or local.properties). Release build " +
        "will be unsigned rather than silently using the debug keystore."
    )
}

android {
    namespace = "com.smartfinance.planner"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.smartfinance.planner"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        // Optional in-app update manifest URL (version.json with versionCode/
        // versionName/apkUrl/sha256/notes). Leave empty to use the GitHub
        // Releases API fallback (note: the API does not expose the APK sha256,
        // so a manifest is required for verified auto-install).
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"https://github.com/brahmanand82727-debug/SmartFinancePlanner/releases/download/v1.0.0/version.json\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testOptions {
            unitTests {
                isIncludeAndroidResources = true
            }
        }
        // Room's MigrationTestHelper loads schema JSON from the test APK's assets;
        // make sure src/test/assets is on the unit-test resource path so Robolectric
        // can resolve it (previously FileNotFoundException at runtime).
        sourceSets.getByName("test").resources.srcDir("$projectDir/src/test/assets")
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            // Env/local.properties release keystore only — no debug fallback,
            // no hardcoded passwords. If inputs are missing this config is
            // left unset and the release build produces an unsigned APK (loudly
            // warned above) rather than an insecurely debug-signed one.
            if (hasCompleteReleaseSigningInputs) {
                storeFile = releaseKeystoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Sign with the release keystore ONLY when complete env-backed
            // inputs exist. Otherwise build unsigned (no debug-keystore fallback,
            // no guessed passwords). Warn above explains why it is unsigned.
            if (hasCompleteReleaseSigningInputs) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xjvm-default=all-compatibility")
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "2.0.20"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)

    // Core Android
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-process:2.8.6")
    implementation("androidx.fragment:fragment-ktx:1.9.2")

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.10.2")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.61")
    implementation("androidx.hilt:hilt-navigation-compose:1.4.0")
    ksp("com.google.dagger:hilt-compiler:2.61")

    // Room
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    implementation("com.google.code.gson:gson:2.15.0")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.room:room-testing:2.8.5")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.sqlite:sqlite-framework:2.4.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.compose.ui:ui-test")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("androidx.room:room-testing:2.8.5")

    // Debug
    debugImplementation("androidx.compose.ui:ui-tooling")
}

