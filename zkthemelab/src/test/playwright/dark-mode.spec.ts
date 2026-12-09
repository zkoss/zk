import { test, expect, Locator, Page } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';
import { AGGREGATE_PAGES } from './aggregate-pages';
import { expectVariantSectionShots, VARIANT_PAGES } from './variant-gallery';
import { contrast, cssToRgba, DARK, isAllowed, LIGHT, oklabL, over, readAllowed, readElementColors, readTokens, Rgba, scanContrast, ScanResult,
  scanResidual, setScheme, TextHit } from './dark-scan';

const WEB_DIR = path.resolve(__dirname, '../../main/webapp/web');
const pages = fs.readdirSync(WEB_DIR)
  .filter(f => f.endsWith('.zul'))
  .map(f => f.replace(/\.zul$/, ''))
  .filter(name => !AGGREGATE_PAGES.includes(name))
  .sort();


const ROLE_TOKENS = [
  'primary', 'on-primary', 'primary-container', 'on-primary-container',
  'secondary', 'on-secondary', 'secondary-container', 'on-secondary-container',
  'error', 'on-error', 'error-container', 'on-error-container',
  'warning', 'on-warning', 'warning-container', 'on-warning-container',
  'success', 'on-success', 'success-container', 'on-success-container',
  'background', 'on-background', 'surface', 'on-surface', 'surface-variant', 'on-surface-variant',
  'surface-container-lowest', 'surface-container-low', 'surface-container', 'surface-container-high',
  'surface-container-highest', 'outline', 'outline-variant', 'inverse-surface', 'inverse-on-surface',
  'inverse-primary', 'disabled', 'disabled-container', 'status-success', 'status-warning', 'status-error',
  'status-info', 'status-neutral', 'on-status', 'primary-fill', 'secondary-fill', 'success-fill', 'warning-fill',
  'error-fill', 'status-info-fill', 'status-info-container', 'on-status-info-container', 'light', 'on-light', 'dark', 'on-dark',
].map(t => `--zk-color-${t}`);

const PAIRS: [string, string, number][] = [
  ['on-primary', 'primary', 4.5], ['on-primary', 'primary-fill', 4.5],
  ['on-primary-container', 'primary-container', 4.5],
  ['on-secondary', 'secondary', 4.5], ['on-secondary', 'secondary-fill', 4.5],
  ['on-secondary-container', 'secondary-container', 4.5],
  ['on-error', 'error', 4.5], ['on-error', 'error-fill', 4.5], ['on-error-container', 'error-container', 4.5],
  ['on-warning', 'warning', 4.5], ['on-warning', 'warning-fill', 4.5],
  ['on-warning-container', 'warning-container', 4.5],
  ['on-success', 'success', 4.5], ['on-success', 'success-fill', 4.5],
  ['on-success-container', 'success-container', 4.5],
  ['on-status', 'status-info-fill', 4.5],
  ['on-surface', 'surface', 4.5], ['on-surface', 'surface-container-highest', 4.5],
  ['on-surface-variant', 'surface', 4.5], ['on-surface-variant', 'surface-container-highest', 4.5],
  ['on-background', 'background', 4.5], ['inverse-on-surface', 'inverse-surface', 4.5],
  ['primary', 'surface', 4.5], ['primary', 'surface-container-high', 4.5],
  ['error', 'surface', 4.5], ['inverse-primary', 'inverse-surface', 3],
  ['outline', 'surface', 3], ['on-light', 'light', 4.5], ['on-dark', 'dark', 4.5],
  ['on-status-info-container', 'status-info-container', 4.5],
];

const LADDER = ['surface-container-lowest', 'surface', 'surface-container-low', 'surface-container',
  'surface-container-high', 'surface-container-highest'];

// What PageRenderer.outThemeStyle renders for a hex org.zkoss.theme.marble.brand, after the theme stylesheets.
const hexSeedStyle = (seed: string) => `:root{--zk-color-primary:${seed}}`
  + `:root:where([data-color-scheme=dark],[data-color-scheme=auto]){--zk-color-primary:light-dark(${seed},`
  + `oklch(from ${seed} 0.83 min(0.09, c) h))}`;

const SEEDS: { name: string; brand?: string; style?: string }[] = [
  { name: 'stock' },
  { name: 'slate', brand: 'slate' },
  { name: 'copper', brand: 'copper' },
  { name: 'hex #6a1b9a', style: hexSeedStyle('#6a1b9a') },
  { name: 'hex #00897b', style: hexSeedStyle('#00897b') },
  { name: 'hex #fbc02d', style: hexSeedStyle('#fbc02d') },
];

test.describe('dark-switch', () => {
  const MATRIX: [string | null, 'light' | 'dark', boolean, 'light' | 'dark'][] = [
    [null, 'light', false, 'light'], [null, 'dark', false, 'light'],
    ['light', 'light', false, 'light'], ['light', 'dark', false, 'light'],
    ['dark', 'light', false, 'dark'], ['dark', 'dark', false, 'dark'],
    ['auto', 'light', false, 'light'], ['auto', 'dark', false, 'dark'],
    ['dark', 'dark', true, 'light'], ['auto', 'dark', true, 'light'],
  ];
  for (const [attr, os, print, expected] of MATRIX) {
    test(`${attr ?? 'none'} on a ${os} OS${print ? ', print' : ''} is ${expected}`, async ({ page }) => {
      await page.emulateMedia({ colorScheme: os, media: print ? 'print' : 'screen' });
      await page.goto('/window.zul', { waitUntil: 'networkidle' });
      await setScheme(page, attr);
      const t = await readTokens(page, ['--zk-color-surface', '--zk-color-on-surface']);
      const win = await readElementColors(page, '.z-window-content');
      const isExpected = expected === 'dark' ? DARK : LIGHT;
      expect(isExpected(t['--zk-color-surface']), `surface ${t['--zk-color-surface']}`).toBe(true);
      expect(isExpected(win.bg), `window content background ${win.bg}`).toBe(true);
      expect(contrast(win.fg, win.bg), 'window text on its background').toBeGreaterThanOrEqual(4.5);
    });
  }

  test('the light branch equals the palette without the attribute', async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    for (const seed of SEEDS) {
      if (seed.style) await page.addStyleTag({ content: seed.style });
      await page.evaluate((b) => {
        if (b) document.documentElement.dataset.brand = b; else delete document.documentElement.dataset.brand;
      }, seed.brand ?? null);
      await setScheme(page, null);
      const none = await readTokens(page, ROLE_TOKENS);
      for (const attr of ['light', 'auto']) {
        await setScheme(page, attr);
        expect(await readTokens(page, ROLE_TOKENS), `${seed.name}, ${attr} on a light OS`).toEqual(none);
      }
      await setScheme(page, 'dark');
      const dark = await readTokens(page, ROLE_TOKENS);
      expect(dark['--zk-color-surface'], `${seed.name}: dark differs`).not.toEqual(none['--zk-color-surface']);
    }
  });
});

test.describe('dark-contrast', () => {
  for (const seed of SEEDS) {
    test(`${seed.name}: role pairs keep AA and the container ladder rises`, async ({ page }) => {
      await page.goto('/button.zul', { waitUntil: 'networkidle' });
      if (seed.style) await page.addStyleTag({ content: seed.style });
      if (seed.brand) await page.evaluate((b) => { document.documentElement.dataset.brand = b; }, seed.brand);
      await setScheme(page, 'dark');
      const t = await readTokens(page, ROLE_TOKENS);
      const failures: string[] = [];
      for (const [fg, bg, min] of PAIRS) {
        const ratio = contrast(t[`--zk-color-${fg}`], t[`--zk-color-${bg}`]);
        if (ratio < min) failures.push(`${fg} on ${bg}: ${ratio.toFixed(2)} < ${min}`);
      }
      const ladder = LADDER.map(n => oklabL(t[`--zk-color-${n}`]));
      for (let i = 1; i < ladder.length; i++) {
        if (!(ladder[i] > ladder[i - 1])) {
          failures.push(`${LADDER[i]} L ${ladder[i].toFixed(3)} is not above ${LADDER[i - 1]} L ${ladder[i - 1].toFixed(3)}`);
        }
      }
      expect(failures, failures.join('\n')).toEqual([]);
    });
  }
});

async function readLocatorColors(target: Locator): Promise<{ bg: Rgba; fg: Rgba }> {
  return target.evaluate((el) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const rgba = (css: string): [number, number, number, number] => {
      ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      return [d[0], d[1], d[2], d[3] / 255];
    };
    let bg: [number, number, number, number] = [255, 255, 255, 1];
    for (let e: Element | null = el; e; e = e.parentElement) {
      const c = rgba(getComputedStyle(e).backgroundColor);
      if (c[3] > 0.5) { bg = c; break; }
    }
    return { bg, fg: rgba(getComputedStyle(el).color) };
  });
}

const NEAR_WHITE_L = 0.9;
const RESIDUAL_DIR = path.resolve(__dirname, '../../../test-results/dark-residual');

test.describe('dark-residual', () => {
  for (const comp of pages) {
    test(comp, async ({ page }) => {
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await setScheme(page, 'dark');
      const found = await page.evaluate(scanResidual, NEAR_WHITE_L);
      fs.mkdirSync(RESIDUAL_DIR, { recursive: true });
      fs.writeFileSync(path.join(RESIDUAL_DIR, `${comp}.json`), JSON.stringify(found, null, 1));
      expect(found.docL, `${comp}: document background ${found.docBg}`).toBeLessThan(0.3);
    });
  }
});

test.describe('dark-residual-parts', () => {
  test('badge — every badge keeps its fill off near-white and its count legible', async ({ page }) => {
    await page.goto('/badge.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const badges = await page.locator('.z-badge-content:visible, .z-badge-dot:visible').all();
    expect(badges.length, 'badges on badge.zul').toBeGreaterThan(0);
    const failures: string[] = [];
    for (const badge of badges) {
      const { bg, fg } = await readLocatorColors(badge);
      if (oklabL(bg) > NEAR_WHITE_L) failures.push(`fill ${bg} is near-white`);
      if ((await badge.innerText()).trim() && contrast(fg, bg) < 4.5) failures.push(`count ${fg} on ${bg}: ${contrast(fg, bg).toFixed(2)}`);
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });

  test('carousel — the arrows and the indicators keep a light glyph on the dark scrim', async ({ page }) => {
    await page.goto('/carousel.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const arrows = await page.locator('.z-carousel-arrow:visible').all();
    expect(arrows.length, 'arrows on carousel.zul').toBeGreaterThan(0);
    for (const arrow of arrows) {
      const { bg, fg } = await readLocatorColors(arrow);
      expect(contrast(fg, bg), `arrow ${fg} on ${bg}`).toBeGreaterThanOrEqual(3);
    }
    const ring = await page.locator('.z-carousel-indicator:not(.z-carousel-indicator-active):visible').first()
      .evaluate(el => getComputedStyle(el, '::before').borderTopColor);
    const [onSurface] = Object.values(await readTokens(page, ['--zk-color-on-surface']));
    expect(await cssToRgba(page, ring), 'indicator ring is the light voice').toEqual(onSurface);
  });

  test('loading — the busy indicator and the apply mask take a dark tint', async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    await page.evaluate(() => {
      const w = window as unknown as { zAu: { cmd0: { showBusy(...args: string[]): void } };
        zk: { Widget: { $(n: Element): { uuid: string } } } };
      w.zAu.cmd0.showBusy('Loading');
      w.zAu.cmd0.showBusy(w.zk.Widget.$(document.querySelector('.z-button')!).uuid, 'Loading');
    });
    const failures: string[] = [];
    for (const sel of ['.z-loading-indicator', '.z-apply-loading-indicator']) {
      const part = page.locator(`${sel}:visible`).first();
      await expect(part, `${sel} shows`).toBeVisible();
      const { bg, fg } = await readLocatorColors(part);
      if (oklabL(bg) > 0.5) failures.push(`${sel} background ${bg} is light`);
      if (contrast(fg, bg) < 4.5) failures.push(`${sel} text ${fg} on ${bg}: ${contrast(fg, bg).toFixed(2)}`);
    }
    for (const sel of ['.z-modal-mask', '.z-apply-mask']) {
      const tint = await page.locator(`${sel}:visible`).first().evaluate(el => getComputedStyle(el).backgroundColor);
      const c = await cssToRgba(page, tint);
      if (c[3] > 0 && oklabL(c) > 0.5) failures.push(`${sel} tint ${tint} is light`);
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });

  const MASKED_GLYPHS: [string, string][] = [
    ['checkbox', '.z-checkbox-on > .z-checkbox-mold'],
    ['checkbox', '.z-checkbox-indeterminate > .z-checkbox-mold, .z-checkbox-tristate-indeterminate > .z-checkbox-mold'],
    ['tree', '.z-treerow-selected .z-treerow-icon.z-icon-check'],
    ['tree', '.z-treerow-partial .z-treerow-icon.z-icon-minus, .z-treecol-icon.z-icon-minus'],
    ['listbox', '.z-listitem-selected .z-listitem-icon.z-icon-check'],
  ];
  for (const [comp, selector] of MASKED_GLYPHS) {
    test(`${comp} — the ${selector.split(',')[0]} glyph is painted in on-primary in dark`, async ({ page }) => {
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await setScheme(page, 'dark');
      const target = page.locator(selector).first();
      await expect(target, `${selector} on ${comp}.zul`).toHaveCount(1);
      const glyph = await target.evaluate((el) => {
        const cs = getComputedStyle(el, '::after');
        return { color: cs.backgroundColor, mask: cs.maskImage || cs.webkitMaskImage };
      });
      const [onPrimary] = Object.values(await readTokens(page, ['--zk-color-on-primary']));
      expect(glyph.mask, 'the glyph is a mask').not.toBe('none');
      expect(await cssToRgba(page, glyph.color), 'the glyph colour').toEqual(onPrimary);
    });
  }
});

test.describe('dark-adopter', () => {
  test('a later :root knob override wins in dark', async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await page.addStyleTag({ content: ':root{--zk-button-bg:rgb(1, 2, 3)}' });
    await setScheme(page, 'dark');
    const bg = await page.evaluate(() => getComputedStyle(document.querySelector('.z-button:not([disabled])')!).backgroundColor);
    expect(bg).toBe('rgb(1, 2, 3)');
  });

  test('a later :root seed override wins in dark and the family follows it', async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await page.addStyleTag({ content: ':root{--zk-color-primary:#6a1b9a}' });
    await setScheme(page, 'dark');
    const t = await readTokens(page, ['--zk-color-primary', '--zk-color-primary-container', '--zk-color-on-primary']);
    expect(t['--zk-color-primary'].slice(0, 3)).toEqual([106, 27, 154]);
    const [r, , b] = t['--zk-color-primary-container'];
    expect(b, 'the container keeps the purple hue').toBeGreaterThan(r);
    expect(contrast(t['--zk-color-on-primary'], t['--zk-color-primary'])).toBeGreaterThanOrEqual(4.5);
  });

  for (const seed of ['#333333', '#000000']) {
    test(`an achromatic hex seed ${seed} keeps a grey primary family in dark`, async ({ page }) => {
      await page.goto('/button.zul', { waitUntil: 'networkidle' });
      await page.addStyleTag({ content: hexSeedStyle(seed) });
      await setScheme(page, 'dark');
      const family = ['primary', 'on-primary', 'primary-container', 'on-primary-container', 'primary-fill',
        'secondary', 'secondary-container', 'on-secondary-container', 'inverse-primary'].map(n => `--zk-color-${n}`);
      const t = await readTokens(page, family);
      const tinted = family.filter(n => Math.max(...t[n].slice(0, 3)) - Math.min(...t[n].slice(0, 3)) > 2)
        .map(n => `${n} rgb(${t[n].slice(0, 3).join(', ')})`);
      expect(tinted, 'a grey seed has no hue to carry').toEqual([]);
      expect(contrast(t['--zk-color-on-primary'], t['--zk-color-primary'])).toBeGreaterThanOrEqual(4.5);
    });
  }

  test('the documented dark recipe gives an adopter seed AA in dark', async ({ page }) => {
    const seed = '#6a1b9a';
    // doc/spec/brand-override.md, "Dark scheme".
    const recipe = ':root:where([data-color-scheme="dark"], [data-color-scheme="auto"]) {'
      + ` --zk-color-primary: light-dark(${seed}, oklch(from ${seed} 0.83 min(0.09, c) h)); }`;
    const lightOf = async () => {
      const out: Record<string, Record<string, Rgba>> = {};
      for (const attr of [null, 'light', 'auto']) {
        await setScheme(page, attr);
        out[attr ?? 'none'] = await readTokens(page, ROLE_TOKENS);
      }
      return out;
    };
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await page.addStyleTag({ content: `:root{--zk-color-primary:${seed}}` });
    const plainLight = await lightOf();
    await setScheme(page, 'dark');
    const plain = await readTokens(page, ['--zk-color-primary', '--zk-color-surface']);
    expect(contrast(plain['--zk-color-primary'], plain['--zk-color-surface']), 'the plain seed as text on the dark surface')
      .toBeLessThan(4.5);

    await page.addStyleTag({ content: recipe });
    expect(await lightOf(), 'the light scheme equals the plain :root rule alone').toEqual(plainLight);
    await setScheme(page, 'dark');
    const t = await readTokens(page, ROLE_TOKENS);
    const failures: string[] = [];
    for (const [fg, bg, min] of PAIRS.filter(([a, b]) => /primary|secondary/.test(`${a} ${b}`))) {
      const ratio = contrast(t[`--zk-color-${fg}`], t[`--zk-color-${bg}`]);
      if (ratio < min) failures.push(`${fg} on ${bg}: ${ratio.toFixed(2)} < ${min}`);
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });
});

test.describe('dark-hierarchy', () => {
  test('window — a floating window sits a step above the page, an embedded one on it', async ({ page }) => {
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    for (const scheme of [null, 'dark']) {
      await setScheme(page, scheme);
      const embedded = await readElementColors(page, '.z-window-embedded');
      const floating = await readElementColors(page, '.z-window-overlapped > .z-window-header');
      if (scheme) expect(oklabL(floating.bg) - oklabL(embedded.bg), 'dark: floating above embedded').toBeGreaterThan(0.05);
      else expect(floating.bg, 'light: one surface').toEqual(embedded.bg);
    }
  });

  test('window — a :root override reaches a floating window in both schemes', async ({ page }) => {
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    await page.addStyleTag({ content: ':root{--zk-window-bg:rgb(4, 5, 6)}' });
    await setScheme(page, null);
    const bg = () => page.evaluate(() => getComputedStyle(document.querySelector('.z-window-overlapped')!).backgroundColor);
    expect(await bg()).toBe('rgb(4, 5, 6)');
    await page.addStyleTag({ content: ':root{--zk-window-floating-bg:rgb(1, 2, 3)}' });
    await setScheme(page, 'dark');
    expect(await bg()).toBe('rgb(1, 2, 3)');
  });

  const floatingFills = (page: Page) => page.evaluate(() => {
    const w = document.querySelector('.z-window-overlapped')!;
    return [w, w.querySelector(':scope > .z-window-header')!].map(e => getComputedStyle(e).backgroundColor);
  });
  const setOnRegion = (page: Page, name: string, value: string) => page.evaluate(([n, v]) =>
    (document.querySelector('.z-window-overlapped')!.parentElement as HTMLElement).style.setProperty(n, v), [name, value]);

  test('window — a region override of --zk-window-bg reaches a floating window and its header in light', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    await setOnRegion(page, '--zk-window-bg', 'rgb(4, 5, 6)');
    for (const scheme of [null, 'auto']) {
      await setScheme(page, scheme);
      expect(await floatingFills(page), scheme ?? 'no attribute').toEqual(['rgb(4, 5, 6)', 'rgb(4, 5, 6)']);
    }
  });

  test('window — a region override of --zk-window-floating-bg reaches a floating window in every scheme', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    await page.evaluate(() => document.body.style.setProperty('--zk-window-floating-bg', 'rgb(1, 2, 3)'));
    const embedded = await readElementColors(page, '.z-window-embedded');
    for (const [os, scheme] of [['light', null], ['light', 'auto'], ['dark', 'dark'], ['dark', 'auto']] as const) {
      await page.emulateMedia({ colorScheme: os });
      await setScheme(page, scheme);
      expect(await floatingFills(page), `${scheme ?? 'no attribute'} on a ${os} OS`).toEqual(['rgb(1, 2, 3)', 'rgb(1, 2, 3)']);
      if (!scheme) expect((await readElementColors(page, '.z-window-embedded')).bg, 'an embedded window keeps its fill').toEqual(embedded.bg);
    }
  });

  test('window — in dark a floating window stays on surface-container-high under a region override of --zk-window-bg', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    await setOnRegion(page, '--zk-window-bg', 'rgb(4, 5, 6)');
    for (const [os, scheme] of [['dark', 'dark'], ['dark', 'auto']] as const) {
      await page.emulateMedia({ colorScheme: os });
      await setScheme(page, scheme);
      const high = (await readTokens(page, ['--zk-color-surface-container-high']))['--zk-color-surface-container-high'];
      expect((await readElementColors(page, '.z-window-overlapped')).bg, scheme).toEqual(high);
      expect((await readElementColors(page, '.z-window-overlapped > .z-window-header')).bg, scheme).toEqual(high);
    }
  });

  test('button — the light variant takes the inverse surface and the dark one keeps an edge on the dark page', async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const page_ = await readElementColors(page, '.z-button-dark.z-button:not([disabled])');
    const light = await readElementColors(page, '.z-button-light.z-button:not([disabled])');
    const t = await readTokens(page, ['--zk-color-inverse-surface']);
    expect(light.bg, 'light fill').toEqual(t['--zk-color-inverse-surface']);
    const { edge, around } = await page.evaluate(() => {
      const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
      const rgba = (css: string) => {
        ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
        const d = ctx.getImageData(0, 0, 1, 1).data;
        return [d[0], d[1], d[2], d[3] / 255];
      };
      const btn = document.querySelector('.z-button-dark.z-button:not([disabled])')!;
      const cs = getComputedStyle(btn);
      let around = [0, 0, 0, 1];
      for (let e = btn.parentElement; e; e = e.parentElement) {
        const c = rgba(getComputedStyle(e).backgroundColor);
        if (c[3] > 0.5) { around = c; break; }
      }
      return { edge: rgba(cs.outlineStyle === 'solid' ? cs.outlineColor : cs.backgroundColor), around };
    }) as { edge: Rgba; around: Rgba };
    expect(contrast(edge, around), 'dark button edge against the page').toBeGreaterThanOrEqual(3);
    expect(contrast(page_.fg, page_.bg), 'dark button label').toBeGreaterThanOrEqual(4.5);
    expect(contrast(light.fg, light.bg), 'light button label').toBeGreaterThanOrEqual(4.5);
  });

  test('datebox — the calendar header shows the pop-up surface in dark', async ({ page }) => {
    await page.goto('/datebox.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    await page.locator('.z-datebox:not(.z-datebox-disabled):not(.z-datebox-readonly) .z-datebox-button').first().click();
    const popup = page.locator('.z-datebox-popup:visible').first();
    await expect(popup).toBeVisible();
    const header = popup.locator('.z-calendar-header').first();
    expect((await readLocatorColors(header)).bg, 'header over the pop-up').toEqual((await readLocatorColors(popup)).bg);
  });

  for (const [widget, select] of [['select', 'select.z-select:not([disabled])'], ['selectbox', 'select.z-selectbox:not([disabled])'],
    ['datebox time zone', '.z-datebox-popup .z-datebox-timezone > select']]) {
    test(`${widget} — the open picker takes the pop-up surface in dark and the page surface in light`, async ({ page }) => {
      await page.goto('/pv/select-states-guard.zul', { waitUntil: 'networkidle' });
      for (const scheme of [null, 'dark']) {
        await setScheme(page, scheme);
        if (widget.startsWith('datebox')) await page.evaluate(() => (window as unknown as { zk: { Widget: { $(id: string): { setOpen(o: boolean): void } } } })
          .zk.Widget.$('$zoned').setOpen(true));
        const control = page.locator(select).first();
        await control.click();
        await expect.poll(() => control.evaluate(el => el.matches(':open')), 'the picker is open').toBe(true);
        const picker = await control.evaluate(el => getComputedStyle(el, '::picker(select)').backgroundColor);
        const expected = await page.evaluate((v) => {
          const probe = document.createElement('span');
          probe.style.backgroundColor = v;
          document.body.appendChild(probe);
          const c = getComputedStyle(probe).backgroundColor;
          probe.remove();
          return c;
        }, scheme ? 'var(--zk-color-surface-container)' : 'var(--zk-color-surface)');
        expect(picker, `${scheme ?? 'light'}: picker background`).toBe(expected);
        await page.keyboard.press('Escape');
        await expect.poll(() => control.evaluate(el => el.matches(':open'))).toBe(false);
      }
    });
  }

  test('notification — the info notification takes the info toast surface in dark and keeps its text legible', async ({ page }) => {
    await page.goto('/toast.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const toast = await readElementColors(page, '.z-toast-info .z-toast-content');
    await page.goto('/notification.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const info = await readElementColors(page, '.z-notification-info .z-notification-content');
    expect(info.bg, 'info notification against the info toast').toEqual(toast.bg);
    expect(contrast(info.fg, info.bg), 'info notification text').toBeGreaterThanOrEqual(4.5);
  });

  test('popup — the tooltip variant is the inverse surface in dark and keeps its fill in light', async ({ page }) => {
    await page.goto('/popup.zul', { waitUntil: 'networkidle' });
    await page.getByRole('button', { name: 'Click', exact: true }).click();
    const tip = page.locator('.z-popup-tooltip:visible');
    await expect(tip).toBeVisible();
    // Text that is not a .z-label (a <html> body, say) sits straight in the content, which sets its own colour.
    await tip.evaluate(el => el.querySelector('.z-popup-content')!.insertAdjacentHTML('beforeend', '<b id="tip-plain">Tip</b>'));
    const read = () => tip.evaluate(el => ({
      bg: getComputedStyle(el.querySelector('.z-popup-content')!).backgroundColor,
      fg: getComputedStyle(el).color,
      label: getComputedStyle(el.querySelector('.z-label')!).color,
    }));
    const readPlain = () => tip.evaluate(el => getComputedStyle(el.querySelector('#tip-plain')!).color);
    await setScheme(page, 'dark');
    const t = await readTokens(page, ['--zk-color-inverse-surface', '--zk-color-inverse-on-surface']);
    const dark = await read();
    expect(await cssToRgba(page, dark.bg), 'dark: tooltip fill').toEqual(t['--zk-color-inverse-surface']);
    expect(await cssToRgba(page, dark.fg), 'dark: tooltip text').toEqual(t['--zk-color-inverse-on-surface']);
    expect(await cssToRgba(page, dark.label), 'dark: tooltip label').toEqual(t['--zk-color-inverse-on-surface']);
    const plain = await cssToRgba(page, await readPlain());
    expect(plain, 'dark: tooltip text outside a label').toEqual(t['--zk-color-inverse-on-surface']);
    expect(contrast(plain, await cssToRgba(page, dark.bg)), 'dark: tooltip text outside a label').toBeGreaterThanOrEqual(4.5);
    const light = { bg: 'rgba(97, 97, 97, 0.92)', fg: 'rgb(255, 255, 255)', label: 'rgb(255, 255, 255)' };
    await setScheme(page, null);
    expect(await read(), 'no attribute').toEqual(light);
    const lightPlain = await cssToRgba(page, await readPlain());
    expect(lightPlain, 'no attribute: tooltip text outside a label').toEqual((await readTokens(page, ['--zk-popup-fg']))['--zk-popup-fg']);
    await page.emulateMedia({ colorScheme: 'light' });
    await setScheme(page, 'auto');
    expect(await read(), 'auto on a light OS').toEqual(light);
    expect(await cssToRgba(page, await readPlain()), 'auto on a light OS: tooltip text outside a label').toEqual(lightPlain);
  });

  test('frozen — the boundary shadow deepens in dark as the elevation shadows do', async ({ page }) => {
    await page.goto('/grid.zul', { waitUntil: 'networkidle' });
    const parts: [string, string][] = [['frozen bar', '.z-frozen-body'], ['last frozen column', '.z-column.z-frozen-col:not(:has(+ .z-frozen-col))']];
    const read = () => page.evaluate(sels => sels.map(s => getComputedStyle(document.querySelector(s)!).boxShadow), parts.map(([, s]) => s));
    await setScheme(page, null);
    const light = await read();
    await setScheme(page, 'dark');
    const dark = await read();
    for (const [i, [part]] of parts.entries()) {
      for (const [scheme, shadow, alpha] of [['light', light[i], 0.12], ['dark', dark[i], 0.5]] as const) {
        const [, color, geometry] = /^(.+\)) (.+)$/.exec(shadow)!;
        expect(geometry, `${scheme}: ${part} geometry`).toBe('2px 0px 4px -1px');
        const [r, g, b, a] = await cssToRgba(page, color);
        expect([r, g, b], `${scheme}: ${part} is black`).toEqual([0, 0, 0]);
        expect(a, `${scheme}: ${part} opacity`).toBeCloseTo(alpha, 2);
      }
    }
  });
});

test.describe('dark-forced-colors', () => {
  for (const comp of ['button', 'checkbox', 'listbox', 'tree', 'window', 'datebox']) {
    test(comp, async ({ page }) => {
      await page.emulateMedia({ forcedColors: 'active' });
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await page.addStyleTag({ content: '*{caret-color:transparent !important}' });
      await setScheme(page, null);
      const light = await page.screenshot({ fullPage: true, animations: 'disabled' });
      await setScheme(page, 'dark');
      const dark = await page.screenshot({ fullPage: true, animations: 'disabled' });
      expect(dark.equals(light), `${comp}: forced colors with data-color-scheme="dark" differ from light`).toBe(true);
      // Chrome reports color-scheme "light dark" under forced colors, so read what light-dark() resolves to instead.
      const surface = () => page.evaluate(() => {
        const probe = document.createElement('div');
        probe.style.cssText = 'forced-color-adjust:none;background:var(--zk-color-surface)';
        document.body.appendChild(probe);
        const bg = getComputedStyle(probe).backgroundColor;
        probe.remove();
        return bg;
      });
      const darkSurface = await surface();
      await setScheme(page, null);
      expect(darkSurface, 'forced colors resolve the tokens with the light scheme').toBe(await surface());
    });
  }
});

const TEXT_CONTRAST_DIR = path.resolve(__dirname, '../../../test-results/text-contrast');

const TEXT_ALLOWED = readAllowed('text-contrast-allow.json');
const NON_TEXT_ALLOWED = readAllowed('non-text-allow.json');

test.describe('dark-text-contrast', () => {
  for (const comp of [...pages, 'usecase/index']) {
    test(`${comp} — rendered text contrast in light and dark`, async ({ page }) => {
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await setScheme(page, null);
      const light = await page.evaluate(scanContrast);
      await setScheme(page, 'dark');
      const dark = await page.evaluate(scanContrast);
      const fails = (h: TextHit | null): h is TextHit => !!h && h.ratio < h.min;
      const darkOnly: TextHit[] = [], both: TextHit[] = [], inline: TextHit[] = [], disabled: TextHit[] = [];
      dark.texts.forEach((h, i) => {
        if (!fails(h)) return;
        if (h.disabled) disabled.push(h);
        else if (h.inline) inline.push(h);
        else if (fails(light.texts[i])) both.push(h);
        else darkOnly.push(h);
      });
      const fieldsUnder3 = (r: ScanResult) => r.borders.filter(b => b && b.ratio < 3) as { sel: string; ratio: number }[];
      const result = {
        page: comp, measured: dark.texts.filter(Boolean).length, skipped: dark.skipped.length,
        darkOnly, both, inline, disabled,
        lightFails: light.texts.filter(h => fails(h) && !h.disabled && !h.inline).length,
        fields: { measured: dark.borders.filter(Boolean).length, darkUnder3: fieldsUnder3(dark),
          lightUnder3: fieldsUnder3(light).length },
      };
      fs.mkdirSync(TEXT_CONTRAST_DIR, { recursive: true });
      fs.writeFileSync(path.join(TEXT_CONTRAST_DIR, `${comp.replace('/', '-')}.json`), JSON.stringify(result, null, 1));
      const unexplained = darkOnly.filter(h => !isAllowed(TEXT_ALLOWED, comp, h.sel, h.text))
        .map(h => `${h.sel} "${h.text}": ${h.fg} on ${h.bg} = ${h.ratio} < ${h.min}`);
      const stale = TEXT_ALLOWED.filter(a => a.page === comp && !darkOnly.some(h => isAllowed([a], comp, h.sel, h.text)))
        .map(a => `allow-list entry no longer needed: ${a.sel}`);
      expect([...unexplained, ...stale], [...unexplained, ...stale].join('\n')).toEqual([]);
    });
  }
});

test.describe('dark-non-text', () => {
  for (const comp of [...pages, 'usecase/index']) {
    test(`${comp} — field borders keep 3:1 in dark`, async ({ page }) => {
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await setScheme(page, 'dark');
      const dark = await page.evaluate(scanContrast);
      const under = dark.borders.filter(b => b && b.ratio < 3) as { sel: string; ratio: number }[];
      const unexplained = under.filter(b => !isAllowed(NON_TEXT_ALLOWED, comp, b.sel)).map(b => `${b.sel}: ${b.ratio} < 3`);
      const stale = NON_TEXT_ALLOWED.filter(a => a.page === comp && !under.some(b => b.sel.includes(a.sel)))
        .map(a => `allow-list entry no longer needed: ${a.sel}`);
      expect([...unexplained, ...stale], [...unexplained, ...stale].join('\n')).toEqual([]);
    });
  }
});

test.describe('dark-disabled', () => {
  const FIELDS = ['textbox', 'intbox', 'combobox', 'bandbox', 'datebox', 'timebox', 'spinner', 'doublespinner', 'timepicker',
    'daterangebox', 'chosenbox', 'searchbox', 'selectbox', 'cascader', 'colorbox'];
  const STATES = ['rest', 'hover', 'focus-within', 'invalid'] as const;
  const SCHEMES: [string | null, 'light' | 'dark'][] = [[null, 'light'], ['auto', 'light'], ['dark', 'light'], ['auto', 'dark']];
  type Widget = { uuid: string; $n(): HTMLElement; $s(s: string): string; getInputNode?(): HTMLElement };
  type Read = { border: Rgba; bg: Rgba; opacity: number; page: Rgba };

  for (const field of FIELDS) {
    test(`${field} — a disabled field draws the outline in dark and keeps outline-variant in light`, { tag: '@ZK-6361' }, async ({ page }) => {
      await page.goto('/pv/disabled-fields-guard.zul', { waitUntil: 'networkidle' });
      const cdp = await page.context().newCDPSession(page);
      await cdp.send('DOM.enable');
      await cdp.send('CSS.enable');
      const uuid = await page.evaluate(id => (window as unknown as { zk: { Widget: { $(id: string): Widget } } }).zk.Widget.$('$' + id).uuid, field);
      const { root } = await cdp.send('DOM.getDocument');
      const { nodeId } = await cdp.send('DOM.querySelector', { nodeId: root.nodeId, selector: `[id="${uuid}"]` });

      const read = async (state: typeof STATES[number]): Promise<Read> => {
        await cdp.send('CSS.forcePseudoState', { nodeId, forcedPseudoClasses: state === 'hover' || state === 'focus-within' ? [state] : [] });
        return page.evaluate(([id, invalid]) => {
          const w = (window as unknown as { zk: { Widget: { $(id: string): Widget } } }).zk.Widget.$('$' + id);
          const target = id === 'daterangebox' ? w.$n() : w.getInputNode?.() ?? w.$n();
          target.classList.toggle(w.$s('invalid'), invalid);
          const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
          const rgba = (css: string): Rgba => {
            ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
            const d = ctx.getImageData(0, 0, 1, 1).data;
            return [d[0], d[1], d[2], d[3] / 255];
          };
          const el = w.$n(), cs = getComputedStyle(el);
          let pageBg: Rgba = [255, 255, 255, 1];
          for (let e = el.parentElement; e; e = e.parentElement) {
            const c = rgba(getComputedStyle(e).backgroundColor);
            if (c[3] >= 1) { pageBg = c; break; }
          }
          return { border: rgba(cs.borderTopColor), bg: rgba(cs.backgroundColor), opacity: parseFloat(cs.opacity), page: pageBg };
        }, [field, state === 'invalid'] as const);
      };

      const reads: Record<string, Record<string, Read>> = {};
      const tokens: Record<string, Record<string, Rgba>> = {};
      for (const [scheme, os] of SCHEMES) {
        const key = `${scheme ?? 'none'} on a ${os} OS`;
        await page.emulateMedia({ colorScheme: os });
        await setScheme(page, scheme);
        tokens[key] = await readTokens(page, ['--zk-color-outline', '--zk-color-outline-variant', '--zk-color-surface-container-low']);
        reads[key] = {};
        for (const state of STATES) reads[key][state] = await read(state);
      }
      const light = 'none on a light OS', dark = 'dark on a light OS';

      expect(reads['auto on a light OS'], 'auto on a light OS draws what no attribute draws').toEqual(reads[light]);
      expect(reads['auto on a dark OS'], 'auto on a dark OS draws what dark draws').toEqual(reads[dark]);

      const opacity = parseFloat(await page.evaluate(() => getComputedStyle(document.documentElement).getPropertyValue('--zk-state-disabled-opacity')));
      expect(reads[light].rest, 'light: outline-variant over surface-container-low, dimmed once').toEqual({ ...reads[light].rest,
        border: tokens[light]['--zk-color-outline-variant'], bg: tokens[light]['--zk-color-surface-container-low'], opacity });
      expect(reads[dark].rest, 'dark: outline over surface-container-low, dimmed once').toEqual({ ...reads[dark].rest,
        border: tokens[dark]['--zk-color-outline'], bg: tokens[dark]['--zk-color-surface-container-low'], opacity });
      const { border, page: around } = reads[dark].rest;
      expect(contrast([border[0], border[1], border[2], border[3] * opacity], around), 'dark: dimmed border against the page')
        .toBeGreaterThanOrEqual(1.8);

      for (const state of STATES) {
        const isLightDisabled = String(reads[light][state].border) === String(tokens[light]['--zk-color-outline-variant']);
        const isDarkDisabled = String(reads[dark][state].border) === String(tokens[dark]['--zk-color-outline']);
        expect(isDarkDisabled, `${state}: light ${reads[light][state].border}, dark ${reads[dark][state].border}`).toBe(isLightDisabled);
      }
    });
  }
});

function oklchHue([r, g, b]: Rgba): number {
  const lin = (c: number) => { const v = c / 255; return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4; };
  const [R, G, B] = [lin(r), lin(g), lin(b)];
  const l = Math.cbrt(0.4122214708 * R + 0.5363020237 * G + 0.0514459929 * B);
  const m = Math.cbrt(0.2119034982 * R + 0.6806995451 * G + 0.1073969566 * B);
  const s = Math.cbrt(0.0883024619 * R + 0.2817188376 * G + 0.6299787005 * B);
  const a = 1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s;
  const bb = 0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s;
  return ((Math.atan2(bb, a) * 180) / Math.PI + 360) % 360;
}
const hueGap = (x: number, y: number) => { const d = Math.abs(x - y) % 360; return Math.min(d, 360 - d); };

test.describe('dark-polish', () => {
  test('chip — a status chip keeps its status hue in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/chip.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    for (const severity of ['success', 'warning', 'error', 'info']) {
      const token = `--zk-color-status-${severity}`;
      const hue = oklchHue((await readTokens(page, [token]))[token]);
      const chip = await page.locator(`.z-chip-${severity}`).first().evaluate(el => {
        const cs = getComputedStyle(el);
        return { fill: cs.backgroundColor, border: cs.borderTopColor };
      });
      for (const [part, css] of Object.entries(chip))
        expect(hueGap(oklchHue(await cssToRgba(page, css)), hue), `${severity} ${part} ${css}`).toBeLessThan(35);
    }
  });

  test('color — the warning container turns toward amber in light, and dark warning turns with it, away from error', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    const read = () => readTokens(page, ['--zk-color-warning', '--zk-color-warning-container', '--zk-color-error']);
    let t = await read();
    const turn = (oklchHue(t['--zk-color-warning-container']) - oklchHue(t['--zk-color-warning']) + 360) % 360;
    expect(turn, 'light: warning-container hue minus warning hue').toBeGreaterThan(10);
    expect(turn, 'light: warning-container hue minus warning hue').toBeLessThan(50);
    await setScheme(page, 'dark');
    t = await read();
    expect(hueGap(oklchHue(t['--zk-color-warning']), oklchHue(t['--zk-color-error'])), 'dark: warning hue against error hue').toBeGreaterThan(30);
    // The turned tone-30 container is out of the sRGB gamut and clips back toward the seed.
    expect(hueGap(oklchHue(t['--zk-color-warning-container']), oklchHue(t['--zk-color-warning'])), 'dark: warning-container hue against warning hue').toBeLessThan(25);
  });

  test('textbox — a placeholder in dark sits well below the typed text and still reads at 4.5:1', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/textbox.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const box = page.locator('.z-textbox:not([disabled])').first();
    await box.evaluate(el => (window as any).zk.Widget.$(el).setPlaceholder('Hint'));
    const [hintCss, textCss, bgCss] = await box.evaluate(el => [getComputedStyle(el, '::placeholder').color, getComputedStyle(el).color,
      getComputedStyle(el).backgroundColor]);
    const field = await cssToRgba(page, bgCss);
    const hint = contrast(over(await cssToRgba(page, hintCss), field), field);
    const typed = contrast(over(await cssToRgba(page, textCss), field), field);
    expect(hint, 'placeholder on the field').toBeGreaterThanOrEqual(4.5);
    expect(typed / hint, `typed ${typed.toFixed(2)}:1 against placeholder ${hint.toFixed(2)}:1`).toBeGreaterThan(1.8);
  });

  test('progressmeter — the warning and error tracks recede in dark as the success track does', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/progressmeter.zul', { waitUntil: 'networkidle' });
    const read = () => page.evaluate(() => ['warning', 'error'].map(v => {
      const probe = document.createElement('div');
      probe.style.backgroundColor = `color-mix(in srgb, var(--zk-color-status-${v}) 20%, transparent)`;
      document.body.appendChild(probe);
      const recipe = getComputedStyle(probe).backgroundColor;
      probe.style.backgroundColor = `var(--zk-color-${v}-container)`;
      const container = getComputedStyle(probe).backgroundColor;
      probe.remove();
      return { v, track: getComputedStyle(document.querySelector(`.z-progressmeter-${v}.z-progressmeter`)!).backgroundColor, recipe, container };
    }));
    await setScheme(page, 'dark');
    for (const { v, track, recipe } of await read()) expect(track, `dark: ${v} track`).toBe(recipe);
    await setScheme(page, null);
    for (const { v, track, container } of await read()) expect(track, `light: ${v} track`).toBe(container);
  });

  test('errorbox — the border and the beak take the error colour in both schemes and stand out from the body in dark', { tag: ['@ZK-6361', '@marble-issue-110'] }, async ({ page }) => {
    await page.goto('/errorbox.zul', { waitUntil: 'networkidle' });
    const read = async () => {
      const css = await page.locator('.z-errorbox').first().evaluate(el => {
        const body = getComputedStyle(el.querySelector('.z-errorbox-content')!);
        return { body: body.backgroundColor, border: body.borderTopColor, beak: getComputedStyle(el.querySelector('.z-errorbox-down')!).borderTopColor };
      });
      return { body: await cssToRgba(page, css.body), border: await cssToRgba(page, css.border), beak: await cssToRgba(page, css.beak) };
    };
    for (const scheme of ['dark', null]) {
      await setScheme(page, scheme);
      const box = await read(), error = (await readTokens(page, ['--zk-color-error']))['--zk-color-error'];
      expect(box.border, `${scheme ?? 'light'}: border`).toEqual(error);
      expect(box.beak, `${scheme ?? 'light'}: beak`).toEqual(error);
      expect(contrast(box.border, box.body), `${scheme ?? 'light'}: border against the body`).toBeGreaterThanOrEqual(3);
    }
  });

  test('slider — the sphere thumb keeps its highlight lightest in both schemes', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/slider.zul', { waitUntil: 'networkidle' });
    const thumb = page.locator('.z-slider-sphere .z-slider-button').first();
    for (const scheme of [null, 'dark']) {
      await setScheme(page, scheme);
      const image = await thumb.evaluate(el => getComputedStyle(el).backgroundImage);
      const stops = image.match(/(?:rgba?|oklch|oklab|color)\([^()]*\)/g)!;
      expect(stops, `${scheme ?? 'light'}: ${image}`).toHaveLength(3);
      const [highlight, , rim] = await Promise.all(stops.map(c => cssToRgba(page, c)));
      expect(oklabL(highlight), `${scheme ?? 'light'}: highlight against rim, ${image}`).toBeGreaterThan(oklabL(rim));
    }
  });

  test('paper — one step above the page in dark, and the grid and listbox it holds take its fill', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/usecase/ops-dashboard.zul', { waitUntil: 'networkidle' });
    const bg = async (sel: string) => cssToRgba(page, await page.locator(sel).first().evaluate(el => getComputedStyle(el).backgroundColor));
    for (const [scheme, token] of [['dark', '--zk-color-surface-container-low'], [null, '--zk-color-surface']] as const) {
      await setScheme(page, scheme);
      const paper = await bg('.z-paper:has(.z-grid)');
      expect(paper, `${scheme ?? 'light'}: paper`).toEqual((await readTokens(page, [token]))[token]);
      expect(await bg('.z-paper .z-grid'), `${scheme ?? 'light'}: grid in a paper`).toEqual(paper);
      expect(await bg('.z-paper .z-listbox'), `${scheme ?? 'light'}: listbox in a paper`).toEqual(paper);
    }
  });

  test('paper — the fields it holds take its fill, not the page surface', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/usecase/item-editor.zul', { waitUntil: 'networkidle' });
    const bg = async (sel: string) => cssToRgba(page, await page.locator(sel).first().evaluate(el => getComputedStyle(el).backgroundColor));
    for (const scheme of ['dark', null] as const) {
      await setScheme(page, scheme);
      const paper = await bg('.z-paper:has(input.z-textbox)');
      expect(await bg('.z-paper input.z-textbox'), `${scheme ?? 'light'}: textbox in a paper`).toEqual(paper);
      expect(await bg('.z-paper .z-combobox'), `${scheme ?? 'light'}: combobox in a paper`).toEqual(paper);
    }
  });

  test('error — the runtime error dialog takes the dialog surface in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/runtime-error.zul', { waitUntil: 'networkidle' });
    await page.evaluate(() => (window as any).zk.error('Sample error message.'));
    const dialog = page.locator('.z-error');
    await expect(dialog).toBeVisible();
    for (const [scheme, token] of [['dark', '--zk-messagebox-bg'], [null, '--zk-color-surface']] as const) {
      await setScheme(page, scheme);
      const bg = await cssToRgba(page, await dialog.evaluate(el => getComputedStyle(el).backgroundColor));
      expect(bg, `${scheme ?? 'light'}: error dialog`).toEqual((await readTokens(page, [token]))[token]);
    }
  });

  for (const [comp, row, odd] of [['grid', '.z-row', 'z-grid-odd'], ['listbox', '.z-listitem', 'z-listbox-odd']]) {
    test(`${comp} — an odd row keeps the even rows' fill in dark`, { tag: '@ZK-6361' }, async ({ page }) => {
      await page.goto(`/${comp}.zul`, { waitUntil: 'networkidle' });
      await setScheme(page, 'dark');
      await page.mouse.move(0, 0);
      const pair = await page.evaluate(([sel, cls]) => {
        const o = [...document.querySelectorAll(`${sel}.${cls}`)].find(e => {
          const p = e.previousElementSibling;
          return p && p.matches(sel) && !p.classList.contains(cls) && !/selected/.test(e.className + p.className);
        });
        return o && [getComputedStyle(o).backgroundColor, getComputedStyle(o.previousElementSibling!).backgroundColor];
      }, [row, odd]);
      expect(pair, `${comp}: an odd row after a plain one`).toBeTruthy();
      expect(pair![0], `${comp}: odd row against the row before it`).toBe(pair![1]);
    });
  }
});

test.describe('dark-gallery', () => {
  for (const comp of VARIANT_PAGES) {
    test(comp, async ({ page }) => {
      await expectVariantSectionShots(page, comp, 'dark', () => { document.documentElement.dataset.colorScheme = 'dark'; });
    });
  }
});
