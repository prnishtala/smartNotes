# Smart Notes Hub Android App

This repository now contains a full Android app scaffold for Smart Notes Hub, implemented with:
- Kotlin + Jetpack Compose
- Room database (offline-first)
- WorkManager reminders + recurrence processing
- Modular repository + ViewModel layers

## Build
1. Open the project in Android Studio (Hedgehog or newer).
2. Let Gradle sync.
3. Run the `app` configuration on an emulator/device (API 26+).

## Current Features
- Stub auth gate (Google and OTP placeholders)
- Notes CRUD with Personal/Professional context and type
- Tag notes with people and forums
- Follow-ups with due/reminder scheduling
- Recurrence template creation and periodic generation
- Local backup stub plumbing

## Important
- Google Sign-In, OTP provider, Google Drive backup, and encrypted SQLCipher setup are scaffolded architecturally but use placeholders in this baseline.
