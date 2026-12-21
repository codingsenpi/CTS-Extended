<div align="center">
  <img src="app/src/main/res/drawable/cts_extended_logo.png" width="160" height="160" alt="CTS-Extended Logo">
  <h1>CTS-Extended</h1>
  <p>Circle to Search for Android with direct multi-engine &amp; AI image search, offline OCR &amp; translation, configurable text search, and custom gesture support.</p>
</div>

---

**CTS-Extended** is an open-source Android utility that lets you search, copy, translate, or scan codes from any screen by circling or tapping on it. It is an enhanced fork of [AKS-Labs/CircleToSearch](https://github.com/AKS-Labs/CircleToSearch) featuring direct image uploads without a third-party image host, offline instant OCR & translation, configurable privacy/text search engines, Material 3 Expressive UI, native dark mode, and Xiaomi HyperOS / MIUI gesture bar integration.

Unlike Google's proprietary Circle to Search, this app runs without Google Play Services, works on any Android 10+ device, keeps text recognition, translation, and QR parsing 100% on-device, and supports both visual search (**Google Lens**, **Bing**, **Yandex**, **TinEye**, **Duck.ai**, **Brave Leo**) and customizable in-app text search.

---

## What's New & Fork Highlights

- **Direct Image Uploads (No Third-Party Host)**: Visual search crops are uploaded directly to the selected engine inside the WebView—no external image-hosting intermediary.
- **AI Visual Search with Custom Prompts**: Search circled images directly on **Duck.ai** and **Brave Leo** with customizable per-engine prompts.
- **Privacy & Performance Modes**: Choose between **Instant search**, **Ask before searching**, or **Offline only** (never uploads captures while keeping OCR, Translate, and QR active), plus a toggle to disable background tab preloading to save data and battery.
- **Configurable In-App Text Search**: Highlight text on screen and search inside the app across toggleable engines (**Google**, **Bing**, **DuckDuckGo**, **Brave**, **Ecosia**, **Perplexity**, **Yandex**, **Qwant**, **Startpage**, **Mojeek**, **Wikipedia**, **Kagi**, **Duck.ai**, **Brave AI**) or your own **Custom (`%s`)** search URL.
- **Upgraded Text Selection & Web Context Menu**: Instant capture-time OCR with frosted word highlights, long-press drag selection, line-draw word selection, Select All, Smart Entity chips (links, emails, phone numbers), and a browser-style long-press menu on web results.
- **On-Device Offline Translation**: Translate recognized screen text locally with automatic language detection.
- **Modern Homescreen & Navigation**: Material 3 Expressive design, smooth wobble pull-down gesture with AGSL runtime shader animations, and unified search settings.
- **Native WebView Dark Mode & Seamless Loading**: Built-in dark mode styling, algorithmic darkening, and a unified loading overlay across upload and page rendering.
- **Instant Gesture & Automation Triggers**: Background broadcast support (`com.codingsenpi.ctsextended.action.TRIGGER_SEARCH`) for gesture apps, Tasker, MacroDroid, and companion bridges, plus Quick Settings Tile support.
- **Xiaomi HyperOS & MIUI Support**: Works with [HyperCTS Bridge](https://github.com/codingsenpi/HyperCTS-Bridge) to restore the navigation pill long-press gesture on Xiaomi devices.
- **Release Stability**: Hardened ProGuard/R8 rules and Linux/CI build fixes.

---

## Xiaomi HyperOS / MIUI Setup

Xiaomi's launcher (`com.miui.home`) ignores Android's default assistant setting and hardcodes long-pressing the navigation pill to XiaoAI (`com.miui.voiceassist/com.xiaomi.voiceassistant.VoiceService`).

To use CTS-Extended with the navigation pill gesture on HyperOS:

1. Install **CTS-Extended**.
2. Install [**HyperCTS Bridge**](https://github.com/codingsenpi/HyperCTS-Bridge).
3. Open HyperCTS Bridge and grant the **Display pop-up windows while running in the background** permission.
4. Long-press the navigation pill—it will now trigger CTS-Extended directly.

---

## Features

### Search Engines & Privacy Modes
- **Reverse Image & AI Search**: Query via **Google Lens**, **Bing Visual Search**, **Yandex**, **TinEye**, **Duck.ai**, and **Brave Leo** (with customizable prompts).
- **Google Lens Only Mode**: Optionally launch an installed Google Lens / Google app directly (with an availability check if no supported package is present).
- **In-App Text Search**: Enable only the text search engines you want—**Google**, **Bing**, **DuckDuckGo**, **Brave**, **Ecosia**, **Perplexity**, **Yandex**, **Qwant**, **Startpage**, **Mojeek**, **Wikipedia**, **Kagi**, **Duck.ai**, **Brave AI**—plus a **Custom** search engine (`%s` or `{query}` URL template).
- **Visual Search Modes**: **Instant search**, **Ask before searching** (preview with Share/Save/Search buttons), or **Offline only**.
- **Tab Preloading & Desktop Mode**: Toggle background tab preloading for faster switching or data/battery savings, plus per-tab Desktop User-Agent mode.
- **Web Results Context Menu**: Long-press links or images in search results to open, copy, share, or save images locally.

### Text Recognition, Translation & Tools
- **On-Device OCR**: 100% offline text recognition using Tesseract OCR with capture-time pre-scanning and frosted word highlights.
- **Flexible Selection**: Tap words, long-press and drag, draw a line across words, or tap **Select All**.
- **Offline Translation**: Translate recognized text on-device with automatic language detection.
- **Smart Entities & QR/Barcode Reader**: Offline detection for URLs, emails, phone numbers, QR codes, and barcodes.
- **Custom OCR Models**: Import custom `.traineddata` language files for specialized scripts.

### Trigger Methods
- **Assist Gesture**: Set CTS-Extended as your device's default digital assistant to launch via home button long-press or diagonal corner swipe.
- **Navigation Pill on HyperOS**: Long-press the gesture bar using [HyperCTS Bridge](https://github.com/codingsenpi/HyperCTS-Bridge).
- **Quick Settings Tile**: Trigger Circle to Search directly from Android Quick Settings.
- **Broadcast Action**: Fire `com.codingsenpi.ctsextended.action.TRIGGER_SEARCH` from any automation tool or script.
- **In-App Triggers**: Floating action button, volume key combination, or double-tap status bar.

---

## Download

Download the latest universal APK from the [Releases](https://github.com/codingsenpi/CTS-Extended/releases) page:
- [**CTS-Extended-v0.8.apk**](https://github.com/codingsenpi/CTS-Extended/releases/tag/v0.8)

---

## Support

If you find this project useful, you can support its development on [GitHub Sponsors](https://github.com/sponsors/codingsenpi).

---

## Upstream & License

This project is an extended fork of [**AKS-Labs/CircleToSearch**](https://github.com/AKS-Labs/CircleToSearch) by AKS-Labs.  
Licensed under the [GNU General Public License v3.0](LICENSE).
