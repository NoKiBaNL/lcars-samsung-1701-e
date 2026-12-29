# LCARS 1701-E for Samsung Galaxy

A prompt that lets an AI assistant build a 1701-E style look for Samsung Galaxy phones and tablets: icons, wallpapers, widgets, sounds and the settings for One UI. The research behind it is included.

> [!NOTE]
> This repository holds the prompt and the research. There is no app to install yet.

![Icon styles on LCARS blocks](docs/images/icon-sets.png)

## Start

1. Open the prompt: [Nederlands](PROMPT.nl.md) or [English](PROMPT.en.md).
2. Fill in your phone, One UI version and apps.
3. Paste it in a new chat, together with your example images.

## Contents

| File | What it is |
| --- | --- |
| [`PROMPT.nl.md`](PROMPT.nl.md), [`PROMPT.en.md`](PROMPT.en.md) | The prompt, version 2 |
| [`docs/evaluation.md`](docs/evaluation.md) | All 35 visual and sound elements of One UI 7 to 9 on the Galaxy S25, and what version 1 missed |
| [`docs/research.md`](docs/research.md) | Which icons, sounds and colours fit, with licences |
| [`colors.json`](colors.json) | The palette |
| [`scripts/check_contrast.py`](scripts/check_contrast.py) | Checks the palette for readable contrast. Needs only Python 3 |

## Known limits

- The research was done with public sources, not on a real phone. Uncertain points are marked *check*.
- One UI 9.5 is still in beta and not yet out for the Galaxy S25.
- Touch, keyboard and charging sounds cannot be replaced with your own files.

See also the [LCARS Enterprise 1701 themes for Home Assistant](https://github.com/NoKiBaNL/lcars-enterprise-1701), which use the same colours.

## License

[MIT](LICENSE) for the text, palette and script. The symbols in the comparison image belong to their makers: Material Symbols and Material Design Icons (Apache 2.0), Phosphor and Tabler (MIT) and Lucide (ISC). The images use the [Antonio](https://github.com/googlefonts/antonioFont) font (SIL Open Font License 1.1).

This is an unofficial fan project. It is not affiliated with or endorsed by Paramount, CBS or Samsung. Star Trek, Samsung Galaxy and related names are trademarks of their owners. The project contains no logos, images or sounds from the series or films.
