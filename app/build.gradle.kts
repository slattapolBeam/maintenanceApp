plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services) // เพิ่ม: ใช้งาน Google Services plugin
}

android {
    namespace = "com.example.maintenceserviceapp"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.maintenceserviceapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Firebase BoM และ Library ที่ใช้ใน MainActivity.kt
    implementation(platform(libs.firebase.bom)) // เพิ่ม: Firebase BoM เพื่อจัดการ version
    implementation(libs.firebase.auth)        // เพิ่ม: Firebase Authentication
    implementation(libs.firebase.firestore)   // เพิ่ม: Cloud Firestore

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}