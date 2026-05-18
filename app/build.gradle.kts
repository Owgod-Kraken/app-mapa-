plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.appmapa"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.appmapa"
        minSdk = 26  // Android 8.0 (Oreo)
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // AndroidX y Material Design
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // OSMDroid - Mapas OpenStreetMap (sin API KEY)
    implementation("org.osmdroid:osmdroid-android:6.1.16")

    // Google Play Services Location - Para obtener ubicacion del usuario
    implementation("com.google.android.gms:play-services-location:21.0.1")
}
