    plugins {
        alias(libs.plugins.android.application)
        alias(libs.plugins.kotlin.android)
        alias(libs.plugins.kotlin.compose)

        id("com.google.gms.google-services")
        id("com.google.dagger.hilt.android")
        kotlin("kapt")

    }

    android {
        namespace = "com.phuonghai.jscattendanceapp"
        compileSdk = 35

        defaultConfig {
            applicationId = "com.phuonghai.jscattendanceapp"
            minSdk = 24
            targetSdk = 35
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
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.ui.test.junit4)
        debugImplementation(libs.androidx.ui.tooling)
        debugImplementation(libs.androidx.ui.test.manifest)

        //firebase
        implementation(platform("com.google.firebase:firebase-bom:34.1.0"))
        implementation("com.google.firebase:firebase-auth")

        // Cloud Firestore
        implementation("com.google.firebase:firebase-firestore")

        // Realtime Database
        implementation("com.google.firebase:firebase-database")

        // Cloud Storage
        implementation("com.google.firebase:firebase-storage")

        //Hilt
        implementation(libs.hilt.android)
        kapt(libs.hilt.compiler)

        val roomVersion = "2.7.0-alpha02"
        implementation("androidx.room:room-runtime:$roomVersion")
        kapt("androidx.room:room-compiler:$roomVersion")
        implementation("androidx.room:room-ktx:$roomVersion")

        // Hilt Navigation Compose integration
        implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
        implementation("androidx.compose.material:material-icons-extended")

        //Google play services location
        implementation("com.google.maps.android:maps-compose:6.7.0")
        implementation("com.google.android.gms:play-services-maps:19.2.0")
        implementation("com.google.android.gms:play-services-location:21.3.0")
        implementation("com.google.accompanist:accompanist-permissions:0.37.3")
    }