// The watch face for a Galaxy Watch with Wear OS 4 or newer. It is a separate app without any code:
// Android draws the face from res/raw/watchface.xml, which tools/build_watch.py makes.
plugins {
    id("com.android.application")
}

android {
    enableKotlin = false
    namespace = "io.github.nokibanl.amberconsole.watch"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.nokibanl.amberconsole.watch"
        minSdk = 33 // Version 1 of the Watch Face Format
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        // Removes the empty class that the build makes, because a store refuses a watch face with code
        debug {
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = false
        }
    }
}
