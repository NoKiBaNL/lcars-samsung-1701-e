# Security

## Report a problem

Use [private vulnerability reporting](https://github.com/NoKiBaNL/lcars-samsung-1701-e/security/advisories/new) if it is available, or open an issue without details and ask for contact.

## Changes after the review

**1.6.0** gets the weather from MET Norway instead of Open-Meteo, whose free service does not allow paid apps. The name of a place goes to the map service of the phone. Redirects are still refused and the size of an answer is still limited, now to 1 MB. The app keeps only the few numbers it shows. A test with 40,000 damaged answers gives no crash. The scans were repeated without new findings.

**1.5.0** is a second review of all code. The scans gave no new findings. Solved:

- After power saving ended, the lively wallpaper could take up to 9 minutes to move again. Now it takes 5 seconds.
- A wallpaper refused by the phone, for example one managed by an employer, was reported as set. A refusal during a change of colours is now handled as well.
- After an update with a new sound, that sound could not be added.
- Two quick taps on a save button could leave two files.
- Reading the calendar for the widgets happened on the main thread.
- Moving parts of the app kept drawing at full speed while scrolled off the screen.
- Android was asked 30 times a second whether power saving was on. Now this happens once in two seconds.

**1.4.0** adds a lively moving wallpaper and pictures for the side panel and dock. There are no new permissions or connections. The light never changes the brightness of the whole screen by more than 0.3% per image, so nothing flashes. The scans were repeated without new findings.

**1.3.0** adds colours, Red Alert, quick panel buttons, an icon search, four icon apps and a watch face. Only Android itself can connect to the buttons. The icon search looks at the names of apps with a screen of their own, without the permission to see all apps, and the list leaves the phone only when the user shares it. The icon apps and the watch face ask for no permissions, and the watch face contains no code. The watch face passed the official format validator. The scans were repeated: the only notes are the ones below and warnings about the build tools, which run on your own computer with fixed input.

**1.2.0** adds access to contacts and the role for caller ID, both off until the user asks for them. The service accepts only Android itself, lets every call through before it does anything else, stores nothing about calls and hides names on a locked screen. The scans were repeated without new findings.

## Review of version 1.0.1

Date: 29 December 2026. The whole source was read, and scanned with mobsfscan, Semgrep, Bandit, Ruff, detect-secrets and all warnings of the Java compiler. No open vulnerabilities are known.

### OWASP Mobile Top 10 (2024)

| Risk | Result |
| --- | --- |
| M1 Improper credential usage | The app has no accounts, passwords or keys. Signing keys are kept out of the repository by `.gitignore` |
| M2 Inadequate supply chain security | No libraries. Fixed version of the Android Gradle plugin, and a checksum for Gradle. See the open points |
| M3 Insecure authentication or authorization | There is nothing to log in to. Widgets, torch and refresh are closed to other apps. The wallpaper and screen saver accept only Android itself |
| M4 Insufficient input or output validation | Answers from the internet are limited in size and checked before use. Tested with 60,000 damaged answers without a crash. No WebView, SQL or shell in the app |
| M5 Insecure communication | HTTPS only. Unencrypted traffic and redirects are refused |
| M6 Inadequate privacy controls | The app does not ask for the location. Appointments stay on the phone and never show on the lock screen. See [PRIVACY.md](PRIVACY.md) |
| M7 Insufficient binary protections | Accepted: the code is public, so hiding it has no use |
| M8 Security misconfiguration | No backup, no debug mode in a release, PendingIntents cannot be changed, protection against task hijacking |
| M9 Insecure data storage | Only the place and the last weather are kept, in the private storage of the app |
| M10 Insufficient cryptography | The app does no encryption of its own. HTTPS comes from Android |

### OWASP Top 10 for web applications (2025)

This list is meant for websites and servers, which this project does not have. The parts that do apply are covered above: access control (M3), configuration (M8), supply chain (M2), cryptography (M10), injection (M4) and errors (every failure gives a message and keeps the old data). There is no log on purpose, so nothing private can end up in one.

### Found and solved in 1.0.1

- The agenda widget could be placed on the lock screen, where anyone could read the appointments.
- A lost connection while choosing a place removed the old place and its weather.
- A slow weather answer could be stored under the name of a new place.
- Redirects of the weather service were followed.
- On a phone held on its side, the wallpaper was made in the wrong direction.
- Refusing access to the calendar opened the settings without being asked.

### Notes from the scanners that are left on purpose

- **No certificate pinning, root detection, attestation or screenshot block.** These protect banking apps and the like. This app has only public weather and a list you put on your own home screen.
- **Simple random numbers.** They only choose which block of the wallpaper dims.
- **Subprocess and HTML in the tools.** The tools run on your own computer, use fixed commands without a shell and write SVG, not web pages.

### Open points

- The app has not been tested on a real phone, and Android Lint has not run yet. Run `./gradlew lint` before a release.
- Android Studio downloads the Android Gradle plugin. To fix the checksums of everything it downloads, run `./gradlew --write-verification-metadata sha256 lint assembleRelease` once and commit the result.
- `gradle/wrapper/gradle-wrapper.jar` was made by Gradle 8.14.9. Compare it with the [official checksums](https://gradle.org/release-checksums/), or make it again with `./gradlew wrapper`.
