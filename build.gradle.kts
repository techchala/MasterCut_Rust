import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.dwp.mastercut"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.dwp.mastercut"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "0.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }
}

// ✅ AGP 9+ এ kotlinOptions এর বদলে টপ-লেভেল kotlin { compilerOptions }
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    // ✅ Compose BOM একবারই — androidTest-ও একই BOM ব্যবহার করবে
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // ✅ Media3 — version catalog থেকে (hardcoded নয়)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.transformer)
    implementation(libs.androidx.media3.effect)
    implementation(libs.androidx.media3.common)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ───────────────────────── Rust Integration ─────────────────────────
// Android Studio-র Build বাটন চাপলে cargo build স্বয়ংক্রিয়ভাবে চলে।

val cargoBuild by tasks.registering(Exec::class) {
    group = "rust"
    description = "Build Rust crate for all Android ABIs"

    workingDir = rootProject.file("rust")

    // cargo ndk দিয়ে সব ABI-র জন্য build
    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-t", "armeabi-v7a",
        "-t", "x86",
        "-t", "x86_64",
        "-o", "${rootProject.projectDir}/app/src/main/jniLibs",
        "build", "--release"
    )

    // Cargo দিয়ে environment setup
    environment("CARGO_HOME", "${System.getProperty("user.home")}/.cargo")
    environment("PATH", "${System.getProperty("user.home")}/.cargo/bin:" + System.getenv("PATH"))
    environment("ANDROID_HOME", "${System.getProperty("user.home")}/Android/Sdk")
    environment("ANDROID_NDK_HOME", "${System.getProperty("user.home")}/Android/Sdk/ndk/29.0.14206865")

    // ইনপুট/আউটপুট - Gradle cache ঠিক রাখতে
    inputs.files(
        rootProject.file("rust/Cargo.toml"),
        rootProject.file("rust/src/lib.rs")
    )
    outputs.dir("${rootProject.projectDir}/app/src/main/jniLibs")

    doFirst {
        println("🦀 Building Rust for Android...")
    }
    doLast {
        println("✅ Rust build complete")
    }
}

// preBuild-এর আগে cargoBuild চালাও
afterEvaluate {
    tasks.named("preBuild").configure {
        dependsOn(cargoBuild)
    }
}