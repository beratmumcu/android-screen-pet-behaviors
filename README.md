# Screen Pet Behaviors

[![Android checks](https://github.com/beratmumcu/android-screen-pet-behaviors/actions/workflows/android.yml/badge.svg)](https://github.com/beratmumcu/android-screen-pet-behaviors/actions/workflows/android.yml)

An Android Canvas playground for a roaming pet and two-actor scenes. The app draws the characters and props from simple shapes. It runs inside one activity and requires no overlay, network or storage permissions.

![Two actors pass a ball and a leaf in turn, then rest on a cushion.](docs/duo-demo.gif)

The illustration follows the demo’s actual playback state for the Ball, Leaf and Cushion controls.

## Try the demo

Tap the pet to hop. Drag it horizontally, then release for a landing pose. The idle loop includes walking, edge turns and a breathing motion. Use **Play**, **Dance**, **Sleep** and **Wake** to interrupt the loop.

| Two-actor control | What to watch |
| --- | --- |
| Ball | The actors pass a single ball out and back. The catch starts on arrival. |
| Leaf | A leaf follows a slower, fluttering arc between the same actors. |
| Cushion | Both actors settle on one stationary cushion before celebrating. |

Tap the stage, choose another action or leave the activity to clear a duet. On Android 8.0 and later, disabled system animators replace duets with a brief greeting without a prop.

## Pixel reactions

Tap the pet for a heart, choose **Dance** for a music note, **Play** for a sparkle, or **Sleep** for a short sleeping cue. An edge turn briefly shows an alert. The cues are drawn on the existing Canvas and expire automatically. With system animators disabled on Android 8.0 or later, the cue stays in place until it fades.

## Build and run

Clone with submodules so Gradle can resolve the [Kotlin Duo Scene Engine](https://github.com/beratmumcu/kotlin-duo-scene-engine) at the exact revision used by this sample.

```sh
git clone --recurse-submodules https://github.com/beratmumcu/android-screen-pet-behaviors.git
cd android-screen-pet-behaviors
./gradlew testDebugUnitTest assembleDebug lintDebug
```

For an existing clone, run `git submodule update --init --recursive` after pulling. A source ZIP does not include the engine. On Windows use `gradlew.bat`.

Use JDK 17 or 21, Android SDK Platform 36.1 and Build Tools 36.1.0. Open this directory in Android Studio or install the debug APK from `build/outputs/apk/debug/` on Android 7.0 (API 24) or later.

## How the pieces fit

- [PetMotion](src/main/java/dev/samples/pet/PetMotion.kt) owns the single pet's movement and behavior transitions.
- [DuoTimeline](src/main/java/dev/samples/pet/DuoTimeline.kt) implements the engine's Stage interface. It interpolates positions between frames and reports arrival to the player.
- [MainActivity](src/main/java/dev/samples/pet/MainActivity.kt) handles touch, drawing and lifecycle cancellation.
- [Adapter tests](src/test/java/dev/samples/pet/DuoTimelineTest.kt) exercise both flight paths, stationary rest, cancellation and reduced motion without a device.

The engine is a pinned Git submodule consumed through Gradle's `includeBuild`. To try a different script, adjust the scene passed to `player.play` in DuoTimeline. The engine validates the pass order and timing before replacing the current run.

Adapted from PixelBuddy. [MIT license](LICENSE).
