plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.wear"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.wear"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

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
    // Thư viện kết nối Google Play Services Wearable
    implementation("com.google.android.gms:play-services-wearable:18.1.0")

    // Thư viện Giao diện UI cho Wear OS (Nơi chứa BoxInsetLayout)
    implementation("androidx.wear:wear:1.3.0")

    // Thư viện AndroidX chuẩn
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
}