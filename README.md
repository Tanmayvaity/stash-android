# Stash for Android

A link saver: save links from anywhere, keep them sorted into categories, and copy or share them fast.
Everything stays on your phone. There is no account and no server.

## Features

- **Save links** by pasting them, from a copied link Stash offers when you open it, or with
  **Save to Stash** in any app's share sheet (a quick sheet that saves without leaving the app).
- **Auto-sort** puts each link in a category. Site rules come first (`youtube.com` goes to Videos),
  then the link's site, title and page text are matched against each category. You can turn it off,
  or ask to confirm the category every time.
- **Previews**: title, description and reading time are fetched from the page. Tracking tags such as
  `utm_` are removed, and duplicates are flagged.
- **Browse** links grouped by Today, Yesterday, This week and Earlier, filter by category and search.
- **Copy and share** as a plain URL, Markdown, or title and URL, optionally with the category.
- **Categories** with pastel colours and icons, plus editable site rules.
- **Export and import** as JSON (full backup), CSV, or browser bookmarks HTML. Imports also accept
  bookmarks exported from Chrome, Firefox or Safari.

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
    └── backup/           export and import
```

Each feature has `domain` (pure Kotlin: models, repository interfaces, use cases), `data`
(implementations and its own Hilt module) and `presentation` (Compose screens and ViewModels).
See [CLAUDE.md](CLAUDE.md) for the rules and the commit convention.

## Build

Requires JDK 21 and the Android SDK (compileSdk 37.2). minSdk is 31 (Android 12).

```
./gradlew assembleDebug testDebugUnitTest
```

Unit tests run on the JVM; Compose screens and Room are tested with Robolectric.

## License notes

Roboto Flex is bundled under the SIL Open Font License, see [licenses/RobotoFlex-OFL.txt](licenses/RobotoFlex-OFL.txt).
