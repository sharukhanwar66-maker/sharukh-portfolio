# JARVIS AI — Personal Assistant

An Android app for SHARUKH built with Kotlin, Jetpack Compose and Material 3. The portfolio website remains in `index.html`; the Android app is a separate Gradle project in this repository.

## Project layout

```text
app/
  src/main/
    java/com/sharukh/jarvis/
      ai/                 HTTPS AI backend client
      commands/           Explicit, supported Android commands
      data/               Settings and on-device conversation history
      ui/                 Compose screens, voice controls and animations
      MainActivity.kt
    res/                  App name and launcher artwork
.github/workflows/android-build.yml
build.gradle.kts          Root plugin versions
settings.gradle.kts       Android project configuration
```

## AI backend configuration

JARVIS sends chat history to an **OpenAI-compatible chat-completions endpoint** you control. No AI provider is bundled or implied: without a configured backend, general AI questions return a visible setup error. Built-in date/time, battery, and supported phone commands work without an AI service.

1. Deploy an HTTPS backend that accepts `POST /v1/chat/completions` requests with `model` and `messages`, and returns `choices[0].message.content`.
2. Keep the provider API key in the backend's server-side environment or secret manager. The app deliberately has no API-key field, authorization-token setting, or embedded credential.
3. In JARVIS, open **Settings → AI Provider** and enter the backend's full HTTPS chat-completions URL and the model name accepted by that backend. Save the settings.
4. Send a question. If the endpoint is unreachable or returns an error, JARVIS displays the failure and offers a retry.

The endpoint must be HTTPS and must not contain credentials or query parameters. Conversation messages and the personality instruction are sent to that endpoint. This app has no user sign-in flow, so do not expose an unlimited anonymous backend; place suitable authentication, quotas, and abuse protection in front of it. Choose a backend you trust and review its retention/privacy policy before use.

## Voice, permissions, and phone commands

- Microphone access is requested only after tapping the voice button. Speech recognition availability, permission denial, and recognition errors are surfaced in the app.
- Text-to-speech uses the Android engine. Language options are English, Hindi, and Telugu; installed speech services determine which voices are available.
- Flashlight commands require confirmation and Android camera permission. JARVIS does not access photos or camera imagery.
- Supported commands include opening Google, YouTube, Chrome (if installed), phone settings, calculator (if installed), or a named launcher app; showing installed apps; reading the current date/time and battery level; and turning the flashlight on/off.
- App history is stored locally with Android DataStore when **Save conversation history** is enabled. Turning it off deletes the saved conversation. Provider credentials are never stored in app settings.

## Build from GitHub Actions on Android

The workflow runs on pushes to `main` and can be started manually:

1. Open this repository in GitHub and choose **Actions → Android APK build**.
2. Tap **Run workflow**, select `main`, and start the run.
3. Open the completed run and download the **jarvis-ai-debug-apk** artifact. GitHub downloads it as a ZIP; extract `app-debug.apk`.
4. Open the APK on the phone and approve installation from that source if Android asks. The APK is a debug build and is not Play Store-signed.

The workflow runs the debug unit-test task and builds the debug APK. Its expected APK path is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build locally

With JDK 17 and Android SDK platform/build tools for API 35 installed:

```bash
gradle clean testDebugUnitTest assembleDebug
```

The APK is written to the path above. The GitHub Actions workflow installs Gradle 8.9 automatically.

## Versions

- Android Gradle Plugin 8.7.3; Gradle 8.9; Kotlin 2.0.21
- Compile/target SDK 35; minimum SDK 26
- Compose BOM 2024.12.01; AndroidX Activity 1.10.0, Lifecycle 2.8.7, DataStore 1.1.1
- OkHttp 4.12.0; Kotlin coroutines 1.9.0
