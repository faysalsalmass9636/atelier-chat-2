plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
}

android {
  namespace = "com.atelier.generated"
  compileSdk = 35

  defaultConfig {
    applicationId = "com.atelier.generated.chat2"
    minSdk = 24
    targetSdk = 35
    versionCode = 1
    versionName = "1.0.0"
  }

  signingConfigs {
    create("release") {
      val ksFile = file("release.jks")
      if (ksFile.exists()) {
        storeFile = ksFile
        storePassword = System.getenv("ATELIER_KS_PASS") ?: "atelier2026"
        keyAlias = System.getenv("ATELIER_KEY_ALIAS") ?: "atelier_release"
        keyPassword = System.getenv("ATELIER_KEY_PASS") ?: "atelier2026"
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      val relCfg = signingConfigs.findByName("release")
      if (relCfg?.storeFile?.exists() == true) {
        signingConfig = relCfg
      }
    }
  }

  buildFeatures {
    compose = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = "1.5.14"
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
  implementation(platform("androidx.compose:compose-bom:2024.06.00"))
  implementation("androidx.activity:activity-compose:1.9.0")
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-graphics")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-extended")
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
}
