"""Makes the eleven sounds from pure tones. Nothing is recorded or copied from a film or series.

Run: python tools/build_sounds.py   (needs numpy and ffmpeg)
"""
import pathlib
import subprocess

import numpy as np

RATE = 48000
OUT = pathlib.Path("app/src/main/res/raw")


def tone(freq, length, end=None, level=1.0, soft=0.012, tail=0.06):
    """A soft tone. With "end" it slides to another pitch."""
    t = np.arange(int(RATE * length)) / RATE
    pitch = np.linspace(freq, end or freq, t.size)
    phase = 2 * np.pi * np.cumsum(pitch) / RATE
    # The weak overtones keep the tone audible on a small speaker
    wave = np.sin(phase) + 0.18 * np.sin(2 * phase) + 0.07 * np.sin(3 * phase)
    shape = np.minimum(1, t / soft) * np.minimum(1, (length - t) / tail)
    return level * wave * np.sin(np.pi / 2 * np.clip(shape, 0, 1)) ** 2


def place(length, *parts):
    out = np.zeros(int(RATE * length))
    for start, wave in parts:
        at = int(RATE * start)
        out[at:at + wave.size] += wave
    return out


def ringtone():
    # Four bars that end in silence, so the repeat has no click
    figure = [(0, 784), (0.16, 1175), (0.32, 988), (0.62, 1319), (0.78, 1175)]
    lower = [(0, 698), (0.16, 1047), (0.32, 880), (0.62, 1175), (0.78, 1047)]
    parts = []
    for bar, notes in enumerate([figure, figure, lower, figure]):
        for start, freq in notes:
            parts.append((bar * 2.5 + start, tone(freq, 0.14 if start != 0.78 else 0.5, tail=0.09 if start != 0.78 else 0.35)))
        parts.append((bar * 2.5, tone(notes[0][1] / 2, 1.6, level=0.25, soft=0.2, tail=0.9)))
    return place(10, *parts)


def alarm():
    parts = []
    for i in range(8):
        level = 0.25 + 0.75 * i / 7  # Starts softly
        for j in range(3):
            parts.append((i * 1.25 + j * 0.24, tone(880, 0.19, end=1245, level=level)))
    return place(10, *parts)


def hail():
    """A calm call signal: a low tone that rises, answered by two higher ones."""
    parts = []
    for bar in range(4):
        at = bar * 2
        parts.append((at, tone(523, 0.5, end=784, tail=0.2)))
        parts.append((at + 0.56, tone(1047, 0.16, level=0.8, tail=0.1)))
        parts.append((at + 0.76, tone(1175, 0.55, level=0.8, tail=0.4)))
        # The same answer once more and softer, like an echo
        parts.append((at + 1.02, tone(1047, 0.16, level=0.2, tail=0.1)))
        parts.append((at + 1.22, tone(1175, 0.5, level=0.2, tail=0.4)))
    return place(8, *parts)


def alert():
    """Red Alert: three slow rises with a pause, warm and not shrill."""
    parts = []
    for i in range(3):
        at = i * 1.1
        parts.append((at, tone(330, 0.75, end=622, tail=0.12)))
        parts.append((at, tone(415, 0.75, end=784, level=0.45, tail=0.12)))
    return place(3.3, *parts)


SOUNDS = {
    "alert": alert(),
    "touch": place(0.09, (0, tone(1568, 0.08, soft=0.004, tail=0.06))),
    "ringtone": ringtone(),
    "notification": place(0.6, (0, tone(1175, 0.11)), (0.14, tone(1568, 0.38, tail=0.3))),
    "message": place(0.55, (0, tone(988, 0.08)), (0.11, tone(988, 0.08)), (0.22, tone(1319, 0.3, tail=0.24))),
    "alarm": alarm(),
    "confirm": place(0.35, (0, tone(1047, 0.09)), (0.1, tone(1397, 0.2, tail=0.15))),
    "error": place(0.6, (0, tone(587, 0.2, end=523)), (0.26, tone(587, 0.28, end=494, tail=0.15))),
    "timer": place(3, *[(i * 0.75 + d, tone(f, 0.16)) for i in range(4) for d, f in ((0, 1319), (0.2, 1568))]),
    "hail": hail(),
    "channel": place(0.7, (0, tone(659, 0.22, end=988, tail=0.1)), (0.24, tone(1175, 0.4, tail=0.32))),
}

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, wave in SOUNDS.items():
        # The touch sound plays often, so it is softer
        wave = wave / np.abs(wave).max() * (0.35 if name == "touch" else 0.7)
        command = ["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-",
                   "-c:a", "libvorbis", "-q:a", "4", "-fflags", "+bitexact", "-flags:a", "+bitexact"]
        if name in ("ringtone", "alarm", "hail"):
            command += ["-metadata", "ANDROID_LOOP=true"]
        subprocess.run([*command, str(OUT / f"{name}.ogg")], input=wave.astype("<f4").tobytes(), check=True)
