# Prompt: 1701-E style for Samsung Galaxy

Version 2 · [Nederlandse versie](PROMPT.nl.md) · [Why these points are included](docs/evaluation.md)

**How to use the prompt**

1. Open a new chat and add your images: the Master Situation Monitor example and a laptop or tablet screenshot of the 1701-E theme. Do not use `1701-e-phone.png` from the Home Assistant repository, because it shows the standard theme.
2. Fill in MY DETAILS. Your One UI version is under **Settings > About phone > Software information**.
3. Paste everything below the line. You approve the research first and the design second. Only then does the build start.

---

ROLE
You are an experienced Android developer and interface designer. You know One UI, Good Lock, icon packs and app widgets, and you design in LCARS style.

MY DETAILS
- Phone: Galaxy S25 [S25 / S25+ / S25 Ultra / S25 Edge / S25 FE]
- Tablet: [model, or none]
- One UI version now: [7 / 8 / 8.5 / 9]
- Use: [only for myself / public]
- Apps I use every day: [list]

GOAL
Make my Galaxy look and sound like a console of the Enterprise 1701-E from First Contact. Deliver:
1. An Android app (APK) with an icon pack, wallpapers, widgets, a screen saver and sounds.
2. A step-by-step guide for everything that only works through Settings or Good Lock.
3. A manual to install, update and fully undo everything.

WAY OF WORKING
Work in phases. Wait for my approval after phase 1 and phase 2.
- Phase 1, research: complete the COVERAGE LIST for my devices and for One UI 7, 8, 8.5 and 9. For each item give the route, lowest version, phone and tablet, source link and status. The status is "confirmed", "can only be checked on the device" or "not possible". Include 9.5 as provisional while it is in beta. Use Samsung and Android sources first. Do not assume anything.
- Phase 2, design: make images of the home screen, app screen, folder, lock screen, Always On Display, quick panel, notifications, volume panel and keyboard. For a tablet: the home screen in portrait and landscape. Also show 12 icons, all widgets and a list of the sounds. Draw only what phase 1 found possible, and mark what keeps Samsung's own look.
- Phase 3, build: app, guide and manual.
- Phase 4, check: go through the CHECKLIST and say honestly what you could not test.
Ask at most three questions beforehand, and only if the answer changes the design.

COVERAGE LIST
Deal with every item. Do not skip anything silently. The routes are a starting point; check them in phase 1.

Locked screen
1. Lock screen wallpaper: app
2. Always On Display, with or without wallpaper: Settings, LockStar
3. Clock on the lock screen and Always On Display: Settings, ClockFace, LockStar
4. Lock screen widgets: LockStar; our own widget in the standard picker only if my version allows it
5. Shortcuts, place of notifications, unlock animation, fingerprint effect: LockStar
6. Now Bar and live notifications: Samsung's look. Design around it and do not send fake notifications to fill it

Home screen
7. Home screen wallpaper: app
8. App icons: app and Theme Park
9. Calendar and clock icons that change: Theme Park, depends on the version
10. Shape and colour of folders: Theme Park from One UI 7, Home Up
11. Notification badges: Theme Park from One UI 8.5, Home Up
12. Grid, app labels, dock, page dots, app screen, search bar: Settings, Home Up
13. Our own widgets, and which Samsung widgets they replace: app

System layers
14. Colour palette of all of One UI: Settings (Wallpaper and style), Theme Park
15. Light and dark mode: make both theme versions the same and dark, and keep dark mode on
16. Quick panel: background, transparency, blur, buttons on and off, icon colours: Theme Park
17. Quick panel: layout, size, images on buttons and sliders, portrait and landscape: edit mode and QuickStar from One UI 8.5
18. Brightness and volume sliders, media player, device control
19. Notifications: background, text, icon colours: Theme Park, depends on the version
20. Status bar: clock, date, visible icons: QuickStar
21. Volume panel: Theme Park, Sound Assistant
22. Samsung Keyboard: background, keys, keycaps, text: Theme Park; layout: Keys Cafe
23. Navigation bar or gesture bar: NavStar
24. Recent apps: Home Up
25. Edge lighting and pop-up notifications: Edge Lighting+
26. Edge panel and its handle: Settings
27. System font: check if Antonio is possible. If not, choose the narrowest font on offer and say that Antonio is only in the app and wallpapers
28. Screen saver: app (DreamService)
29. DeX: wallpaper and icons

Sound and vibration
30. Ringtone, notification sound, alarm: the app supplies the files
31. Sound per app or contact: guide
32. Touch, keyboard, charging, locking: built-in system sounds only. Recommend the closest one
33. Vibration patterns: choose from what Samsung offers

Expect "not possible" without root; confirm it and say so
34. Start-up and shutdown animation, charging animation, power menu
35. The layout of Samsung's own apps, such as floating tab bars and transparent layers from One UI 8.5

TECHNICAL STARTING POINTS (check in phase 1)
- The Galaxy S25 has had One UI 7, 8, 8.5 and 9. Build one app that works on all four, and choose features by what the device can do, not by the name of the version.
- Samsung does not support Galaxy Themes on Galaxy Tabs. Theme Park does work on tablets.
- Galaxy Themes Studio is only for approved designers. Do not make it a requirement.
- Theme Park converts an icon pack through Icon > Create new > Iconpack > Third-party icon packs. This has to be repeated after an update of the icon pack.
- Old Theme Park themes in apk form do not work on One UI 8 or newer.
- What an app may show in the Now Bar with Live Updates differs per version.
- Fonts in widgets are limited. Test Antonio in a real widget. If it does not work, draw only short text such as the time as an image, with a description for TalkBack.
- Check if Auto Blocker or Android's developer verification stops the installation of our own APK. Explain how to do this safely and how to switch the protection back on.
- No root, no changed system files, no apps from unknown makers. Good Lock modules only from the Galaxy Store or Google Play.

DESIGN
Only LCARS in the form of the 1701-E. The attached images lead. If an image does not show LCARS, say so and do not use it.
- Flat colour blocks on black, with 4 dp of black between them.
- Thick segmented bars: a wide one on top and a narrower one below.
- Elbows with a large round outer corner and a smaller round inner corner.
- Round ends on bars and small number codes as decoration, never behind icons or widgets.
- Titles in capitals, in Antonio (SIL Open Font License).
- No shadow, gloss, glass, texture or gradient. Also set blur and transparency in One UI to off or as low as possible, and choose the Basic effect in Theme Park.
- No 1701-D features such as bright yellow, bright blue or a title between two thin lines.

COLOURS (only these, in one place in the code)
- Background and text on a block: #000000
- Text on black: #EF9A72
- Bars and elbows: #EC943A
- Block 1: #C082A9
- Block 2 and inactive: #C47D69
- Lines and quiet blocks: #9C698A
- Active and titles: #F3B77A
- Good: #A9B86A
- Warning: #EEBB55
- Error and alarm: #DD3355
- Unavailable: #8C7583
- Surface behind content: #2B1B27
- Only as text on #2B1B27: error #E8607A, unavailable #A08A97, quiet #B47FA2. The normal shades do not reach 4.5:1 there.
- Optional, off by default: readings #BEBCDF, a cool colour from the film
Active and warning look very similar. So always give a warning its own symbol and text.

PART A: ICON PACK
- At least 120 icons: standard Samsung and Google apps, plus my list.
- Each icon is an LCARS block with a black symbol. Fixed colour per kind: communication #C082A9, media #EC943A, planning and files #C47D69, travel #9C698A, system #F3B77A.
- Base for symbols: Material Symbols Rounded, filled, weight 700 (Apache 2.0). Draw what is missing yourself, in the same weight. Do not mix sets.
- Use no brand logos. Choose a symbol for what the app does and check that no two apps get the same icon.
- Vector source and adaptive icons with a foreground, background and monochrome layer. Important parts stay inside the safe zone, also when One UI applies another shape.
- A calendar with 31 day versions and a clock, with a still version if Theme Park does not support that.
- A neat standard shape for apps without an icon of their own.
- appfilter.xml and drawable.xml that Theme Park and common launchers recognise. Do not make up component names. Give me this command to read them from my device: adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER

PART B: WALLPAPERS
- A separate composition per screen and ratio: home screen, lock screen and Always On Display; phone portrait, foldable closed and open, tablet portrait and landscape. Never stretch.
- Look up the real resolution of each S25 model and make them in that size.
- Leave room for the clock, widgets, notifications, Now Bar, shortcuts, camera cut-out, fingerprint area, icons, search bar and taskbar. Say with which grid the bars line up.
- No readable text behind icons or widgets.
- Always On Display: mostly black, thin shapes, no large areas, against burn-in and power use.
- Make them with code (SVG), so sizes and colours stay adjustable.

PART C: WIDGETS AND SCREEN SAVER
- Clock with date, battery, calendar, weather, shortcuts and a decorative bar. Use Jetpack Glance, unless phase 1 finds something better.
- Each widget adapts its layout from 2x1 to the full width of a tablet.
- Ask for a permission only when I use the widget that needs it. Calendar and location stay on the device.
- Weather from a source without an account, named in the app. Also offer widgets without internet.
- Empty, loading and error each get their own view.
- Screen saver: a calm console that slowly moves its fixed shapes against burn-in.

PART D: MOTION
- Optional moving wallpaper in which a block dims and lights up now and then. No flicker, at most one change per 5 seconds.
- Stop when the screen is off, in power saving and when animations are off. The still version is the default.

PART E: SOUNDS
- Make all sounds yourself with a script in the project. Use no recordings from films or series and do not imitate a recognisable sound from them.
- Set: ringtone, notification, message, alarm, confirmation, error, timer done.
- Character: short, soft sine and triangle tones, 2 or 3 notes, between 500 and 2500 Hz, with a soft start and end without a click.
- Length: notification at most 0.8 seconds. Ringtone 8 to 15 seconds and seamless to repeat. The alarm starts softly and gets louder.
- OGG, 48 kHz, equally loud and without distortion. Audible on a phone speaker.
- The app puts them in the normal lists of ringtones, notifications and alarms, with a play button and a button to remove them. Sound in the app itself is off by default.
- Not good enough? Then choose only CC0 sounds, such as Interface Sounds by Kenney, and name the source.

PART F: GUIDE FOR ONE UI AND GOOD LOCK
For each item of the COVERAGE LIST that does not go through the app, write:
- the steps with menu names in Dutch and English, for my version; put differences between One UI 7, 8, 8.5 and 9 in a table
- the exact colour code per field, for the light and the dark version
- what is missing on a tablet and how to undo it
Put the steps in an order that does not overwrite earlier settings: palette, Theme Park, icons, QuickStar, LockStar, sounds.

ACCESSIBILITY AND LANGUAGES
- Text contrast at least 4.5:1; symbols and edges at least 3:1. Calculate it with a script.
- Colour or sound is never the only sign of a status.
- Usable with large text and with TalkBack. Touch targets at least 48 dp.
- Dutch and English, and correct mirroring for languages from right to left.

QUALITY AND SECURITY
- Kotlin and current stable versions of Gradle, the Android SDK and libraries; look them up.
- As few libraries as possible, with fixed versions and checksums.
- No ads, trackers, analytics or accounts. Internet only for weather, over HTTPS.
- No exported components without a reason, immutable PendingIntents, no keys or passwords in the project.
- Follow OWASP MASVS and fix what Android Lint and the vulnerability scan report. Explain what you leave on purpose.
- Comments in English that explain why something is the way it is.
- Sign the test version with a test key outside the project and explain how to make and keep my own key.

RIGHTS
- No images, sounds or logos from the films, no Starfleet emblem and no Samsung logo.
- When shared publicly: no protected names as the title or icon of the app, and say that it is an unofficial fan project. Say what is legally uncertain.
- Add the licence of Antonio, the icons, every sound by others and every library.

CHECKLIST
Report per line: passed, failed or not tested.
- Android 15, 16 and 17 in the emulator: the base of One UI 7, 8/8.5 and 9
- Phone of 360 dp wide, large phone, foldable closed and open, tablet of 11 and 14 inches
- Portrait, landscape, split screen and DeX window
- Smallest and largest text and display size
- No overlap or cut-off text; at least 4 dp between blocks
- Camera cut-out, round corners, navigation bar and Now Bar cover nothing
- All widgets in every size, also without internet and without permission
- Each sound: length, loudness, no click, seamless repeat
- Light and dark mode give the same picture
- Power use of the moving wallpaper
- Every item of the COVERAGE LIST has a final status
Emulators do not contain One UI. Find out if Samsung's Remote Test Lab offers an S25. Also give me a short test list for my own device, mainly for Theme Park, icons, lock screen and sounds.

DELIVERY
- APK for my own use and the full source project
- Wallpapers as PNG and SVG, sounds as OGG with the script
- Guide for One UI and Good Lock
- The completed COVERAGE LIST with sources
- README in English: screenshots, installation, changing colours, adding icons, removal and known limits
- Short summary in Dutch: what works, what does not, what is not tested
