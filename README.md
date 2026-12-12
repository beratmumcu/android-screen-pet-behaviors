# Screen Pet Behaviors

A small Android demo of the movement loop behind PixelBuddy. A circle with a directional eye greets, waits, walks, bumps into an edge and turns around. Tap **Dance** for a five-second dance, **Sleep** to pause, or **Wake** to restart the greeting. Tap the pet for a hop, drag it horizontally and release for a landing pose, or choose **Play** to bounce with a toy. Every third idle visit triggers a short breathing motion.

`PetMotion.kt` owns timing, normalized position and transitions. `MainActivity.kt` renders those values inside the activity. The demo uses a shape drawn on Canvas and requires no overlay permission.

## Two characters, one ball

Choose **Play together** to see a preparation pose, an outbound pass, a receive pose and a return pass. The two circles share a single ball animated by the scene clock in SharedBallScene.kt. Tap the stage or choose another behavior to cancel the scene. Leaving the activity also clears it. On Android 8.0 or later, disabling system animations switches the scene to a brief greeting.

## Run

Open this directory in Android Studio with JDK 17 or later, Android SDK Platform 36.1 and Build Tools 36.1.0. Use Gradle 8.13, sync the project and run on an Android 7.0 (API 24) or newer device. Run ./gradlew testDebugUnitTest for the scene tests, or `gradle assembleDebug` and install the APK from `build/outputs/apk/debug/`.
