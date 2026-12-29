"""Check the contrast of colors.json. Uses only the Python standard library.

Text needs 4.5:1 and symbols need 3:1 (WCAG 2.2, criteria 1.4.3 and 1.4.11).
Run: python scripts/check_contrast.py
"""
import json
import pathlib
import sys

TEXT = 4.5
# Some roles are too dark for text on the surface. They stay allowed as a block
# with black text, and "text-on-surface" holds a lighter version for text.
BLOCK_ONLY = {"deep", "error", "unavailable"}
NOT_A_FOREGROUND = {"background", "on-block", "surface"}


def luminance(color):
    channels = [int(color[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    linear = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels]
    return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]


def contrast(a, b):
    low, high = sorted((luminance(a), luminance(b)))
    return (high + 0.05) / (low + 0.05)


def main():
    path = pathlib.Path(__file__).resolve().parent.parent / "colors.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    roles = data["roles"]
    failed = False

    def report(label, a, b):
        nonlocal failed
        value = contrast(a, b)
        failed |= value < TEXT
        print(f"{'ok  ' if value >= TEXT else 'FAIL'} {value:5.2f}  {label}")

    for name, color in {**roles, **data["optional"]}.items():
        if name in NOT_A_FOREGROUND:
            continue
        report(f"{name} with black", color, roles["background"])
        if name in BLOCK_ONLY:
            report(f"{name} as text on surface", data["text-on-surface"][name], roles["surface"])
        else:
            report(f"{name} on surface", color, roles["surface"])
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
