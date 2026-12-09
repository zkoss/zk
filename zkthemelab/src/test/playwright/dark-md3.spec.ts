import { test, expect } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';
import { readTokens, Rgba, setScheme } from './dark-scan';

// HCT tolerance: |ΔTone| ≤ 2 and sqrt(ΔC² + chord²) ≤ 5, chord = 2·sqrt(C1·C2)·sin(ΔH/2); a role outside needs a
// doc/md3-deviations.json entry with its reason and bound, and a listed role back inside fails so the list stays true.

const DOC_DIR = path.resolve(__dirname, '../../../doc');
type Role = { hex: string; hue: number; chroma: number; tone: number };
const REFERENCE = JSON.parse(fs.readFileSync(path.join(DOC_DIR, 'md3-scheme-tonalspot.json'), 'utf8')) as
  { seeds: Record<string, { seed: string; roles: Record<string, Role> }> };
type Deviation = { token: string; seeds: string[]; reason: string; maxDeltaTone?: number; maxChromaDistance?: number };
const DEVIATIONS = JSON.parse(fs.readFileSync(path.join(DOC_DIR, 'md3-deviations.json'), 'utf8')) as Deviation[];

const MAX_DELTA_TONE = 2;
const MAX_CHROMA_DISTANCE = 5;

// HCT as material-color-utilities' Hct.fromInt computes it, as gen-md3-reference.mjs does for the reference.
const lin = (c: number) => { const s = c / 255; return (s <= 0.040449936 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4) * 100; };
const yFromLstar = (l: number) => { const ft = (l + 16) / 116; return (ft ** 3 > 216 / 24389 ? ft ** 3 : (116 * ft - 16) / (24389 / 27)) * 100; };
const lstarFromY = (y: number) => { const t = y / 100; return 116 * (t > 216 / 24389 ? Math.cbrt(t) : (24389 / 27 * t + 16) / 116) - 16; };
const VC = (() => {
  const [xw, yw, zw] = [95.047, 100, 108.883];
  const rW = xw * 0.401288 + yw * 0.650173 + zw * -0.051461;
  const gW = xw * -0.250268 + yw * 1.204414 + zw * 0.045854;
  const bW = xw * -0.002079 + yw * 0.048952 + zw * 0.953127;
  const la = (200 / Math.PI) * yFromLstar(50) / 100, f = 1, c = 0.69;
  const d = Math.min(1, Math.max(0, f * (1 - (1 / 3.6) * Math.exp((-la - 42) / 92))));
  const rgbD = [d * (100 / rW) + 1 - d, d * (100 / gW) + 1 - d, d * (100 / bW) + 1 - d];
  const k = 1 / (5 * la + 1), k4 = k ** 4;
  const fl = k4 * la + 0.1 * (1 - k4) ** 2 * Math.cbrt(5 * la);
  const n = yFromLstar(50) / yw, z = 1.48 + Math.sqrt(n), nbb = 0.725 / n ** 0.2;
  const rgbA = [rW, gW, bW].map((w, i) => { const t = ((fl * rgbD[i] * w) / 100) ** 0.42; return (400 * t) / (t + 27.13); });
  const aw = (2 * rgbA[0] + rgbA[1] + 0.05 * rgbA[2]) * nbb;
  return { n, aw, nbb, c, nc: f, rgbD, fl, fLRoot: fl ** 0.25, z };
})();

function hct([r8, g8, b8]: number[]): { hue: number; chroma: number; tone: number } {
  const [r, g, b] = [lin(r8), lin(g8), lin(b8)];
  const x = 0.41233895 * r + 0.35762064 * g + 0.18051042 * b;
  const y = 0.2126 * r + 0.7152 * g + 0.0722 * b;
  const z = 0.01932141 * r + 0.11916382 * g + 0.95034478 * b;
  const [rA, gA, bA] = [
    0.401288 * x + 0.650173 * y - 0.051461 * z,
    -0.250268 * x + 1.204414 * y + 0.045854 * z,
    -0.002079 * x + 0.048952 * y + 0.953127 * z,
  ].map((v, i) => {
    const dv = VC.rgbD[i] * v, af = ((VC.fl * Math.abs(dv)) / 100) ** 0.42;
    return (Math.sign(dv) * 400 * af) / (af + 27.13);
  });
  const a = (11 * rA - 12 * gA + bA) / 11, bb = (rA + gA - 2 * bA) / 9;
  const u = (20 * rA + 20 * gA + 21 * bA) / 20, p2 = (40 * rA + 20 * gA + bA) / 20;
  const deg = (Math.atan2(bb, a) * 180) / Math.PI;
  const hue = deg < 0 ? deg + 360 : deg >= 360 ? deg - 360 : deg;
  const j = 100 * ((p2 * VC.nbb) / VC.aw) ** (VC.c * VC.z);
  const eHue = 0.25 * (Math.cos(((hue < 20.14 ? hue + 360 : hue) * Math.PI) / 180 + 2) + 3.8);
  const t = ((50000 / 13) * eHue * VC.nc * VC.nbb * Math.hypot(a, bb)) / (u + 0.305);
  const chroma = t ** 0.9 * (1.64 - 0.29 ** VC.n) ** 0.73 * Math.sqrt(j / 100);
  return { hue, chroma, tone: lstarFromY(y) };
}

function distance(ours: { hue: number; chroma: number; tone: number }, md3: Role) {
  const dHue = Math.min(Math.abs(ours.hue - md3.hue), 360 - Math.abs(ours.hue - md3.hue));
  const chord = 2 * Math.sqrt(ours.chroma * md3.chroma) * Math.sin((dHue * Math.PI) / 360);
  return { tone: Math.abs(ours.tone - md3.tone), chroma: Math.hypot(ours.chroma - md3.chroma, chord) };
}

const hexToRgb = (hex: string) => [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16));

test.describe('dark-md3', () => {
  test('the reference has every seed and role, and the HCT here matches the generator\'s', () => {
    const seeds = Object.entries(REFERENCE.seeds);
    expect(seeds.length, 'seeds in md3-scheme-tonalspot.json').toBeGreaterThan(0);
    for (const [name, { roles }] of seeds) {
      expect(Object.keys(roles).length, `${name}: roles`).toBeGreaterThan(0);
      for (const [token, md3] of Object.entries(roles)) {
        const ours = hct(hexToRgb(md3.hex));
        const at = `${name} ${token} ${md3.hex}`;
        expect(Math.abs(ours.tone - md3.tone), `${at}: tone`).toBeLessThan(0.01);
        expect(Math.abs(ours.chroma - md3.chroma), `${at}: chroma`).toBeLessThan(0.01);
        if (md3.chroma > 1) expect(distance(ours, md3).chroma, `${at}: hue`).toBeLessThan(0.01);
      }
    }
  });

  for (const [name, { roles }] of Object.entries(REFERENCE.seeds)) {
    test(`${name} — the dark roles follow the MD3 TonalSpot scheme`, async ({ page }) => {
      await page.goto('/button.zul', { waitUntil: 'networkidle' });
      if (name !== 'stock') await page.evaluate((b) => { document.documentElement.dataset.brand = b; }, name);
      await setScheme(page, 'dark');
      const ours = await readTokens(page, Object.keys(roles).map(t => `--zk-color-${t}`));
      const failures: string[] = [];
      for (const [token, md3] of Object.entries(roles)) {
        const rgba: Rgba = ours[`--zk-color-${token}`];
        if (rgba[3] < 1) { failures.push(`${token} is translucent (${rgba}); MD3 roles are opaque`); continue; }
        const o = hct(rgba);
        const d = distance(o, md3);
        const deviation = DEVIATIONS.find(e => e.token === token && e.seeds.includes(name));
        const maxTone = deviation?.maxDeltaTone ?? MAX_DELTA_TONE, maxChroma = deviation?.maxChromaDistance ?? MAX_CHROMA_DISTANCE;
        const at = `${token}: ours rgb(${rgba.slice(0, 3).join(', ')}) HCT ${o.hue.toFixed(1)}/${o.chroma.toFixed(1)}/${o.tone.toFixed(1)}, `
          + `MD3 ${md3.hex} HCT ${md3.hue.toFixed(1)}/${md3.chroma.toFixed(1)}/${md3.tone.toFixed(1)}, `
          + `ΔTone ${d.tone.toFixed(2)}, chroma distance ${d.chroma.toFixed(2)}`;
        if (d.tone > maxTone || d.chroma > maxChroma) failures.push(`${at} > ${deviation ? 'the listed deviation\'s ' : ''}${maxTone} / ${maxChroma}`);
        else if (deviation && d.tone <= MAX_DELTA_TONE && d.chroma <= MAX_CHROMA_DISTANCE)
          failures.push(`${at}: back within ${MAX_DELTA_TONE} / ${MAX_CHROMA_DISTANCE}, drop it from md3-deviations.json`);
      }
      expect(failures, failures.join('\n')).toEqual([]);
    });
  }

  test('every deviation names a role and a seed of the reference, a reason, and a bound past the default', () => {
    for (const d of DEVIATIONS) {
      expect(d.reason.trim(), `${d.token}: reason`).not.toBe('');
      expect((d.maxDeltaTone ?? 0) > MAX_DELTA_TONE || (d.maxChromaDistance ?? 0) > MAX_CHROMA_DISTANCE,
        `${d.token}: maxDeltaTone or maxChromaDistance above the default`).toBe(true);
      for (const seed of d.seeds) expect(REFERENCE.seeds[seed]?.roles[d.token], `${d.token} / ${seed} in the reference`).toBeDefined();
    }
  });
});
