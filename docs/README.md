# HUR Voice Translator: Phase 1 (foundation)
Status: written but NOT compiled or tested.

## Run
1. Open this folder in Android Studio and let Gradle sync (internet needed once).
2. If asked, use Gradle 8.9 and JDK 17.
3. Press Run. Expected: five tabs, each showing a placeholder.

## Privacy now
Uses internet to download languages. Text is translated on the phone. Google ML Kit sends diagnostics and usage metrics to Google. Backups disabled. The microphone is used only after you tap a Speak button. History is stored on the phone. Voice input and output use the phone's speech services, which may send audio or text to their provider.

## Open issues
- ML Kit Translation has no Punjabi or Pashto.
- ML Kit sends diagnostics and usage metrics to Google.
