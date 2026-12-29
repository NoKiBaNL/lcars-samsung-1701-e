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
        versionCode = 8
        versionName = "1.5.0"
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

// The app itself has no dependencies: it only uses what Android offers. JUnit is for the tests and never gets into the app.
dependencies {
    testImplementation("junit:junit:4.13.2")
}
