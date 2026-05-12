plugins {

    id("com.android.application")

    id("org.jetbrains.kotlin.android")

    id("org.jetbrains.kotlin.kapt")
}

android {

    namespace = "com.example.nammashasane"

    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.nammashasane"

        minSdk = 24

        targetSdk = 36

        versionCode = 1

        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17
    }

    kotlinOptions {

        jvmTarget = "17"
    }
}

dependencies {

    implementation(
        "androidx.activity:activity-ktx:1.9.0"
    )

    implementation(
        "androidx.appcompat:appcompat:1.7.0"
    )

    implementation(
        "androidx.constraintlayout:constraintlayout:2.1.4"
    )

    implementation(
        "androidx.core:core-ktx:1.13.1"
    )

    implementation(
        "com.google.android.material:material:1.12.0"
    )

    // LOCATION SERVICES

    implementation(
        "com.google.android.gms:play-services-location:21.2.0"
    )

    // TESTING

    testImplementation(
        "junit:junit:4.13.2"
    )

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:3.6.1"
    )

    androidTestImplementation(
        "androidx.test.ext:junit:1.2.1"
    )

    // OSM MAP

    implementation(
        "org.osmdroid:osmdroid-android:6.1.16"
    )

    // ROOM DATABASE

    implementation(
        "androidx.room:room-runtime:2.6.1"
    )

    kapt(
        "androidx.room:room-compiler:2.6.1"
    )

    implementation(
        "androidx.room:room-ktx:2.6.1"
    )
}