# Drishti – AI Eyes

Android app for blind and low-vision users. Point the phone camera, and Drishti tells you
what is in front, reads text, checks Indian money, and holds a hands-free voice conversation.

- Languages: English, Hindi, Tamil (switch anytime), simple spoken words
- Text in another language is read in its own voice first, then the meaning
- Talk mode: speak → fresh photo → spoken answer → listens again; remembers last 6 Q&A
- Built with Capacitor 8 (native text-to-speech + speech recognition), Gemini vision API

## Build
Every push to `main` builds the APK on GitHub Actions.
Download it from **Releases** (or the Actions run's "Drishti-APK" artifact).

## Setup on phone
1. Install the APK (allow "Install unknown apps").
2. Get a free Gemini key at https://aistudio.google.com/apikey and paste it in ⚙️ Settings.
3. Android Settings → Google Text-to-Speech → install Hindi / Tamil voice data.

⚠️ Not a navigation aid. Do not use to cross roads.
