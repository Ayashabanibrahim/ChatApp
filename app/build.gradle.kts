plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
//    alias(libs.plugins.google.gms.google.services)
//    alias(libs.plugins.dagger.hilt)
    id("com.google.gms.google-services")
   // id ("com.android.application")
   // id ("org.jetbrains.kotlin.android")
    //id ("kotlin-kapt")
   // id("org.jetbrains.kotlin.kapt")
    id ("com.google.dagger.hilt.android")

//    kotlin("kapt")
//    id("kotlin-kapt")
    id("com.google.devtools.ksp")
   // id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.example.chatapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.chatapp"
        minSdk = 29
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

    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/INDEX.LIST",
                "META-INF/io.netty.versions.properties",
                "META-INF/DEPENDENCIES"
            )
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.firebase.database.ktx)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation("androidx.compose.runtime:runtime:1.9.0")
    implementation("androidx.compose.runtime:runtime-livedata:1.9.0")
    implementation("androidx.compose.runtime:runtime-rxjava2:1.9.0")
    implementation("androidx.navigation:navigation-compose:2.9.3")
    implementation(platform("com.google.firebase:firebase-bom:34.2.0"))
    implementation("com.google.firebase:firebase-firestore-ktx:25.1.4")
    implementation("com.google.firebase:firebase-auth-ktx:23.2.1")

    implementation("com.onesignal:OneSignal:[5.1.6, 5.1.99]")

    implementation("androidx.lifecycle:lifecycle-process:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")

   // implementation("com.onesignal:OneSignal:5.5.0")

    implementation("io.grpc:grpc-okhttp:1.76.0")
    implementation("io.grpc:grpc-protobuf-lite:1.76.0")
    implementation("io.grpc:grpc-stub:1.76.0")

    implementation("com.android.volley:volley:1.2.1")
    implementation("com.google.auth:google-auth-library-oauth2-http:1.40.0")

    implementation("com.google.firebase:firebase-messaging-ktx:24.1.2")
    implementation("androidx.hilt:hilt-navigation-compose:1.3.0")
    implementation("com.google.dagger:hilt-android:2.57.1")
    ksp("com.google.dagger:hilt-android-compiler:2.57.1")

    implementation("io.coil-kt:coil-compose:2.6.0")
//
//    implementation(platform("com.google.firebase:firebase-bom:34.4.0"))
//    implementation("com.google.firebase:firebase-analytics")
//    implementation("com.google.firebase:firebase-auth")
//    implementation ("com.google.auth:google-auth-library-oauth2-http:1.19.0")
//
//   // implementation("com.github.ZEGOCLOUD:zego_uikit_prebuilt_call_android:+")
//    implementation("com.guolindev.permissionx:permissionx:1.8.0")
//
//    implementation ("io.github.jan-tennert.supabase:storage-kt:1.4.7")
//    implementation ("io.github.jan-tennert.supabase:compose-auth:1.4.7")
//
//    val ktor_version = "2.3.13" //2.0.21
//    implementation ("io.ktor:ktor-client-android:$ktor_version")
//    implementation ("io.ktor:ktor-client-core:$ktor_version")
//    implementation ("io.ktor:ktor-utils:$ktor_version")

}