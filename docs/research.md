# Icons, sounds and colours for the 1701-E

Checked on 29 December 2026.

## Icons

**Choice: Material Symbols Rounded, filled, weight 700.** The solid shapes stay clear in black on a coloured block, all 12 test apps have a symbol and the licence allows changes and sharing.

![Five icon sets on LCARS blocks](images/icon-sets.png)

| Set | Version | Licence | Verdict |
| --- | --- | --- | --- |
| [Material Symbols](https://github.com/google/material-design-icons) | 0.51.0 (npm `@material-symbols/svg-700`) | Apache 2.0 | **Best choice.** Heavy, even shapes and a large set |
| [Material Design Icons](https://github.com/Templarian/MaterialDesign-SVG) | 7.4.47 | Apache 2.0 | Good second choice. Home Assistant uses it, so phone and dashboard would match exactly |
| [Phosphor](https://github.com/phosphor-icons/core), fill | 2.1.1 | MIT | Good, but mixes solid and open shapes |
| [Tabler](https://github.com/tabler/tabler-icons), filled | 3.64.0 | MIT | Fewer filled symbols: no `music` in this test |
| [Lucide](https://github.com/lucide-icons/lucide) | 1.96.0 | ISC | Outline only, less visible on a block |

Not suitable as the base:

- [Simple Icons](https://github.com/simple-icons/simple-icons) (CC0) holds brand logos. The licence of the files does not give rights to the trademarks.
- [Arcticons](https://github.com/Arcticons-Team/Arcticons) has thin lines, and its icons are CC BY-SA 4.0, so changed versions must keep that licence.

Useful to study: [LCARS Niagara Launcher Theme](https://github.com/Yearbook-enzyme/LCARS-Star-Trek-Niagara-Launcher-Theme) (MIT code), which builds LCARS wallpapers and an icon pack APK for another launcher.

## Sounds

**Choice: make original sounds with a script.** That avoids all rights questions and gives one consistent set.

What a Galaxy phone accepts:

| Sound | Own file? |
| --- | --- |
| Ringtone, also per contact | Yes, [according to Samsung](https://www.samsung.com/us/support/answer/ANS10002549/) |
| Notification and alarm | Probably, through the app. Samsung's page does not mention it, so check in phase 1 |
| Touch, keyboard, charging, sound mode | No. Only built-in sound themes. [Samsung Magazine](https://samsungmagazine.eu/en/2025/01/20/stve-vas-styl-systemoveho-zvuku-samsungu/) lists Galaxy, Calm, Fun and Retro. Retro is worth trying first |

A theme from the Galaxy Themes store [can contain touch sounds](https://www.samsung.com/ae/support/apps-services/what-changes-are-applied-with-galaxy-themes/), but only approved designers can make one.

Ready-made sounds as a fallback. They were selected on licence and description, not by listening:

| Set | Licence | Remark |
| --- | --- | --- |
| [Interface Sounds, Kenney](https://kenney.nl/assets/interface-sounds) | CC0 | 100 clicks and confirmations. First choice for short sounds |
| [50 CC0 Sci-Fi SFX, rubberduck](https://opengameart.org/content/50-cc0-sci-fi-sfx) | CC0 | Contains beeps and retro beeps |
| [Interface beeps, bart](https://opengameart.org/content/interface-beeps) | CC0 | Menu beeps for science fiction |
| [9 sci-fi computer sounds, Michel Baradari](https://opengameart.org/content/9-sci-fi-computer-sounds-and-beeps) | CC BY 3.0 | Name the maker |

Do not use:

- [Sounds taken from the films](https://store.kde.org/p/1149347) or from sound boards. These are recordings that belong to the rights holders.
- [Bleeoop](https://bleeoop.itch.io/interface-bleeps/devlog/895473/updated-license), because its licence does not allow copies for others, so it cannot be in a public repository.

## Colours

**Choice: keep the 12 colours of the Home Assistant theme**, so phone and dashboard match. Add three lighter shades for text and one optional film colour. All values are in [`colors.json`](../colors.json).

![The palette next to three references](images/palettes.png)

| Reference | What it shows |
| --- | --- |
| [trekcolors](https://github.com/leonawicz/trekcolors), `first_contact` | Mauve, rust, plum and orange: close to this project. Also has a pale lavender, `#BEBCDF` |
| [LCARS Design System](https://github.com/jawsomejason/lcars-design-system), First Contact | Measured on film frames by its maker. Bronze and orange, but cooler blocks and pale blue text. Uses the same red for alarm text, `#DD3355` |
| trekcolors, `nemesis` | Mostly blue. A different look from a later film, so not used |

The film screens are cooler than this palette. This project follows the wall panel (Master Situation Monitor) as its example, which is warm. Those who want to be closer to the film can switch on `#BEBCDF` for readings.

Contrast, calculated with [`scripts/check_contrast.py`](../scripts/check_contrast.py):

| Colour | With black | As text on `#2B1B27` |
| --- | --- | --- |
| Text `#EF9A72` | 9.54 | 7.40 |
| Frame `#EC943A` | 8.86 | 6.88 |
| Block 1 `#C082A9` | 7.01 | 5.44 |
| Block 2 `#C47D69` | 6.48 | 5.03 |
| Quiet `#9C698A` | 4.80 | 3.73, so use `#B47FA2` (5.04) |
| Active `#F3B77A` | 11.87 | 9.21 |
| Good `#A9B86A` | 9.75 | 7.57 |
| Warning `#EEBB55` | 11.87 | 9.21 |
| Error `#DD3355` | 4.68 | 3.63, so use `#E8607A` (4.95) |
| Unavailable `#8C7583` | 4.99 | 3.87, so use `#A08A97` (5.10) |
| Readings `#BEBCDF`, optional | 11.45 | 8.88 |
