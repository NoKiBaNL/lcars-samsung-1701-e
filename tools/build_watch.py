"""Makes the watch face and its preview image from one list of shapes, so both always look the same.

Run: python tools/build_watch.py   (needs rsvg-convert and the font Antonio for the preview)
"""
import math
import pathlib
import re
import subprocess

RES = pathlib.Path("watch/src/main/res")
SIZE = 450
NAMES = ["amber", "classic", "blue", "slate", "steel", "red_alert"]
# The order of the colours in Palette.java, without the text: a watch face can have at most five colours
FRAME, BLOCK, AUX, DEEP, ACTIVE = range(5)


def palettes():
    """Reads the colours from the phone app, so they are written down only once."""
    source = pathlib.Path("app/src/main/java/io/github/nokibanl/amberconsole/Palette.java").read_text()
    rows = re.findall(r"\{((?:0xFF[0-9A-F]{6}(?:, )?){8})\}", source)
    return [["#" + value[4:] for value in row.split(", ")][1:6] for row in rows]


# Start and end in degrees from 12 o'clock, clockwise. The right side stays open for the battery.
RING = [(182, 226, AUX), (228, 262, BLOCK), (264, 322, FRAME), (324, 334, ACTIVE), (336, 360, DEEP), (2, 28, BLOCK)]
BATTERY = (60, 120)
RADIUS, THICK = 205, 24
# x, y, width, height, colour
BARS = [(96, 142, 150, 12, FRAME), (250, 142, 20, 12, ACTIVE), (274, 142, 72, 12, BLOCK),
        (96, 296, 60, 7, DEEP), (160, 296, 110, 7, AUX), (274, 296, 72, 7, FRAME)]


def color(role):
    return f"[CONFIGURATION.colours.{role}]"


def arc(start, end, role, inside=""):
    size = 2 * RADIUS
    stroke = f'<Stroke color="{color(role)}" thickness="{THICK}" cap="BUTT" />'
    return (f'        <Arc centerX="225" centerY="225" width="{size}" height="{size}" startAngle="{start}" endAngle="{end}">'
            f"{inside}{stroke}</Arc>")


def part(shapes, alpha=""):
    return f'    <PartDraw x="0" y="0" width="{SIZE}" height="{SIZE}">\n{alpha}{shapes}\n    </PartDraw>'


def text(y, height, size, role, content, hide=True):
    variant = '      <Variant mode="AMBIENT" target="alpha" value="0" />\n' if hide else ""
    return (f'    <PartText x="60" y="{y}" width="330" height="{height}">\n{variant}'
            f'      <Text align="CENTER"><Font family="antonio" size="{size}" color="{color(role)}">{content}</Font></Text>\n    </PartText>')


def time(role, alpha, ambient):
    return (f'      <TimeText format="hh:mm" hourFormat="SYNC_TO_DEVICE" align="CENTER" x="0" y="0" width="{SIZE}" height="130" alpha="{alpha}">\n'
            f'        <Variant mode="AMBIENT" target="alpha" value="{ambient}" />\n'
            f'        <Font family="antonio" size="112" color="{color(role)}" />\n      </TimeText>')


def face(colors):
    dim = '        <Variant mode="AMBIENT" target="alpha" value="0" />\n'
    options = "\n".join(f'      <ColorOption id="{name}" displayName="{name}" colors="{" ".join(row)}" />' for name, row in zip(NAMES, colors))
    ring = "\n".join(arc(*block) for block in RING)
    bars = "\n".join(f'        <Rectangle x="{x}" y="{y}" width="{w}" height="{h}"><Fill color="{color(role)}" /></Rectangle>' for x, y, w, h, role in BARS)
    start, end = BATTERY
    # Fills from the bottom to the top
    level = f'<Transform target="startAngle" value="{end} - [BATTERY_PERCENT] * {(end - start) / 100}" />'
    battery = arc(start, end, DEEP) + "\n" + arc(start, end, ACTIVE, level)
    date = "<Upper><Template>%s %d %s<Parameter expression=\"[DAY_OF_WEEK_S]\" /><Parameter expression=\"[DAY]\" /><Parameter expression=\"[MONTH_S]\" /></Template></Upper>"
    power = "<Template>%d%%<Parameter expression=\"[BATTERY_PERCENT]\" /></Template>"
    return f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Made by tools/build_watch.py. Change that file instead. -->
<WatchFace width="{SIZE}" height="{SIZE}">
  <Metadata key="CLOCK_TYPE" value="DIGITAL" />
  <Metadata key="PREVIEW_TIME" value="10:08:32" />
  <UserConfigurations>
    <ColorConfiguration id="colours" displayName="colours" screenReaderText="colours" defaultValue="amber">
{options}
    </ColorConfiguration>
  </UserConfigurations>
  <Scene backgroundColor="#FF000000">
    <!-- The ring and the bars. They go off when the watch rests, to save power and the screen. -->
{part(ring + chr(10) + bars + chr(10) + battery, dim)}
{text(92, 44, 30, ACTIVE, date)}
    <DigitalClock x="0" y="160" width="{SIZE}" height="130">
{time(ACTIVE, 255, 0)}
{time(DEEP, 0, 255)}
    </DigitalClock>
{text(372, 34, 24, AUX, power)}
    <!-- One place where the user chooses what shows. It starts with the steps. -->
    <ComplicationSlot x="125" y="312" width="200" height="54" slotId="0" displayName="extra" supportedTypes="SHORT_TEXT EMPTY">
      <Variant mode="AMBIENT" target="alpha" value="0" />
      <DefaultProviderPolicy defaultSystemProvider="STEP_COUNT" defaultSystemProviderType="SHORT_TEXT" />
      <BoundingBox x="0" y="0" width="200" height="54" />
      <Complication type="SHORT_TEXT">
        <PartText x="0" y="0" width="200" height="54">
          <Text align="CENTER" ellipsis="TRUE"><Font family="antonio" size="34" color="{color(ACTIVE)}"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text>
        </PartText>
      </Complication>
    </ComplicationSlot>
  </Scene>
</WatchFace>
"""


def svg(row, resting=False):
    """The same shapes for the preview, with example values."""
    def point(angle, radius):
        turn = math.radians(angle - 90)
        return f"{225 + radius * math.cos(turn):.2f} {225 + radius * math.sin(turn):.2f}"

    def ring(start, end, role):
        return f'<path d="M{point(start, RADIUS)}A{RADIUS} {RADIUS} 0 0 1 {point(end, RADIUS)}" fill="none" stroke="{row[role]}" stroke-width="{THICK}"/>'

    def words(y, size, role, content):
        # Android puts text on the middle of its box
        return f'<text x="225" y="{y + size * 0.36:.1f}" font-family="Antonio" font-size="{size}" text-anchor="middle" fill="{row[role]}">{content}</text>'

    shapes = [words(225, 112, DEEP if resting else ACTIVE, "10:08")]
    if not resting:
        start, end = BATTERY
        shapes += [ring(*block) for block in RING] + [ring(start, end, DEEP), ring(end - (end - start) * 0.82, end, ACTIVE)]
        shapes += [f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{row[role]}"/>' for x, y, w, h, role in BARS]
        shapes += [words(114, 30, ACTIVE, "WED 30 DEC"), words(339, 34, ACTIVE, "6248"), words(389, 24, AUX, "82%")]
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {SIZE} {SIZE}"><circle cx="225" cy="225" r="225"/>{"".join(shapes)}</svg>')


if __name__ == "__main__":
    schemes = palettes()
    if len(schemes) != len(NAMES):
        raise SystemExit("The number of schemes in Palette.java has changed")
    (RES / "raw/watchface.xml").write_text(face(schemes))
    subprocess.run(["rsvg-convert", "-w", str(SIZE), "-o", str(RES / "drawable-nodpi/preview.png")], input=svg(schemes[0]).encode(), check=True)
    pathlib.Path("docs").mkdir(exist_ok=True)
    row = "".join(f'<g transform="translate({i % 3 * 480 + 15} {i // 3 * 480 + 15})">{re.sub("</?svg[^>]*>", "", svg(s))}</g>' for i, s in enumerate(schemes))
    sheet = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 960"><rect width="1440" height="960" fill="#333"/>{row}</svg>'
    subprocess.run(["rsvg-convert", "-w", "1000", "-o", "docs/watch.png"], input=sheet.encode(), check=True)
