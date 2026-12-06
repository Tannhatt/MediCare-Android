plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.medicare"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.medicare"
        minSdk = 28
        targetSdk = 34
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
    implementation(libs.appcompat)
    implementation(libs.firebase.auth)
    implementation(libs.material)
    implementation(libs.activity.ktx)
    implementation(libs.constraintlayout)

    // Google Maps & Location
    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)

    // MPAndroidChart
    implementation(libs.mpandroidchart)

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Thư viện kết nối Wear OS với Phone
    implementation("com.google.android.gms:play-services-wearable:18.1.0")

    // Firebase Storage (lưu ảnh đại diện online)
    implementation("com.google.firebase:firebase-storage:21.0.1")

    // Glide (tải ảnh từ URL & tự động cache offline trên thiết bị)
    implementation("com.github.bumptech.glide:glide:4.16.0")

}