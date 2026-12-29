# LCARS 1701-E for Samsung Galaxy

A theme app in the style of the 1701-E for the Galaxy S25 with One UI 9: wallpapers, app icons, widgets, a screen saver and sounds, in the colours of five ships and with a Red Alert. The app itself is called **Amber Console**.

![Home screen, lock screen and screen saver](docs/screens.png)

> [!IMPORTANT]
> Version 1.6.0 has not been tested on a real phone yet. The images here are made with the drawing code of the app, not photographed from a phone.

## What it does

| Part | What you get |
| --- | --- |
| Colours | Five sets for wallpapers, widgets, screen saver, calculator and still call backgrounds |
| Red Alert | Everything turns red with a signal of its own, from the app or the quick panel |
| Wallpapers | Four designs for home and lock screen, drawn for the exact size of your screen |
| Moving wallpaper | Every design can move, and you choose how. **Lively:** a light travels through the console, rings turn and numbers change. **Calm:** now and then a block dims. The choice works at once |
| Icons | 158 app icons, 44 other versions, 15 folders, 31 calendar days and a neutral block for all other apps |
| Icon search | Find an icon by name, and see which of your own apps have none yet |
| Widgets | Clock with weather and battery, small clock, battery, agenda, weather, shortcuts and a decorative bar |
| Screen saver | A quiet clock that moves a little every minute |
| Phone calls | Backgrounds that turn a call into a transmission. Favourites are Admiral, other contacts get a changing rank |
| Calculator | A calculator of its own, because the one of Samsung only takes over colours |
| Quick panel | Buttons for Red Alert, colours and calculator. Pictures for the sliders, media player and button box, from One UI 8.5 |
| Side panel and dock | A picture for the background of both, from One UI 9 |
| Sounds | Two ringtones, notification, message, alarm, confirmation, error, timer, channel open, touch and Red Alert |
| One UI | Colour codes for the quick panel, notifications, volume panel, keyboard, edge lighting and clock |
| Watch face | A separate app for a Galaxy Watch, with the same colours |

![The colours and the four designs](docs/colours.png)

The names in the app are neutral on purpose, because the names of the ships are trademarks:

| In the app | Based on the colours of |
| --- | --- |
| Amber | Enterprise 1701-E |
| Classic | Enterprise 1701-D |
| Blue | Enterprise 1701-E in Nemesis |
| Slate | Voyager 74656 |
| Steel | Titan 80102 |

![Widgets](docs/widgets.png)

![Icons](docs/icons.png)

![Call background](docs/calls.png)

![Watch face](docs/watch.png)

The app is in English and Dutch.

## Install

The app is not in a store yet. The plan is a one-time purchase in Google Play, without a subscription. Whoever builds the app from this source code pays nothing.

Use this only on a phone that you manage yourself. If your employer or school does not allow apps from outside a store, wait for the store version.

You need a Galaxy with One UI 7 or newer.

### On the phone

1. Put the APK on your phone, for example in **Downloads**. Only use a file that you built yourself or got from someone you trust.
2. Go to **Settings > Security and privacy > Auto Blocker** and switch it off. From One UI 8.5 you can let it switch on again after 30 minutes.
3. Open **My Files > Downloads** and tap the APK.
4. If Android says that this source is not allowed, tap **Settings**, switch on **Allow from this source** and go back.
5. Tap **Install**. Play Protect can warn that it does not know the maker.
6. Switch **Auto Blocker** on again, and **Allow from this source** off.

Does Android say that the developer is not verified? Google is adding that check step by step around the world from January 2027. You can then allow the app under **Developer options > Allow apps from unverified developers**, with a one-time wait of 24 hours, or install it with a cable.

### With a cable

1. Install Google's [Platform Tools](https://developer.android.com/tools/releases/platform-tools) on your computer.
2. On the phone, tap **Settings > About phone > Software information > Build number** seven times. Switch off Auto Blocker, and switch on **Developer options > USB debugging**.
3. Connect the phone, allow the computer and run:

```sh
adb install -r Amber-Console.apk
```

4. Switch USB debugging off and Auto Blocker on again.

**"App not installed"** usually means that an older version with another signature is still there. Remove that one first.

### After installing

Open **Amber Console** and set the parts from top to bottom.

**Icons** need the free Samsung app Theme Park, which is part of Good Lock:

1. In Theme Park, choose **Icon > Create new > Iconpack > Third-party icon packs**.
2. Pick Amber Console, save and apply. Repeat this after an update of the app.

The icons in the main app are amber. For another colour, install the icon app of that colour and pick it in the same place. To choose another version of one icon, open your icon theme in Theme Park and choose **Edit > three dots > Change icons**.

**Red Alert by itself:** switch Red Alert on, save the wallpapers in the Gallery and switch it off. Then make a routine in **Settings > Modes and Routines**, for example with a low battery as **If** and the red wallpaper as **Then**.

**Phone calls:** save a background in the app. Then open the Phone app and choose **three dots > Settings > Call background > Background**, and pick it from the Gallery. Choose **Amber Console Hail** as ringtone. For a favourite, open the contact and choose **More > Edit call background** with the Admiral video.

**Ranks with names:** tap **Show ranks during calls** in the app. A notification then shows, for example, "Admiral" with the name of a favourite. Android asks for access to contacts and to make this the app for caller ID. The app never blocks a call.

**Quick panel:** save the pictures in the app, and pick them in QuickStar (Good Lock) under **Edit panel style**.

**Side panel and dock:** save the pictures in the app. In Home Up (Good Lock), choose **Edge Panel > Edge Panel background** for `panel_side`, and **Home Screen > Favorites background** for `panel_dock`.

**Moving lock screen without the app:** the folder [`extras`](extras) has five videos of 12 seconds. Open one in the Gallery and choose **three dots > Set as wallpaper > Lock screen**. One UI does not take a video on the home screen; the app does that with its own moving wallpaper.

**Samsung apps:** choose the palette that fits your colours, such as orange for Amber, under **Settings > Wallpaper and style > Color palette**. Phone, Contacts, Messages, Calendar, Clock, Calculator, Settings and the keyboard take over its colours.

**Remove:** choose the default theme in Theme Park, tap **Remove the sounds from the phone** in the app, choose another wallpaper and call background, delete the album Amber Console from the Gallery and uninstall the app.

## Build

Open the folder in a current version of Android Studio and choose **Build > Generate App Bundles or APKs**. On the command line:

```sh
./gradlew assembleDebug
```

This builds three modules:

| Module | Result |
| --- | --- |
| `app` | Amber Console |
| `iconpack` | Four icon apps: Classic, Blue, Slate and Steel |
| `watch` | The watch face, for Wear OS 4 or newer |

In a store, each app needs a listing of its own. You only need `app`; the others are optional.

On a Chromebook or other Debian computer, `bash tools/chromebook.sh` installs what is needed, builds, tests and signs the app for Google Play, without Android Studio. [PUBLISH.nl.md](PUBLISH.nl.md) has all steps up to the store, in Dutch.

In Android Studio you need a key of your own for a store: **Build > Generate Signed App Bundle or APK > Create new**. Keep that key and its password safe and outside this folder. Without it you can never update the app.

The tests check the calculator, the ranks, the icon search, the weather, the contrast of all colours and that nothing flashes:

```sh
./gradlew test
```

## Change it

- **Colours:** [`Palette.java`](app/src/main/java/io/github/nokibanl/amberconsole/Palette.java) for the app, and the list at the top of [`tools/build_icons.mjs`](tools/build_icons.mjs) for the icons. Run `tools/build_watch.py` for the watch face.
- **Icons:** add a line to [`tools/icons.txt`](tools/icons.txt) or [`tools/folders.txt`](tools/folders.txt) and run `tools/build_icons.mjs`. The top of that file says how.
- **Sounds:** change the notes in [`tools/build_sounds.py`](tools/build_sounds.py) and run it.
- **Language:** copy `app/src/main/res/values/strings.xml` to a folder such as `values-de` and translate it.

## Known limits

- The app does not add a side panel of its own, because Samsung no longer publishes the SDK for it.
- Widgets, icons and Samsung's own apps cannot move. Android draws widgets again only now and then.
- The lively wallpaper uses more power than a still one. It stops while the screen is off, in power saving and when animations are off.

- Icons do not change colour by themselves, also not during Red Alert. Theme Park makes a copy of them when you apply them.
- One UI Home has no place for folder icons, so those are for other launchers.
- Red Alert only changes a wallpaper that this app has set. It never replaces your own photo.
- Edge lighting, the navigation bar and the clock only take colours, which you set by hand.

- The quick panel, keyboard and volume panel keep Samsung's shapes. Only their colours change, by hand in Theme Park.
- The time in the clock widgets uses the narrow font of the phone, because Android does not allow an app font there.
- The Always On Display cannot have a picture of its own. It can show the lock screen wallpaper.
- One UI has one call background for incoming and outgoing calls. The name, photo and buttons on the call screen stay those of Samsung.
- The call background itself cannot know who is calling. The video with changing ranks therefore also shows for unknown numbers, and starts with the same rank. Only the notification knows contacts.
- Shapes and fonts inside Samsung's own apps cannot be changed.
- The moving call backgrounds are videos of the drawing in [`CallArt.java`](app/src/main/java/io/github/nokibanl/amberconsole/CallArt.java). They do not follow changed colours by themselves; the still one does.
- Touch and charging sounds of the phone cannot be replaced. The app plays its own touch sound only on its own buttons. The keyboard offers a few sounds in Keys Cafe.
- ANWB, Schiphol, Swapfiets and Buds have an icon, but you have to choose it by hand.
- Battery and agenda widgets refresh about every 15 minutes, the weather about every hour.

## Privacy and security

No ads, accounts or trackers. See [PRIVACY.md](PRIVACY.md), and [SECURITY.md](SECURITY.md) for the security review.

See also the [LCARS themes for Home Assistant](https://github.com/NoKiBaNL/lcars-enterprise-1701), which use the same colours.

## License

[MIT](LICENSE) for the code, drawings and sounds. Other work in this project:

- [Material Symbols](https://github.com/google/material-design-icons) and the app list of [Lawnicons](https://github.com/LawnchairLauncher/lawnicons): Apache 2.0
- [Antonio](https://github.com/googlefonts/antonioFont): SIL Open Font License 1.1
- Weather: data from [MET Norway](https://api.met.no/), summarised per day: [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

## Credits and rights

The look of this project is inspired by **LCARS**, the screen style that [Michael Okuda](https://en.wikipedia.org/wiki/Michael_Okuda) designed for Star Trek. With respect for his work and that of [Denise Okuda](https://en.wikipedia.org/wiki/Denise_Okuda), [John Eaves](https://en.wikipedia.org/wiki/John_Eaves) and [Herman Zimmerman](https://en.wikipedia.org/wiki/Herman_Zimmerman), who with their colleagues gave the Enterprise-E of *Star Trek: First Contact* (1996) its look.

Star Trek and all related names, marks, logos, characters and designs, including LCARS and Enterprise, belong to CBS Studios Inc., Paramount Pictures Corporation or their other rightful owners. All those rights are reserved to them. The MIT License of this project does not cover them.

This is an unofficial fan project. The people and companies named here, and Samsung, did not make, sponsor or approve it. Samsung Galaxy and related names are trademarks of Samsung. The names of apps are only used to give the right app the right icon. The project contains no logos, images or sounds from the series or films.

Do you hold rights and object to something? Open an [issue](https://github.com/NoKiBaNL/lcars-samsung-1701-e/issues) and it will be changed or removed.

## Terms of use

[English](TERMS.md) · [Nederlands](TERMS.nl.md). The app shows them before the first use. The same text is in `app/src/main/res/raw/terms.txt` and `raw-nl/terms.txt`, so change all four together.
