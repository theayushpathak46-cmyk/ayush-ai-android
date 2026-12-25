# AYUSH AI

Study with Billa is the launcher title for **Ayush Pathak AI**, an Android CBSE Class 10 companion. It opens with Ayush's welcome prompt, then provides five main tabs: Home, PYQ, Sample Paper, AI Video, and Books. Home includes chapter selection, a rotating plan from 1 January 2027, focus timer, and the official CBSE date-sheet page.

The AI tutor supports Gemini, OpenAI ChatGPT, and Claude keys entered on-device; it can solve question images. OpenAI also powers image generation. The AI Video tab creates teaching scripts and links to topic videos.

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

Open **AI Tutor** from Home and use **Manage API keys** to enter keys for Gemini, OpenAI, and/or Claude. Keys are stored in private app preferences and sent directly to the selected provider. Image generation uses OpenAI. Provider use may incur charges. Do not share keys or commit them to the repository.

The app requires internet access for Gemini chat. Other study screens work offline, apart from links to official CBSE papers.

Hourly study reminders are off by default. Turn them on in the three-dot **Settings** menu; notifications include a study nudge and motivational shayari addressed to Lushi. Android may batch reminder delivery to save battery.
