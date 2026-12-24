# AYUSH AI

An Android Class 10 study companion with chapter lists, study plans, progress tracking, sample-paper links, text-to-speech, and a Gemini-powered tutor chat.

## Build

- Android Studio / Gradle 8.7
- Android Gradle Plugin 8.6.1
- JDK 17
- Android SDK 35

Build the debug APK with:

```sh
gradle :app:assembleDebug
```

## Set up the AI tutor

Open **AI Tutor** in the app, create a Gemini API key in Google AI Studio, and enter it on the device. The app stores the key in its private app preferences and sends tutor requests directly to Google's Gemini API. Do not share the key or commit it to the repository.

The app requires internet access for Gemini chat. Other study screens work offline, apart from links to official CBSE papers.
