# PROJECT AURA v0.2 — Android voice + AI foundation

This is a native Kotlin Android project for Android 11+.

## Implemented in this source
- Microphone permission and tap-to-talk speech recognition.
- Speech transcript editing.
- Android TextToSpeech output (voice availability depends on the phone's installed TTS engine).
- OpenRouter chat-completions request; API key is entered at runtime and held only in memory.
- Basic launch commands for WhatsApp, YouTube and Instagram.
- Home and Back commands.
- Cloud GitHub Actions debug APK build workflow.

## Not yet implemented
This is NOT the complete requested assistant yet. It does not include an always-on wake word, reliable automatic multilingual detection across all speech engines, AccessibilityService gestures, WhatsApp message composition/sending, YouTube comments, Instagram Reels automation, conversation database, encrypted persistent settings, or release signing. Those require further implementation and real-device testing. No message or public post is sent by this version.

## Build from a phone browser (no Termux)
1. Download this ZIP and extract it.
2. Create a GitHub repository named `project-aura`.
3. Upload the extracted files and folders to the repository root.
4. Open the repository's Actions tab and run `Build PROJECT AURA APK`.
5. When it completes, download the `PROJECT-AURA-debug-apk` artifact from the run summary.
6. Extract the artifact ZIP and install `app-debug.apk`.
7. Android may ask you to allow installs from the app you used to download it.

## OpenRouter
Get an API key from OpenRouter using your own account. Enter it in the app when you want AI answers. The key is not saved by this prototype. API usage may incur charges according to your provider/account.

## Notes
- The build workflow uses Android SDK 35 and Java 17.
- Speech recognition language behaviour depends on the speech service installed on the phone.
- TextToSpeech pitch adjustment cannot guarantee a natural deep male voice.
- Verify the build result in GitHub Actions; this source has not been device-tested in this chat.
