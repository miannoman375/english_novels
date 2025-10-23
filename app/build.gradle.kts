plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
}

android {
    namespace = "com.novels.book.stories"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.novels.book.stories"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val base_url: String = if (project.hasProperty("BASE_URL")) {
            project.property("BASE_URL") as String
        } else {
            "https://urdunovelbox.site/"
        }
        buildConfigField("String", "BASE_URL", "\"$base_url\"")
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.firebase.database)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    //// viewmodel
    val lifecycle_version = "2.5.1"
    implementation("androidx.lifecycle:lifecycle-viewmodel:$lifecycle_version")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")

    //// coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")


    ///// image download
    implementation("com.github.bumptech.glide:glide:5.0.4")

    ///// shimmer
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    //// admob
    implementation("com.google.android.gms:play-services-ads:24.6.0")

    //// splash screen
    implementation("androidx.core:core-splashscreen:1.0.1")

    // lottie animation
    implementation("com.airbnb.android:lottie:6.6.7")

    //// retrofit library
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")


//    // Navigation Fragment
//    implementation("androidx.navigation:navigation-fragment-ktx:2.7.0")
//// Navigation UI (for BottomNavigationView etc.)
//    implementation("androidx.navigation:navigation-ui-ktx:2.7.0")

}