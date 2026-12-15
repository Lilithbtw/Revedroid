<p align="center">
  <img src="docs/icon/revedroid_icon_rounded.svg" width="128" height="128" alt="The Revedroid icon: a rocket lifting off from a cloud above a blue planet">
</p>

<h1 align="center">Revedroid</h1>

<p align="center">
  An Android client for <a href="https://cloudreve.org">Cloudreve</a> v4 that gets through Cloudflare.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/transware-%F0%9F%8F%B3%EF%B8%8F%E2%80%8D%E2%9A%A7%EF%B8%8F-F5A9B8?labelColor=5BCEFA" alt="Transware">
  <a href="https://github.com/Lilithbtw/Revedroid/stargazers"><img src="https://img.shields.io/github/stars/Lilithbtw/Revedroid?style=flat&logo=github&color=F5A9B8" alt="GitHub stars"></a>
  <a href="https://github.com/Lilithbtw/Revedroid/releases/latest"><img src="https://img.shields.io/github/v/release/Lilithbtw/Revedroid?filter=!*-fdroid" alt="Latest release"></a>
  <a href="https://github.com/Lilithbtw/Revedroid/actions/workflows/ci.yml"><img src="https://github.com/Lilithbtw/Revedroid/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0--or--later-blue.svg" alt="License: AGPL v3+"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84.svg?logo=android&logoColor=white" alt="Android 10+">
</p>

<p align="center">
  <a href="https://github.com/Lilithbtw/Revedroid/releases/latest"><img src="https://img.shields.io/badge/Download-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK"></a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#features">Features</a> ·
  <a href="#download">Download</a> ·
  <a href="#how-connecting-works">Connecting</a> ·
  <a href="#compile-from-source">Build</a> ·
  <a href="#contributing">Contributing</a>
</p>

Revedroid is an Android client for [Cloudreve](https://cloudreve.org) v4. You sign in to your Cloudreve server from your phone and get at your files there: browse folders, upload and download, make share links, empty the trash. It's written in Kotlin with Jetpack Compose and Material 3.

## Why it exists

A lot of Cloudreve servers sit behind Cloudflare, and Cloudflare likes to block anything that doesn't act like a browser. That's the case Revedroid was built for. When Cloudflare wants a check, the app shows it to you in a WebView and holds on to the session afterwards, so you aren't solving it every time you open the app.

## Screenshots

| Files | Photos | Selecting | Moving |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/files.png" width="200" alt="The My files list"> | <img src="docs/screenshots/grid.png" width="200" alt="A folder of photos in the grid layout"> | <img src="docs/screenshots/selection.png" width="200" alt="Three photos selected, with the Move, Download and Delete bar at the bottom"> | <img src="docs/screenshots/move.png" width="200" alt="Choosing the folder to move the selected items to"> |

| Share from any app | Choose a folder | Upload progress | Share links |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/share-sheet.png" width="200" alt="Revedroid in the Android share sheet"> | <img src="docs/screenshots/save-to.png" width="200" alt="Choosing the folder for two shared files"> | <img src="docs/screenshots/upload-notification.png" width="200" alt="The upload progress notification with a Cancel button"> | <img src="docs/screenshots/shares.png" width="200" alt="The Shares tab with expiry dates"> |

| New share link | Settings | App lock | Dark theme |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/share-link.png" width="200" alt="Choosing how long a new link lasts and whether it needs a password"> | <img src="docs/screenshots/settings.png" width="200" alt="Settings with two accounts and the app lock"> | <img src="docs/screenshots/lock.png" width="200" alt="The passcode screen"> | <img src="docs/screenshots/grid-dark.png" width="200" alt="The photo grid in the dark theme"> |

<sub>Taken on Android 16 in the emulator, talking to a local Cloudreve 4.19 server full of generated sample files.</sub>

## Features

### Signing in

- Sign in with your password, including Cloudreve's login captchas (image, reCAPTCHA, Turnstile, and Cap) and two-factor codes.
- Sign in to several accounts, on the same server or on different ones, and switch between them from Settings or the connect screen.
- Your tokens are encrypted with an Android Keystore AES-GCM key, and the app refreshes them before they expire.

### Files

- Browse files as a list or a grid, with thumbnails, breadcrumbs, sorting, search, pull-to-refresh, and pagination.
- Create folders, rename items, move them to the trash, and download files through the system DownloadManager.
- Long-press to select several items. A bar at the bottom moves, downloads or deletes them all at once, or restores and deletes them in the trash.
- Move files and folders to another folder with a folder picker.
- Tap a photo, video, song, or PDF to open it in the app, with pinch-to-zoom for photos and PDFs. Other files open in another app, and every file's menu has an "Open with" entry for choosing the app yourself.
- Restore items from the trash, delete them permanently, or empty the trash.

### Uploads

- Uploads run in the background with a progress notification and a Cancel button, so you can leave the app while they finish.
- Share files from any app to Revedroid. It asks which folder to upload them to, remembers the last folder you used, and uploads in the background. Shared text becomes a `.txt` file.
- Upload in chunks to `local` and `remote` (slave node) storage policies, and to any policy running in relay mode.

### Share links

- Create share links that never expire or expire after an hour, a day, a week or a month, with an optional password.
- Want one link for several items? Select them and tap Share. Cloudreve can only link a single file or folder, so Revedroid copies the items into a new folder (or moves them, if you'd rather) and links that.
- The Shares tab lists your links with their expiry dates, view counts and remaining downloads, and you can copy, send, open or delete each one from there.

### Privacy and settings

- Lock the app with a 4 to 8 digit passcode, optionally unlocked with your fingerprint or face, and choose how long the app can stay in the background before it locks again.
- Hide the app's content from screenshots and the recent apps screen.
- See your storage usage, choose a theme, use Material You dynamic color, set the default expiry for new links, clear cached files, sign out, or switch servers from Settings.

## Download

Grab the latest APK from the [releases tab](https://github.com/Lilithbtw/Revedroid/releases) and install it on your phone. Android may ask you to allow installs from your browser or file manager first.

Every version comes out as two releases:

| Release | APK | Updates |
|---|---|---|
| `vX.Y.Z` | `revedroid-vX.Y.Z.apk` | Updates itself from GitHub |
| `vX.Y.Z-fdroid` | `revedroid-vX.Y.Z-fdroid.apk` | No updater and no permission to install apps; update through F-Droid or by hand |

Both use the same package name and the project's release key, so you can switch between them, and each release installs over the last one with your sign-in and settings intact. No need to uninstall first.

## Updating

Revedroid checks GitHub for a new release when you open it (twice a day at most) and offers to install it. You can also check yourself under Settings, then Updates and about. The update downloads inside the app and Android installs it over the current version, so you stay signed in. The first time, Android will ask you to let Revedroid install apps. After you allow that once, updating is just a tap on "Update".

The version comes from the release tag: `v0.1.3` becomes version 0.1.3, version code 1003. Up to v0.1.2, every release reported itself as 0.1.0 (code 1), so neither Android nor update tools could tell them apart. Starting with v0.1.3, each release has a higher version code than the one before, and v0.1.3 installs over any earlier release.

Debug builds use the package name `app.revedroid.debug` and show up as "Revedroid Debug", so you can have one installed next to the release app. They don't update themselves (neither does the F-Droid build).

## How connecting works

Type in your server address. Leave out the scheme and Revedroid assumes HTTPS. Paste a full `/api/v4` URL and it strips the suffix for you; servers installed under a sub-path keep their path.

Then the app checks whether it can reach the server:

| What the server does | What Revedroid does |
|---|---|
| Answers normally | Connects right away |
| Shows a Cloudflare challenge | Opens the challenge in a WebView so you can pass it, then retries with backoff until the server answers |
| Blocks the request outright (error 1020, for example) | Tells you so, and gives you a key you can allow in Cloudflare |
| Keeps challenging the app after you pass the check | Gives you the same key |

Once it's through, the app signs you in, or skips straight to your files if it still has a valid session for that server.

### If Cloudflare still won't let the app in

When the Cloudflare check fails, Revedroid makes a random key for that server: 12 to 24 digits and symbols, no letters. The connect screen shows it as a header, with buttons to copy it:

```
X-Bypass-Revedroid: 4@7|-9$%2*_81
```

From then on, every request to that server carries the header and the User-Agent `Revedroid/<version>` instead of the WebView's. The key is only sent over HTTPS and only to that server's own address; if a request is redirected to another host or to plain HTTP, the key is left off. On an `http://` address the app doesn't make a key at all.

If you run the server, add a custom rule in Cloudflare (Security, then Security rules; in older dashboards, Security, then WAF, then Custom rules). "Copy rule" copies an expression like this one, with your key in it:

```
(http.user_agent contains "Revedroid" and any(http.request.headers["x-bypass-revedroid"][*] eq "4@7|-9$%2*_81"))
```

Set the action to Skip and choose what to skip: the remaining custom rules, and any managed rules, rate limiting rules, or Super Bot Fight Mode that challenge the app. Then tap Retry in the app. A rule can't skip the free plan's Bot Fight Mode, so if that's what blocks the app, turn it off. Anyone who has the key can skip those checks too, so keep it to yourself. Every server gets its own key, and the keys are encrypted with the same Android Keystore key as your sign-in tokens.

The Cloudflare clearance cookie lives in the WebView's cookie manager, which the app's HTTP client shares, so it survives restarts. Requests also send the WebView's User-Agent, since Cloudflare ties clearance to it. If the clearance runs out while you're using the app, Revedroid brings the verification screen back and reloads what you were looking at.

## Not supported yet

- Direct uploads to third-party object storage (S3, OSS, COS, OneDrive, and similar) when relay mode is off.
- Passkey, SSO, and OAuth sign-in, registration, and password reset.
- Copying files, previews for text and office documents, editing existing share links, WebDAV, and offline downloads.
- Uploads keep going in the background, but they don't resume if Android stops the app or the phone restarts.
- Uploading a file to a folder that already has a file with that name fails; the app doesn't rename or replace it.

## Compile from source

You need JDK 17 and the Android SDK with compileSdk 37.2. The app runs on Android 10 (API 29) and up.

```sh
git clone git@github.com:Lilithbtw/Revedroid.git
cd Revedroid
./gradlew :app:assembleGithubDebug
```

The APK is written to `app/build/outputs/apk/github/debug/app-github-debug.apk`. You can also open the project in Android Studio.

The version name comes from the newest `v*` tag in your checkout. Pass `-PrevedroidVersion=1.2.3` to set it yourself.

To run the unit tests (URL handling, ping, Cloudflare detection and the bypass header, version comparison, passcode hashing, request building, and parsing of share and trash listings):

```sh
./gradlew :app:testGithubDebugUnitTest
```

<details>
<summary><b>Release builds</b></summary>

<br>

`./gradlew :app:assembleRelease` builds and signs both flavors, at `app/build/outputs/apk/github/release/app-github-release.apk` and `app/build/outputs/apk/fdroid/release/app-fdroid-release.apk`. Signing values come from a local `keystore.properties` file, which looks like this:

```properties
storeFile=revedroid-release.jks
storePassword=…
keyAlias=revedroid
keyPassword=…
```

Neither the keystore nor this file is committed, and `.gitignore` excludes both. You can also set `REVEDROID_KEYSTORE_PATH`, `REVEDROID_KEYSTORE_PASSWORD`, `REVEDROID_KEY_ALIAS`, and `REVEDROID_KEY_PASSWORD` as environment variables. If neither source is set, the release APK is built unsigned.

> [!WARNING]
> Back up the keystore. Android only accepts updates signed with the same key, so if you lose it, everyone who has the app installed has to uninstall it before they can upgrade.

</details>

<details>
<summary><b>F-Droid build</b></summary>

<br>

The app has two product flavors. `github` is the default and includes the in-app updater. `fdroid` leaves it out: it doesn't request `REQUEST_INSTALL_PACKAGES`, doesn't register the install receiver, and never checks GitHub for releases. Neither flavor uses Google Play services or Firebase, and neither APK includes the dependency metadata block that Google Play encrypts and F-Droid rejects.

F-Droid builds the `fdroid` flavor from a release tag:

```sh
./gradlew :app:assembleFdroidRelease -PrevedroidVersion=1.2.3
```

In F-Droid metadata, that's `gradle: [fdroid]` on each build entry. Without a keystore, the APK is written unsigned to `app/build/outputs/apk/fdroid/release/app-fdroid-release-unsigned.apk`.

</details>

<details>
<summary><b>Code style</b></summary>

<br>

Kotlin is checked with [ktlint](https://github.com/pinterest/ktlint), using the `ktlint_official` style defined in `.editorconfig`:

```sh
./gradlew ktlintCheck     # report problems
./gradlew ktlintFormat    # fix what can be fixed automatically
```

</details>

<details>
<summary><b>Continuous integration</b></summary>

<br>

| Workflow | Runs on | Purpose |
|---|---|---|
| `ci.yml` | pushes to `main`, pull requests | ktlint, Android lint (results go to code scanning), unit tests, and a debug APK artifact. A separate job builds the unsigned F-Droid release APK, and fails if it depends on Google Play services or Firebase or can install apps |
| `codeql.yml` | pushes to `main`, pull requests, weekly | CodeQL `security-extended` analysis of the Kotlin code |
| `release.yml` | CI passing on a push to `main` that changes more than Markdown, tags matching `v*` | Creates the next patch tag, builds the signed GitHub and F-Droid APKs with that version, checks the F-Droid APK again, and publishes them as two GitHub releases, `vX.Y.Z` and `vX.Y.Z-fdroid` |
| `dependabot-auto-merge.yml` | Dependabot pull requests | Enables auto-merge for patch and minor updates |

Dependabot checks Gradle dependencies, including `gradle/libs.versions.toml`, and GitHub Actions each week. Related libraries are grouped, so Kotlin and its compiler plugins update together.

To set up a fork or a new repository:

1. Add the secrets `REVEDROID_KEYSTORE_BASE64` (the output of `base64 -w0 revedroid-release.jks`), `REVEDROID_KEYSTORE_PASSWORD`, `REVEDROID_KEY_ALIAS`, and `REVEDROID_KEY_PASSWORD` under Settings, then Secrets and variables, then Actions.
2. Turn on "Allow auto-merge" under Settings, then General. Add a branch ruleset on `main` that requires the `ktlint`, `Android lint, tests & build`, `F-Droid build`, and `Security analysis (Kotlin)` checks. Dependabot pull requests then merge only after those pass. Major version bumps are never merged automatically.
3. Code scanning results appear under Security, then Code scanning. On private repositories, this needs GitHub Advanced Security.

The ktlint engine version (`ktlintEngine` in the version catalog) is not a normal dependency, so Dependabot doesn't update it. Update it by hand when the Gradle plugin changes.

</details>

<details>
<summary><b>Project layout</b></summary>

<br>

```
data/api     Retrofit interface and models for /api/v4 (envelope: code, data, msg)
data/net     Cookie jar shared with the WebView, Cloudflare detection, auth and token refresh
data/repo    Ping, auth, files, share links, downloads
data/store   DataStore settings, the encrypted accounts, passcode and app lock
data/upload  Upload queue and the foreground service with its notification
data/update  Release check and in-app install
ui/connect   Server entry, saved accounts, and the ping and challenge state machine
ui/challenge Cloudflare WebView
ui/login     Sign-in, two-factor, and captcha widgets
ui/files     File browser, selection bar, folder picker, sheets, and dialogs
ui/shares    Share link list
ui/share     "Save to" screen for files shared from other apps
ui/lock      Passcode screen and biometrics
ui/viewer    In-app viewer for photos, videos, audio, and PDFs
ui/account   Settings: profile, storage, accounts, security, appearance, updates
ui/update    Update prompt and download progress
ui/navigation  Navigation graph
ui/components  Shared error and permission helpers
ui/theme     Material 3 theme and dynamic color
```

The launcher icon's editable SVG sources and a 512 px PNG for app stores are in `docs/icon`.

</details>

## Contributing

Bug reports and pull requests are welcome on [GitHub](https://github.com/Lilithbtw/Revedroid/issues). Before you open a pull request, run `./gradlew ktlintCheck :app:testGithubDebugUnitTest`. CI runs the same checks, plus Android lint and the F-Droid build. If you're reporting a connection problem, mention your Cloudreve version and whether the server is behind Cloudflare.

If Revedroid is useful to you, a star on GitHub helps other people find it.

## License

Revedroid is free software, licensed under the [GNU Affero General Public License v3.0](LICENSE) or, at your option, any later version. It comes with no warranty. See [LICENSE](LICENSE) for the full terms.
