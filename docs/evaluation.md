# Evaluation of version 1 of the prompt

Checked on 29 December 2026 against One UI on the Galaxy S25 series. This is desk research: nothing was tried on a real phone.

## Result

Version 1 did **not** cover every visual element. Of the 35 items in the list below, 5 were covered, 6 partly and 24 not at all. Version 2 names all 35 and asks for a source and a final status for each.

## One UI versions of the Galaxy S25

| One UI | Android | Status on the S25 | What matters for a theme |
| --- | --- | --- | --- |
| 7 | 15 | Version at launch | Separate quick and notification panels, Now Bar, folder shape and colour in Theme Park |
| 8 | 16 | Released | Old Theme Park themes in apk form stop working |
| 8.5 | 16 | [Stable since spring 2026](https://www.androidauthority.com/samsung-galaxy-s25-one-ui-8-5-stable-rollout-3661337/) | Controls in the quick panel can be moved and resized, [images on buttons and sliders](https://sammyguru.com/good-lock-quickstar-guide/), badge colours, floating bars in Samsung's apps |
| 9 | 17 | [Stable since autumn 2026](https://www.sammobile.com/news/galaxy-s25s-stable-one-ui-9-0-update-reaches-more-countries/) | New keycaps and better calendar and clock icons in Theme Park, more quick panel options |
| 9.5 | 17 | [Internal test builds only](https://nokiapoweruser.com/samsung-one-ui-9-5-development-galaxy-s25-series/), public beta is for the S26 | One image across the whole quick panel. Provisional |

## Coverage

**V1** is the original prompt. **Basis** shows how sure the route is: *source* means a page linked under Sources says so, *check* means it still has to be confirmed in phase 1.

| # | Element | V1 | Route | Versions | Basis |
| --- | --- | --- | --- | --- | --- |
| 1 | Lock screen wallpaper | Yes | App | All | check |
| 2 | Always On Display | No | Settings, LockStar | All | source |
| 3 | Lock screen and AOD clock | No | ClockFace, LockStar | All | source |
| 4 | Lock screen widgets | No | LockStar | Own widget in the standard picker: shown by [one developer on One UI 9](https://github.com/iron1050/repdayrise/pull/4), not documented by Samsung there | source |
| 5 | Shortcuts, unlock animation, fingerprint effect | No | LockStar | All | source |
| 6 | Now Bar, live notifications | No | Samsung's own look | Access for other apps differs per version | check |
| 7 | Home screen wallpaper | Yes | App | All | check |
| 8 | App icons | Yes | App and Theme Park | All | source |
| 9 | Changing calendar and clock icons | No | Theme Park | Improved for 9; users report still icons on older versions | source |
| 10 | Folders | No | Theme Park, Home Up | 7 and newer | source |
| 11 | Badges | No | Theme Park, Home Up | 8.5 and newer for colour | source |
| 12 | Grid, labels, dock, app screen | Partly | Settings, Home Up | All | source |
| 13 | Own home screen widgets | Yes | App | All | check |
| 14 | System colour palette | No | Settings, Theme Park | All | source |
| 15 | Light and dark versions | No | Theme Park | All | source |
| 16 | Quick panel colours, blur, transparency | Partly | Theme Park | All | source |
| 17 | Quick panel layout and images | No | Edit mode, QuickStar | 8.5 and newer | source |
| 18 | Sliders, media player | Partly | Theme Park, QuickStar | Images from 8.5 | source |
| 19 | Notification cards | No | Theme Park | Depends on version | source |
| 20 | Status bar clock and icons | No | QuickStar | Network speed from 9 | source |
| 21 | Volume panel | Yes | Theme Park, Sound Assistant | All | source |
| 22 | Keyboard | Partly | Theme Park, Keys Cafe | New keycaps from 9 | source |
| 23 | Navigation or gesture bar | No | NavStar | All | source |
| 24 | Recent apps | No | Home Up | All | source |
| 25 | Edge lighting | No | Edge Lighting+ | All | source |
| 26 | Edge panel | No | Settings | All | check |
| 27 | System font | No | Probably only fonts Samsung accepts | All | check |
| 28 | Screen saver | No | App | All | check |
| 29 | DeX | Partly | App; Galaxy Themes changes only icons there | Icons from 8 | source |
| 30 | Ringtone, notification, alarm | No | App | All | source for ringtone, check for the others |
| 31 | Sound per app or contact | No | Settings | All | source for contacts |
| 32 | Touch, keyboard, charging sounds | No | Built-in sound themes | All | source |
| 33 | Vibration patterns | No | Settings | All | check |
| 34 | Start-up and charging animation, power menu | No | Probably not possible without root | All | check |
| 35 | Layout of Samsung's own apps | Partly | Galaxy Themes changes colours of some apps, not on tablets | Floating bars from 8.5 | source |

## Other problems in version 1

| Problem | Solution in version 2 |
| --- | --- |
| The prompt calls the phone screenshot leading, but `1701-e-phone.png` in the Home Assistant repository shows the standard theme: grey tiles, blue and no LCARS. | Do not use that image. The AI must report an image that is not LCARS. |
| The colours break the prompt's own contrast rule. On `#2B1B27`, error reaches 3.63:1, unavailable 3.87:1 and quiet 3.73:1. The rule is 4.5:1. | Three lighter shades for text on that surface only. |
| Active `#F3B77A` and warning `#EEBB55` have the same brightness (1.00:1) and nearly the same hue. | A warning always gets its own symbol and text. |
| "No glass" was only about our own artwork. One UI adds blur and transparency itself. | Set both as low as possible and use the Basic effect. |
| "Draw every symbol yourself" makes 120 icons slow and uneven. | One open icon set as the base, own drawings where needed. |
| "Do not make up component names" gave no way to find the real ones. | A command that reads them from the phone. |
| It asked for the user's version only. | One app for One UI 7 to 9, with a table of differences. |
| No sounds. | Part E, with format, length and rights. |
| Emulators without One UI were the only test. | Also look into Samsung's Remote Test Lab, plus tests per Android version. |
| Nothing about blocked APK installs, undoing the theme or re-applying icons after an update. | Added to the starting points and the manual. |

## Sources

- [SammyGuru: Theme Park guide](https://sammyguru.com/samsung-theme-park-complete-guide/), [QuickStar guide](https://sammyguru.com/good-lock-quickstar-guide/) and [all Good Lock modules](https://sammyguru.com/samsung-good-lock/)
- [AxoLauncher: Theme Park](https://www.axolauncher.com/blog/samsung-theme-park)
- [Samsung: themes and icons](https://www.samsung.com/us/support/answer/ANS10001905) and [sounds and vibration](https://www.samsung.com/us/support/answer/ANS10002549/)
- [Samsung: LockStar in the Galaxy Store](https://galaxystore.samsung.com/detail/com.samsung.systemui.lockstar)
- [One4Studio: icon packs on One UI](https://www.one4studio.com/blog/custom-packs-samsung-oneui)
- [Samsung Community: calendar and clock icons](https://us.community.samsung.com/t5/Samsung-Apps-and-Services/Favorite-One-Ui-feature-Biggest-want/m-p/3569533)

Most Good Lock details come from specialist sites, because Samsung publishes little about them. "All" in the table means that no lower limit was found for the versions of the S25, not that each version was tested.
