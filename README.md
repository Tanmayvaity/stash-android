# Stash for Android

A link saver: save links from anywhere, keep them sorted into categories, and copy or share them fast.
Everything stays on your phone. There is no account and no server.

## Features

- **Save links** by pasting them, from a copied link Stash offers when you open it, or with
  **Save to Stash** in any app's share sheet (a quick sheet that saves without leaving the app).
- **Auto-sort** puts each link in a category. Site rules come first (`youtube.com` goes to Videos),
  then the link's site, title and page text are matched against each category. You can turn it off,
  or ask to confirm the category every time.
- **On-device AI sorting** (optional): on phones that support Gemini Nano, the model picks a
  category for each new link, entirely on the phone. See [On-device AI](#on-device-ai).
- **Previews**: title, description and reading time are fetched from the page. Tracking tags such as
  `utm_` are removed, and duplicates are flagged.
- **Browse** links grouped by Today, Yesterday, This week and Earlier, filter by category and search.
- **Copy and share** as a plain URL, Markdown, or title and URL, optionally with the category.
- **Categories** with pastel colours and icons, plus editable site rules.
- **Export and import** as JSON (full backup), CSV, or browser bookmarks HTML. Imports also accept
  bookmarks exported from Chrome, Firefox or Safari.

## On-device AI

Stash sorts new links in this order:

1. **Your site rules** always win (`youtube.com` → Videos). The model isn't asked.
2. **Gemini Nano**, if the phone supports it and *Use on-device AI* is on. It gets the link, title,
   description and your category names, and must answer with exactly one of them or "None".
3. **Keyword matching** when the model is missing, turned off, slow (over 4 s), fails or says "None".

The model runs through [ML Kit's GenAI Prompt API](https://developers.google.com/ml-kit/genai/prompt/android)
(`com.google.mlkit:genai-prompt` 1.0.0, stable). It lives in Android AICore, so nothing leaves the
phone, there is no API key, and it adds about 0.6 MB to the APK. The model weights are a one-time
download from Settings, shared with other apps. It works on recent flagships
([device list](https://developers.google.com/ml-kit/genai#device-support)): Pixel 9 and later,
Galaxy S25 and later, and many recent OnePlus, Xiaomi, OPPO, vivo, Motorola and Honor phones.
Everywhere else Stash works exactly as before.

Why this option, and not the others:

| Option | Why not (for now) |
| --- | --- |
| **ML Kit GenAI Prompt API (Gemini Nano)** | **Chosen.** Stable API, real language understanding, zero model bytes in the APK, the system manages updates and memory. Its only limit is device support, and the rules cover the rest. |
| MediaPipe / LiteRT-LM with Gemma 3 bundled or downloaded by Stash | Works on more phones, but Stash would ship or host a 0.5–2 GB model, manage RAM and GPU itself, and be slow on mid-range phones. Too heavy for a link saver. |
| MediaPipe Text Embedder (e.g. a small sentence encoder) comparing links to category names | Small and runs everywhere, but category names like "Reading" or "Dev" are too short to embed well, so it rarely beats the keyword rules, and the model file still has to ship in the APK. |
| ML Kit GenAI Embeddings | Still alpha, and the same device list as Gemini Nano, so it adds nothing the Prompt API doesn't. |
| A custom TFLite text classifier | Needs labelled training data and only knows fixed categories, but Stash's categories are yours to create and rename. |

Everything sits behind the `LinkClassifier` interface (`feature/save/domain`), so a bring-your-own
provider can be added later as one more implementation.

## Tech

Kotlin, Jetpack Compose with Material 3 Expressive, Navigation 3, Dagger Hilt, Room, DataStore,
OkHttp and jsoup. Clean Architecture with MVVM, packaged by feature:

```
io.github.tanmayvaity.stash
├── core/                 designsystem, database, model, common (+ their DI modules)
├── navigation/           routes, back stack and the app scaffold
└── feature/
    ├── links/            home list, filters, search, copy and share
    ├── save/             save screen, link parsing, previews, LinkClassifier
    ├── quicksave/        share-sheet target
    ├── categories/       categories and site rules
    ├── settings/         preferences (DataStore)
    ├── ai/               on-device model (Gemini Nano through ML Kit)
    └── backup/           export and import
```

Each feature has `domain` (pure Kotlin: models, repository interfaces, use cases), `data`
(implementations and its own Hilt module) and `presentation` (Compose screens and ViewModels).
See [CLAUDE.md](CLAUDE.md) for the rules and the commit convention.

## Build

Requires JDK 17 or newer and the Android SDK (compileSdk 36). minSdk is 31 (Android 12). The build tools match memories-android: AGP 9.0.0, Gradle 9.3.0 and Kotlin 2.3.0.

```
./gradlew assembleDebug testDebugUnitTest
```

Unit tests run on the JVM; Compose screens and Room are tested with Robolectric.

## License notes

Roboto Flex is bundled under the SIL Open Font License, see [licenses/RobotoFlex-OFL.txt](licenses/RobotoFlex-OFL.txt).
