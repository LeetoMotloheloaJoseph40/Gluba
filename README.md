# Gluba
Open-source Android music discovery. Version 0.1.0: home screen only, no online search yet.

## Set up (free)
1. Install Android Studio from developer.android.com/studio.
2. In SDK Manager, install Android SDK Platform 36.
3. File > Open > select the `Gluba` folder and wait for Gradle sync (needs internet).
   Keep the pinned versions if Studio offers an upgrade. Use JDK 17 or newer as the Gradle JDK.
4. On your phone: Settings > About phone > tap Build number 7 times,
   then enable USB debugging in Developer options. Connect it and press Run.

## Build and test
In the Gradle tool window, use "Execute Gradle Task":
1. `gradle wrapper` (once; creates gradlew, commit the generated files)
2. `gradle testDebugUnitTest`
3. `gradle assembleDebug` (APK: app/build/outputs/apk/debug/)

The debug APK is for testing. Public releases need a signed release APK; never commit the key.

## Licence
Apache-2.0, see LICENSE.
