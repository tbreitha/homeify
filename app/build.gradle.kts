plugins {
    id("com.android.application")
}

android {
    namespace = "de.koweco.homeify"
    compileSdk = 36

    defaultConfig {
        applicationId = "de.koweco.homeify"
        minSdk = 29
        targetSdk = 36
        versionCode = (System.getenv("HOMEIFY_CODE") ?: "1").toInt()
        versionName = System.getenv("HOMEIFY_VERSION") ?: "0.1-dev"
    }

    signingConfigs {
        create("release") {
            System.getenv("KEYSTORE_FILE")?.let { storeFile = file(it) }
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("SIGNING_KEY_ALIAS")
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(files("libs/aauto.aar"))
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("androidx.core:core-ktx:1.17.0")
    // Die Auto-Implementierung (aus Android Auto nachgeladen) braucht AndroidX Fragment und AppCompat
    implementation("androidx.fragment:fragment-ktx:1.8.9")
    implementation("androidx.appcompat:appcompat:1.7.1")
}
