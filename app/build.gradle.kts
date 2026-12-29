plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.nokibanl.amberconsole"
    compileSdk = 37

    defaultConfig {
        // This name is fixed for good after the first release in a store
        applicationId = "io.github.nokibanl.amberconsole"
        minSdk = 35 // One UI 7
        targetSdk = 36
        versionCode = 6
        versionName = "1.3.0"
    }

    buildTypes {
        release {
            // Launchers look up the icons by name, so nothing may be renamed or removed
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// There are no dependencies: the app only uses what Android itself offers.
