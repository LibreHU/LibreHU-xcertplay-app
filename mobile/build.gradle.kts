plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// LibreHU fork: LibreHU Apps updates when versionCode grows, and upstream's stays the same between two builds of the
// fork. versionCode = upstream's + number of commits: grows with every commit, upstream bumps included. providers.exec,
// not ProcessBuilder: the configuration cache is on.
// "-<branch>" at the end of versionName: the branch the APK was built from (GITHUB_REF_NAME in the CI).
val librehuBranch: String =
    System.getenv("GITHUB_REF_NAME")?.takeIf { it.isNotBlank() } ?: providers
        .exec {
            commandLine("git", "rev-parse", "--abbrev-ref", "HEAD")
            isIgnoreExitValue = true
        }.standardOutput.asText
        .get()
        .trim()
        .ifEmpty { "local" }

val librehuCommitCount: Int =
    providers
        .exec {
            commandLine("git", "rev-list", "--count", "HEAD")
            isIgnoreExitValue = true
        }.standardOutput.asText
        .get()
        .trim()
        .toIntOrNull() ?: 0

android {
    namespace = "com.shilapi.xcertplay"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        // LibreHU fork: its own package (installs beside xcertplay), signed with the LibreHU key.
        applicationId = "org.librehu.carplay"
        minSdk = 28
        targetSdk = 37
        versionCode = 1402 + librehuCommitCount
        versionName = "1.4.2-$librehuBranch"
        testInstrumentationRunner = "com.shilapi.xcertplay.CarPlayMediaServiceLifecycleTest"
    }

    // No signing key here: the CI signs the release APK with the LibreHU apps key 2026
    // (tools/ci/sign_apps_key_2026.sh, APK Signature Scheme v3). Debug builds use the Android debug key.

    buildTypes {
        debug {
        }
        release {
            // LibreHU: optimised by R8 (code and resources shrunk, without renaming: src/main/keepRules/librehu.keep).
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(project(":common"))
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.app.projected)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
