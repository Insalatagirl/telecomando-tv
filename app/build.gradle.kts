plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "it.casa.telecomando"
    compileSdk = 35

    defaultConfig {
        applicationId = "it.casa.telecomando"
        minSdk = 21
        targetSdk = 35
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "0.1." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")
    }

    // Chiave di firma fissa (non segreta): serve solo perché gli aggiornamenti
    // si installino sopra la versione precedente senza disinstallare.
    signingConfigs {
        create("casa") {
            storeFile = file("firma-telecomando.keystore")
            storePassword = "android"
            keyAlias = "telecomando"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("casa")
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
