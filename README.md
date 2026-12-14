# TalkTap

**TalkTap** is an Android app (Java, Android Studio) that speaks for people who have difficulty speaking. The user taps a large button showing a phrase, and the phone says it out loud. The app also has an emergency screen to call an ambulance or a trusted person, and it works in **English, French and Arabic**.

## Features
- Talk screen with 12 ready-made phrases (emoji + text) that the phone speaks aloud (Text-to-Speech)
- Add your own phrases in three languages, with automatic translation (ML Kit) that you can correct
- Emergency screen: call an ambulance, call or text a trusted person, or make the phone call out for help
- Settings: language (English, Français, العربية), voice speed, trusted person, ambulance number
- Large text and big buttons, in a calm palette: Buttermilk `#FFF2BA` and Midnight Blue `#0F3C65` (emergency actions in red `#B3261E`)

## Screens (activities)
| Activity | Description |
|---|---|
| `SplashActivity` | Loading screen with a progress bar, then opens the main menu. |
| `MainActivity` | Main menu with four buttons: Talk, Emergency, My phrases, Settings. |
| `PhrasesActivity` | Grid of phrases; tapping one makes the phone speak it. |
| `EmergencyActivity` | Opens the dialer for the ambulance or the trusted person, pre-fills an SMS, or calls for help with the voice. |
| `AddPhraseActivity` | Add, translate and delete your own phrases (saved in SQLite). |
| `SettingsActivity` | Language, voice speed, trusted person and ambulance number (saved in SharedPreferences). |

Helper classes: `Speaker` (Text-to-Speech), `DBHelper` (SQLite), `AppLang` (current language).

## Technologies used
- **Java** and **Android Studio**
- **Explicit intents** (between screens) and **implicit intents** (dialer and SMS app)
- **SQLite** (`DBHelper`) for the user's phrases
- **SharedPreferences** for the settings
- **Text-to-Speech** to speak the phrases
- **ML Kit Translate** (on-device) for automatic translation
- **Resources** (`strings.xml`, `values-fr`, `values-ar`) for three languages, including right-to-left Arabic
- **Material theme** with custom colors and button styles

## Project structure
```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/talktap/
│   ├── SplashActivity.java
│   ├── MainActivity.java
│   ├── PhrasesActivity.java
│   ├── EmergencyActivity.java
│   ├── AddPhraseActivity.java
│   ├── SettingsActivity.java
│   ├── Speaker.java
│   ├── AppLang.java
│   └── DBHelper.java
└── res/
    ├── layout/   (the 8 XML layouts below)
    ├── values/   (strings.xml, colors_talktap.xml, theme_talktap.xml)
    ├── values-fr/strings.xml
    └── values-ar/strings.xml
```

## XML layouts

### `activity_splash.xml`
**Used by:**
<img width="847" height="723" alt="XML Layout activity_splash" src="https://github.com/user-attachments/assets/51a76d74-8f1b-454a-a3fa-ccdb98ae1291" />

The loading screen. A vertical `LinearLayout` centers the 💬 logo, the app name, a short tagline, a horizontal `ProgressBar` and a "Loading..." text on the buttermilk background. `SplashActivity` fills the progress bar for about two seconds before opening the main menu.

```
```
### `activity_main.xml`
**Used by:**
<img width="841" height="721" alt="XML Layout activity_main" src="https://github.com/user-attachments/assets/5b1d474b-ac15-45f2-95e0-12a0e96ba9e5" />

The main menu. A `ScrollView` holds a vertical `LinearLayout` with the app title and four large buttons: Talk, Emergency (red), My phrases and Settings. Each button is at least 90 dp tall so it is easy to find and press.

### `activity_phrases.xml`
**Used by:**
<img width="845" height="721" alt="XML Layout activity_phrases" src="https://github.com/user-attachments/assets/5d0113b5-4001-4310-85f0-0023a3ac7ff0" />

The Talk screen. It contains a title, a two-column `GridLayout` (`@+id/grid`) and a Back button, all inside a `ScrollView`. The grid is empty in the XML: `PhrasesActivity` adds one button per phrase from the Java code.

### `item_phrase.xml`
**Used by:**
<img width="791" height="676" alt="XML Layout item_phrase" src="https://github.com/user-attachments/assets/7b4b138d-4e33-4477-b125-aadb69e7481d" />

The template of one phrase button. It is a single `Button` with `layout_columnWeight="1"` so two buttons share each row, a minimum height of 120 dp and 22 sp text. The emoji and the phrase text are set in the Java code, and the layout is inflated once for every phrase.


### `activity_add_phrase.xml`
**Used by:** 
<img width="767" height="655" alt="XML Layout activity_add_phrase" src="https://github.com/user-attachments/assets/1acfc384-99c9-45b3-a639-e455792cc370" />


The My phrases screen. At the top are an emoji field and three `EditText` fields (English, Français, العربية), a short hint, and the Translate and Add buttons side by side. Below them a `ListView` shows the saved phrases, with an "empty" `TextView` when there are none, and a Back button at the bottom.


### `row_phrase.xml`
**Used by:**
<img width="767" height="655" alt="XML Layout activity_add_phrase" src="https://github.com/user-attachments/assets/fad0152c-c88a-4731-8f26-85f9b2b6ce78" />
<img width="775" height="663" alt="XML Layout row_phrase" src="https://github.com/user-attachments/assets/60e3a636-c509-4041-9d00-c7c27af667ec" />

One row of the saved phrases list. A horizontal `LinearLayout` shows the emoji (30 sp) on one side and the phrase text (22 sp) filling the rest of the row. `SimpleCursorAdapter` repeats it for every phrase stored in the database.


### `activity_settings.xml`
**Used by:**
<img width="757" height="680" alt="XML Layout activity_settings" src="https://github.com/user-attachments/assets/67fbf9c7-ea02-4b18-a828-bdb1a5f0292a" />

The Settings screen. A `ScrollView` contains the language and voice speed `RadioGroup`s and the `EditText` fields for the trusted person's name and number and for the ambulance number. The Save and Back buttons sit outside the scrolling part, at the bottom, so they are always visible.

