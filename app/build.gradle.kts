plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
    alias(libs.plugins.org.jetbrains.kotlin.kapt)
}

android {
    namespace = "com.novels.book.stories"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.novels.book.stories"
        minSdk = 24
        targetSdk = 36
        versionCode = 5
        versionName = "1.5"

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
            resValue("string", "APPID", "ca-app-pub-6688122755537638~7364309728")
            resValue("string", "INTERSID", "ca-app-pub-6688122755537638/6308653742")
            resValue("string", "NATIVEID", "ca-app-pub-6688122755537638/3769926793")
            resValue("string", "BANNERID", "ca-app-pub-6688122755537638/3310955317")
        }
        debug {
            resValue("string", "APPID", "ca-app-pub-3940256099942544~3347511713")
            resValue("string", "INTERSID", "ca-app-pub-3940256099942544/1033173712")
            resValue("string", "NATIVEID", "ca-app-pub-3940256099942544/2247696110")
            resValue("string", "BANNERID", "ca-app-pub-3940256099942544/9214589741")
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
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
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

    ///slider dots
    implementation("com.tbuonomo:dotsindicator:5.1.0")


    /// ok http
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.airbnb.android:lottie:6.7.1")


    val room_version = "2.6.1"
    implementation ("androidx.room:room-runtime:2.8.3")
    implementation ("androidx.room:room-ktx:2.8.3")
    kapt("androidx.room:room-compiler:2.8.3")



//    // Navigation Fragment
//    implementation("androidx.navigation:navigation-fragment-ktx:2.7.0")
//// Navigation UI (for BottomNavigationView etc.)
//    implementation("androidx.navigation:navigation-ui-ktx:2.7.0")

}