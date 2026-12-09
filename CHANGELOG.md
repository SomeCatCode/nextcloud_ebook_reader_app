# Changelog

🇬🇧 **English** | [🇩🇪 Deutsch](CHANGELOG.de.md)

All notable changes to this app are documented in this file. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), the versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## 1.0.6 – 2026-12-09

### Added
- **Reader: more text settings.** The reader settings have these new options for books with text: font (font of the book, serif, sans-serif), line spacing, side margin and text colour. The same options are in "Settings" as defaults for all books.
- **Reader: theme "Black".** The theme "Black" shows light text on a black background.
- **Reader: settings for the text layout.** The reader settings have these new options for books with text: justified text, hyphenation, paragraph spacing, first-line indent, word spacing and letter spacing. Paragraph spacing and first-line indent can keep the value of the book.
- **Reader: more colour options.** The option "Replace book colours on the light theme too" replaces fixed colours of the book on the theme "Light". The option "Images on dark themes" dims or inverts the images of a text book on the themes "Dark" and "Black". Comics are not changed.
- **Reader: turn pages with the volume keys.** The reader settings have the switch "Turn pages with the volume keys". Volume down opens the next page, volume up opens the previous page. While the app reads aloud, the volume keys change the volume.
- **Reader: page in the position.** The menu of the reader shows the chapter, the page and the percent, for example "Chapter 3 · Page 41 of 280 · 15 %". In the layout "Scrolling" and in a long strip a short note shows the same position while you scroll. A text book counts pages of equal text length, so the page does not change with the font size.

### Fixed
- **Reader: readable text on the dark themes and the theme "Sepia".** Some books set a fixed text colour, for example black. On the dark theme this text was black on a dark background. On the themes "Dark", "Black" and "Sepia" the reader now replaces the text colours and the background colours of the book with the colours of the theme. A text colour of your own also replaces the colours of the book. The theme "Light" still shows the colours of the book.
- **Reader: next chapter in the layout "Scrolling".** The layout "Scrolling" shows one chapter. At the end of the chapter the reader did not go to the next chapter. Now a swipe past the end of the chapter opens the next chapter. A swipe past the start of the chapter opens the previous chapter. A tap still opens the menu.
- **Comics: long strip switched on in an open comic.** When you switched on "Long strip (webtoon)" in an open comic, a swipe opened the menu and the strip did not scroll. Now the strip scrolls at once.
- **Reader: error at the end of the book in the layout "Scrolling".** In the layout "Scrolling" a swipe past the end of the last chapter showed the error "The book could not be opened". The same error occurred at the start of the first chapter. Now the reader stays at this position.
- **Reader: 100 % at the end of the book.** The reader calculated the progress from the top of the screen. On the last page the progress stayed below 100 %. Now the progress is 100 % when the end of the book is on the screen.
- **Reader: last page in the long strip.** The long strip showed the page at the top of the screen. At the end of a comic the reader showed the page before the last page and less than 100 %. Now the reader shows the last page and 100 % when the end of the long strip is on the screen.
- **Reader: page and percent with a long chapter name.** A long chapter name cut the page and the percent from the position text. Now the reader cuts the chapter name. The page and the percent always stay visible.

## 1.0.5 – 2026-12-04

### Added
- **Note about the Nextcloud app "E-Book Reader".** A Nextcloud account needs the app "E-Book Reader" on the server. The dialog "Add account" now names this requirement below the field "Server address". The new button "Show in the Nextcloud App Store" opens the page of the app (`https://apps.nextcloud.com/apps/ebookreader`) in the browser. If the app is missing on the server or is too old, the button is directly next to the error message. Local folders still need no server. All 12 languages have the new texts.

### Changed
- **Changelog in English and German.** `CHANGELOG.md` is now in English. `CHANGELOG.de.md` is the German version. The entries from version 1.0.1 are available in both languages, older entries in German only. The GitHub release uses the English text. Google Play gets the "What's new" text in English (`en-US`) and German (`de-DE`). The text now ends at the last complete sentence within 495 characters. Before, it ended in the middle of a word.
- **Dependabot for security updates only.** `.github/dependabot.yml` sets `open-pull-requests-limit: 0`. Dependabot does not open weekly version PRs anymore. Security PRs continue to come. Dependabot opens them against `main`.
- Reader bundle: `vite` 8.4.0 and `vitest` 5.1.2.
- GitHub Actions updated: `actions/setup-java` 6.3.0, `actions/setup-node` 7.1.0, `gradle/actions/setup-gradle` 6.4.1, `actions/upload-artifact` 7.0.2, `softprops/action-gh-release` 3.0.4.
- **Privacy policy extended (12 languages, as of 25 November 2026).**
  - New: paragraph "Read aloud". The app passes the text that it reads aloud to the text-to-speech engine of the device. Depending on the voice, the provider of the text-to-speech engine processes the text on the device or on its servers.
  - New: paragraph about the links to Google Play and to the Nextcloud App Store. The app opens these pages only after a tap and sends no data when it does so.
  - New: a deactivated account keeps all data on the device.
  - The heading gives the store name "Ebook Reader for Nextcloud" in the related language.
- **Outdated store texts removed.** `fastlane/metadata/android/` contained old store texts with the name "SomeCat Reader". No tool used them. The folder now contains only the app icon and the feature graphic.
- **CI runs less often.** The CI now starts only for a pull request to `main` and on request (Actions → CI → "Run workflow"). Pushes and pull requests to `dev` do not start a run anymore. The release workflow continues to check each tag. The debug APK is now built in a run on request.
- **Tests do not download the Android runtime themselves anymore.** Robolectric downloaded a file from Maven Central during the tests. Maven Central often answered with HTTP 429, and then all Robolectric tests failed. Now Gradle downloads the file (`android-all-instrumented`) and stores it in the Gradle cache. Robolectric runs in offline mode. Gradle first asks the mirror of Maven Central at Google (`maven-central.storage-download.googleapis.com`) and only then Maven Central.
- **README and documentation checked and corrected.**
  - README: name "Ebook Reader for Nextcloud", links to [Google Play](https://play.google.com/store/apps/details?id=com.somecatcode.ebookreader) and to the [Nextcloud App Store](https://apps.nextcloud.com/apps/ebookreader), more features, 12 languages. The section "Voraussetzungen" (requirements) says that a Nextcloud account needs the Nextcloud app "E-Book Reader" on the server.
  - README: Node.js 24 instead of 22. The example for `appVersionCode` now follows the formula (1.2.3 → `1020399`).
  - `docs/RELEASING.md`: the real procedure with the branch `release/X.Y.Z`, two pull requests and an annotated tag. The variables of the environment `play` have priority: a tag uploads a draft to the internal test.
  - `docs/PLAY-STORE.md` and `docs/PLAY-CONSOLE-LEITFADEN.md`: note about the current status, store name, 12 languages, server app from 1.0.0. The instruction "App access" for the reviewers now says clearly that only the server address belongs in the field.

## 1.0.4 – 2026-11-23

### Changed
- **Clear hint in the field "Server address".** Below the field, the app now shows: "Only the server address. You enter user name and password later in the browser." If the input looks like a user name or a password, the app does not start a sign-in. The app then explains what belongs in the field. The app detects this from spaces, from an `@` or from an address without a dot. `localhost` and IP addresses stay permitted. Reason: during the review by Google Play, the reviewers had entered the sign-in data into this field.

### Fixed
- **Language selection in the Play version.** Google Play installed only the languages of the device from the app bundle. Thus a different language in Settings → "Language" continued to show the old language. The app bundle now contains all 12 languages in each installation.

## 1.0.3 – 2026-11-11

### Added
- **Rate the app and share the app.** The settings have two new entries below "About". "Rate the app" opens the page of the app in Google Play. If Google Play is not installed, the app opens the page in the browser. "Share the app" opens the share menu of Android with a short text and the link to the app in Google Play.

### Fixed
- **Edge-to-edge display without deprecated APIs.** For 1.0.2, Google Play reported three APIs that Android 15 does not support anymore: `Window.setStatusBarColor`, `Window.setNavigationBarColor` and `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`. The calls came from `enableEdgeToEdge()` of the AndroidX library. The app does not use this function anymore. The app theme now makes the status bar and the navigation bar transparent. From Android 11, the content can extend into each camera cutout (`always` instead of `shortEdges`). On Android 8 and 9, the navigation bar stays semi-transparent dark.
- **Status bar icons easy to read.** The icons in the status bar and the navigation bar now follow the theme of the app, not the theme of the system. Before, the icons were almost invisible when the system was set to dark and the app was set to light.

## 1.0.2 – 2026-11-06

### Changed
- **Account management is clearer.** Each account now has a switch for "Active" instead of the buttons "Activate" and "Deactivate". Edit (sign in again), sync and remove are now icons. The icons always have the same position, independent of the state of the account. The status is a colored label next to the account name: green for "Connected", red for problems. During the synchronization, the icon rotates. For a deactivated account, sync is not available. The introduction describes the switch.

## 1.0.1 – 2026-11-06

### Added
- **Four new languages:** The app is now also available in Italian, Portuguese (Brazil), Korean and Chinese (Simplified). The languages are in Settings → "Language" and in the Android settings below "App languages". The privacy policy and the Play Store texts are also available in these languages. Portuguese from Portugal shows the Brazilian texts. Chinese (Traditional) continues to show English.
- **Deactivate an account.** In the account management, each account has the button "Deactivate". A deactivated account stays stored: sign-in, books, reading progress, highlights and downloads are kept. The library hides the books, shelves and series of the account, and the app does not synchronize the account. The account switcher in the library shows only active accounts. If all accounts are deactivated, the library shows a hint with a link to the account management. "Activate" shows the books again and immediately starts a synchronization. The downloads view continues to show the downloads of deactivated accounts, so that you can manage the storage space. New database version 6 (migration 5→6, all existing accounts stay active).

### Changed
- The introduction (Settings → "Introduction") now explains "Deactivate" for accounts. The Play Store texts mention read aloud, comics as a long strip and the deactivation of accounts. They recommend the server app from version 1.0.0 instead of 0.7.0.

## Older versions

The entries for the versions before 1.0.0 are available in German only: see [CHANGELOG.de.md](CHANGELOG.de.md).
