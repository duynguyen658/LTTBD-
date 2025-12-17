plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.cuoiky"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.cuoiky"
        minSdk = 24
        targetSdk = 36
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
    
    packaging {
        resources {
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE"
            excludes += "/META-INF/LICENSE.txt"
            excludes += "/META-INF/license.txt"
            excludes += "/META-INF/NOTICE"
            excludes += "/META-INF/NOTICE.txt"
            excludes += "/META-INF/notice.txt"
            excludes += "/META-INF/ASL2.0"
            excludes += "/META-INF/*.kotlin_module"
        }
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    
    // Gmail API - Tạm thời comment để tránh lỗi dependencies
    // Sẽ sử dụng cách đơn giản hơn với mailto: URI
    // implementation("com.google.api-client:google-api-client-android:2.2.0")
    // implementation("com.google.api-client:google-api-client-gson:2.2.0")
    // implementation("com.google.apis:google-api-services-gmail:v1-rev20220404-2.0.0")
    // implementation("com.google.auth:google-auth-library-oauth2-http:1.19.0")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}