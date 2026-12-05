plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.tintvision"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tintvision"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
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
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
        // Navigation
        implementation("androidx.navigation:navigation-compose:2.8.4")
        implementation("androidx.compose.material:material-icons-extended")
        implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

        // CameraX
        val camerax = "1.4.1"
        implementation("androidx.camera:camera-core:$camerax")
        implementation("androidx.camera:camera-camera2:$camerax")
        implementation("androidx.camera:camera-lifecycle:$camerax")
        implementation("androidx.camera:camera-view:$camerax")

        // Room
        val room = "2.6.1"
        implementation("androidx.room:room-runtime:$room")
        implementation("androidx.room:room-ktx:$room")
        ksp("androidx.room:room-compiler:$room")

        // LiteRT (TensorFlow Lite)
        implementation("com.google.ai.edge.litert:litert:1.0.1")

        // OpenCV
        implementation("org.opencv:opencv:4.9.0")

        // تحميل الصور + الصلاحيات
        implementation("io.coil-kt:coil-compose:2.7.0")
        implementation("com.google.accompanist:accompanist-permissions:0.36.0")

        // Google Generative AI (Gemini) SDK
        implementation("com.google.ai.client.generativeai:generativeai:0.9.0")
    }
