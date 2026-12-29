// Builds the icon pack: SVG sources, PNG files, appfilter.xml, drawable.xml and Glyphs.java.
//
//   npm install --no-save @material-symbols/svg-700@0.51.0
//   node tools/build_icons.mjs path/to/lawnicons/app/assets/appfilter.xml
//
// Needs rsvg-convert (librsvg) and the font Antonio installed for the calendar numbers.
// Component names come from Lawnicons (Apache 2.0) and tools/extra-components.txt.
// They are never guessed: a wrong name would silently leave an app without its icon.
import fs from 'node:fs';
import { execFileSync } from 'node:child_process';

const symbols = process.env.SYMBOLS ?? 'node_modules/@material-symbols/svg-700/rounded/';
const res = 'app/src/main/res/';
const C = { frame: '#EC943A', block: '#C082A9', aux: '#C47D69', deep: '#9C698A', active: '#F3B77A', surface: '#2B1B27' };

const glyph = (name) => fs.readFileSync(`${symbols}${name}-fill.svg`, 'utf8').match(/ d="([^"]+)"/)[1];

// Every kind of app has its own colours and its own shape, so colour is never the only sign.
// "at" is the centre of the symbol inside the 64 x 64 icon.
const kinds = {
  com: { main: C.block, side: C.frame, at: [41.5, 32],
    draw: (m, s) => `<path d="M16 0V64A24 24 0 0 1 0 42V22A24 24 0 0 1 16 0Z" fill="${s}"/><path d="M19 0H58A6 6 0 0 1 64 6V58A6 6 0 0 1 58 64H19Z" fill="${m}"/>` },
  media: { main: C.frame, side: C.block, at: [40.5, 38.5],
    draw: (m, s) => `<path d="M24 0H58A6 6 0 0 1 64 6V10H24A10 10 0 0 0 14 20V64H6A6 6 0 0 1 0 58V24A24 24 0 0 1 24 0Z" fill="${s}"/><path d="M25 13H64V58A6 6 0 0 1 58 64H17V21A8 8 0 0 1 25 13Z" fill="${m}"/>` },
  plan: { main: C.aux, side: C.active, at: [41.5, 32],
    draw: (m, s) => `<path d="M16 0V38H0V22A24 24 0 0 1 16 0Z" fill="${s}"/><path d="M0 41H16V64H6A6 6 0 0 1 0 58Z" fill="${m}"/><path d="M19 0H58A6 6 0 0 1 64 6V58A6 6 0 0 1 58 64H19Z" fill="${m}"/>` },
  travel: { main: C.deep, side: C.aux, at: [22.5, 32],
    draw: (m, s) => `<path d="M48 0V64A24 24 0 0 0 64 42V22A24 24 0 0 0 48 0Z" fill="${s}"/><path d="M45 0H6A6 6 0 0 0 0 6V58A6 6 0 0 0 6 64H45Z" fill="${m}"/>` },
  sys: { main: C.active, side: C.deep, at: [40.5, 25.5],
    draw: (m, s) => `<path d="M24 64H58A6 6 0 0 0 64 58V54H24A10 10 0 0 1 14 44V0H6A6 6 0 0 0 0 6V40A24 24 0 0 0 24 64Z" fill="${s}"/><path d="M25 51H64V6A6 6 0 0 0 58 0H17V43A8 8 0 0 0 25 51Z" fill="${m}"/>` },
};
const tile = (kind, inner) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">${kinds[kind].draw(kinds[kind].main, kinds[kind].side)}${inner}</svg>\n`;
const symbolAt = (name, [x, y], size) => `<path transform="translate(${x - size / 2} ${y + size / 2}) scale(${size / 960})" d="${glyph(name)}"/>`;

fs.rmSync('icons', { recursive: true, force: true });
fs.mkdirSync('icons', { recursive: true });
for (const f of fs.readdirSync(res + 'drawable-nodpi')) if (/^(ic|cal)_|^icon_back/.test(f)) fs.rmSync(`${res}drawable-nodpi/${f}`);
const save = (id, svg) => {
  fs.writeFileSync(`icons/${id}.svg`, svg);
  execFileSync('rsvg-convert', ['-w', '192', '-h', '192', `icons/${id}.svg`, '-o', `${res}drawable-nodpi/${id}.png`]);
};

const known = new Map();
const lines = [...fs.readFileSync(process.argv[2], 'utf8').matchAll(/<(?:item|calendar) component="ComponentInfo\{([^}]+)\}"/g)].map((m) => m[1]);
lines.push(...fs.readFileSync('tools/extra-components.txt', 'utf8').split('\n').filter((l) => l && l[0] !== '#'));
// The list comes from another project, so nothing that could break out of our XML gets in
const valid = /^[^\s"'<>&\/]+\/[^\s"'<>&\/]+$/;
for (const c of lines.filter((l) => valid.test(l))) { const p = c.split('/')[0]; known.set(p, (known.get(p) ?? new Set()).add(c)); }

const titles = { com: 'Contact and web', media: 'Media', plan: 'Daily life', travel: 'Travel', sys: 'System and smart home' };
const filter = [], picker = [], unmatched = []; let last = '', count = 0;
for (const line of fs.readFileSync('tools/icons.txt', 'utf8').split('\n')) {
  if (!line || line[0] === '#') continue;
  const [name, symbol, kind, packages] = line.split('|');
  const id = 'ic_' + name.toLowerCase().replace(/\+/g, '_plus').replace(/[^a-z0-9]+/g, '_').replace(/_$/, '');
  save(id, tile(kind, symbolAt(symbol, kinds[kind].at, 34)));
  if (kind !== last) picker.push(`  <category title="${titles[last = kind]}" />`);
  picker.push(`  <item drawable="${id}" />`); count++;
  const found = packages.split(',').flatMap((p) => [...(known.get(p) ?? [])]);
  if (!found.length) unmatched.push(name);
  for (const c of found) {
    // The day icons only make sense for the two calendar apps
    if (/^com\.(samsung|google)\.android\.calendar\//.test(c)) filter.push(`  <calendar component="ComponentInfo{${c}}" prefix="cal_" />`);
    filter.push(`  <item component="ComponentInfo{${c}}" drawable="${id}" />`);
  }
}
picker.push('  <category title="Calendar days" />');
for (let d = 1; d <= 31; d++) {
  save(`cal_${d}`, tile('plan', `<text x="41.5" y="43" font-family="Antonio" font-weight="500" font-size="30" text-anchor="middle">${d}</text>`));
  picker.push(`  <item drawable="cal_${d}" />`);
}
// Behind apps without an icon of their own. Symmetrical, because the launcher centres the original icon.
save('icon_back', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><path d="M18 0H58A6 6 0 0 1 64 6V8H3A18 18 0 0 1 18 0Z" fill="${C.frame}"/><path d="M0 11H64V53H0Z" fill="${C.surface}"/><path d="M3 56H64V58A6 6 0 0 1 58 64H18A18 18 0 0 1 3 56Z" fill="${C.block}"/></svg>\n`);

const head = '<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by tools/build_icons.mjs. Change tools/icons.txt instead. -->\n<resources>\n';
const appfilter = `${head}  <iconback img1="icon_back" />\n  <scale factor="0.6" />\n${filter.join('\n')}\n</resources>\n`;
const drawable = `${head}  <version>1</version>\n${picker.join('\n')}\n</resources>\n`;
// Some launchers read these files from res/xml, others from assets
for (const [name, xml] of [['appfilter', appfilter], ['drawable', drawable]]) {
  fs.writeFileSync(`${res}xml/${name}.xml`, xml);
  fs.writeFileSync(`app/src/main/assets/${name}.xml`, xml);
}

const used = { RAIN: 'rainy', CLOUD: 'cloud', PARTLY: 'partly_cloudy_day', SUN: 'sunny', NIGHT: 'bedtime', SNOW: 'weather_snowy', FOG: 'foggy', STORM: 'thunderstorm',
  BATTERY: 'battery_5_bar', CHARGING: 'bolt', CALL: 'call', CAMERA: 'photo_camera', TORCH: 'flashlight_on', HOME: 'home', FREE: 'event_available', OFFLINE: 'cloud_off', LOCK: 'lock', SYNC: 'sync', PLACE: 'location_on' };
fs.writeFileSync('app/src/main/java/io/github/nokibanl/amberconsole/Glyphs.java', `package io.github.nokibanl.amberconsole;

/** Outlines of Material Symbols (Apache 2.0). Generated by tools/build_icons.mjs. */
final class Glyphs {
    private Glyphs() {}

${Object.entries(used).map(([k, v]) => `    static final String ${k} = "${glyph(v)}";`).join('\n')}
}
`);
console.log(`${count} app icons, ${filter.length} component lines, no component known for: ${unmatched.join(', ')}`);
