# Braine

An offline Android brain-training app. Nine short games, a daily workout and progress charts, all
computed on the device.

> [!IMPORTANT]
> **This is a self-hosted template, not a hosted service.**
>
> I built Braine for my own use and publish the source so you can run your own copy.
>
> - There is **no public instance**, no sign-up, and no account you can use.
> - I **do not provide** credentials, API keys, or access to anything of mine.
> - I **do not publish an APK** for general use. You build the app yourself.
> - It is provided **as-is**: no uptime, support, or update guarantee.
>
> Braine is fully offline, so there is nothing to connect. Build it, install it, use it.

**Status:** personal project. Android only. No network code, no accounts, no analytics.

## What's inside

| Game | Trains | How it ramps up |
|---|---|---|
| N-Back | Working memory | 1-back → 2-back → 3-back…, faster pace within each N |
| Digit Span | Short-term memory | +1 digit per level, faster display |
| Reverse Span | Working memory (manipulation) | Recall digits backwards, +1 digit per level |
| Sequence | Visuospatial memory | Longer sequences, 3×3 → 4×4 → 5×5 grid |
| Pattern Grid | Visual memory | More tiles, grid grows up to 7×7 |
| Word Recall | Verbal memory | Longer word lists |
| Mental Math | Processing / working memory | Harder problems; from level 6 the problem hides and must be held in mind |
| Color Clash | Attention / inhibition | More colours, less time, rule switching from level 5 |
| Pairs | Visual memory | More pairs, shorter preview, fewer allowed misses |

Every session starts at level 1 (or "skip ahead" to near your best) and levels up on success; three
lives per session. Difficulty (Easy / Normal / Hard) scales timing and the score multiplier.

Also included: daily streak, daily goal, a daily three-game workout, progress charts, per-skill
levels and an optional daily reminder.

## Architecture

```
Android app ──► local storage on the device
```

- Kotlin, Jetpack Compose, dark theme.
- No backend, no Firebase, no HTTP client.
- All progress stays in app-private storage and is removed when you uninstall.

## Requirements

| | Required | Notes |
|---|---|---|
| JDK | 17 | Bundled with Android Studio |
| Android Studio | Latest stable | Or the command-line SDK |
| Android device | 8.0+ (`minSdk` 26) | `targetSdk` 35 |
| Gradle | 9.3 | Wrapper included |

## Build and install

```bash
git clone https://github.com/muthhukumar/braine-oss.git
cd braine-oss

# Optional but recommended: give your build its own identity.
# Edit app/build.gradle.kts and change:
#   applicationId = "com.braine.app"
# to something you own, e.g. "com.yourname.braine".

./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

For a release build signed with **your** key, create a git-ignored `keystore.properties`:

```properties
storeFile=your-release.keystore
storePassword=…
keyAlias=…
keyPassword=…
```

then run `./gradlew assembleRelease`.

If you keep the original `applicationId` and a build signed with a different key is already
installed, Android refuses the update (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Uninstall the old app
or change the `applicationId`.

## Configuration

There is none. The app has no settings that point at a server, and no build-time secrets.

App name and icon live in `app/src/main/res/values/strings.xml` and `app/src/main/res/mipmap-*`.
Change them if you distribute your build, so people do not confuse it with mine.

## Data ownership

- **You own your data.** It lives only on your device.
- Uninstalling the app deletes it. There is no cloud backup and no export, so treat a reinstall as a
  reset.
- Nothing is sent anywhere. The app makes no network calls.

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Same app ID, different signing key | Uninstall the old app or change `applicationId` |
| Gradle sync fails | Wrong JDK selected | Android Studio → Settings → Build Tools → Gradle → Gradle JDK → 17 |
| `SDK location not found` | No SDK path | Open the project in Android Studio once, or add `sdk.dir` to `local.properties` |
| Reminders do not fire | Battery optimisation | Allow the app to run in the background in system settings |

## License

MIT. See [LICENSE](LICENSE).

The license covers the code. If you publish your own build, please use a different app name and
icon so users do not confuse it with mine.

## Security

This is a personal project published as a template. There is no server and no secret to protect.
If you find a security problem in the code, please report it privately with GitHub's
[private vulnerability reporting](../../security/advisories/new) rather than in a public issue.

## Contributing

This is a personal project published as a template. **I am not accepting pull requests or feature
requests**, and issues are not monitored. Fork it and make it your own. That is what it is for.
