import { test, expect, Locator, Page } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';
import { AGGREGATE_PAGES } from './aggregate-pages';
import { expectVariantSectionShots, VARIANT_PAGES } from './variant-gallery';
import { contrast, cssToRgba, DARK, hexSeedStyle, isAllowed, LIGHT, oklabL, over, readAllowed, readElementColors, readTokens, Rgba, scanContrast,
  ScanResult, scanResidual, setScheme, TextHit } from './dark-scan';

const WEB_DIR = path.resolve(__dirname, '../../main/webapp/web');
const pages = fs.readdirSync(WEB_DIR)
  .filter(f => f.endsWith('.zul'))
  .map(f => f.replace(/\.zul$/, ''))
  // camera and barcodescanner ask for the device on load.
  .filter(name => !AGGREGATE_PAGES.includes(name) && name !== 'camera' && name !== 'barcodescanner')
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
      const win = await readElementColors(page.locator('.z-window-content').first());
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

  test('button — the label of a pressed filled button keeps 4.5:1 in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const failures: string[] = [];
    for (const variant of ['', '.z-button-secondary', '.z-button-success', '.z-button-warning', '.z-button-error', '.z-button-info']) {
      const button = page.locator(`.z-button${variant}:not([disabled])`).first();
      await button.hover();
      await page.mouse.down();
      const css = await button.evaluate(el => {
        const layer = getComputedStyle(el, '::before');
        return { fill: getComputedStyle(el).backgroundColor, label: getComputedStyle(el).color,
          layer: layer.backgroundColor, opacity: parseFloat(layer.opacity) };
      });
      await page.mouse.up();
      expect(css.opacity, `${variant || 'default'}: pressed layer`).toBeCloseTo(0.24, 2);
      const [r, g, b, a] = await cssToRgba(page, css.layer);
      const fill = over([r, g, b, a * css.opacity], await cssToRgba(page, css.fill));
      const ratio = contrast(await cssToRgba(page, css.label), fill);
      if (ratio < 4.5) failures.push(`${variant || 'default'}: ${ratio.toFixed(2)} < 4.5`);
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });

  test('toolbar — the app bar inside north keeps what it holds legible in dark and the brand fill in light', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/pv/north-toolbar-guard.zul', { waitUntil: 'networkidle' });
    const overflow = page.locator('.z-north .z-toolbar-overflowpopup-button');
    await expect(overflow).toBeVisible();
    await setScheme(page, 'dark');
    await page.mouse.move(0, 0);
    const texts = ['.z-label', '.z-menu-content', '.z-menuitem-content', '.z-checkbox-content', '.z-radio-content',
      '.z-toolbarbutton:not(.z-toolbarbutton-checked) .z-toolbarbutton-content',
      '.z-toolbarbutton-checked .z-toolbarbutton-content', '.z-combobutton-content'];
    const failures: string[] = [];
    for (const sel of texts) {
      const part = page.locator(`.z-north .z-toolbar ${sel}:visible`).first();
      await expect(part, sel).toBeVisible();
      const { bg, fg } = await readElementColors(part);
      if (contrast(fg, bg) < 4.5) failures.push(`${sel} ${fg} on ${bg}: ${contrast(fg, bg).toFixed(2)} < 4.5`);
    }
    const icon = await readElementColors(overflow);
    if (contrast(icon.fg, icon.bg) < 3) failures.push(`overflow icon: ${contrast(icon.fg, icon.bg).toFixed(2)} < 3`);
    const barFill = () => page.locator('.z-north .z-toolbar').first().evaluate(el => getComputedStyle(el).backgroundColor);
    const ring = (await readTokens(page, ['--zk-color-primary']))['--zk-color-primary'];
    const ringRatio = contrast(ring, await cssToRgba(page, await barFill()));
    if (ringRatio < 3) failures.push(`focus ring on the bar: ${ringRatio.toFixed(2)} < 3`);
    expect(failures, failures.join('\n')).toEqual([]);

    await page.emulateMedia({ colorScheme: 'light' });
    for (const scheme of [null, 'auto']) {
      await setScheme(page, scheme);
      const t = await readTokens(page, ['--zk-color-primary', '--zk-color-on-primary']);
      expect(await cssToRgba(page, await barFill()), `${scheme ?? 'no attribute'}: bar`).toEqual(t['--zk-color-primary']);
      const button = await page.locator('.z-north .z-toolbarbutton').first().evaluate(el => getComputedStyle(el).color);
      expect(await cssToRgba(page, button), `${scheme ?? 'no attribute'}: toolbarbutton`).toEqual(t['--zk-color-on-primary']);
    }
  });

  test('toolbar — the toolbar of a tabbox in north looks like one in center', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/pv/north-toolbar-guard.zul', { waitUntil: 'networkidle' });
    await page.mouse.move(0, 0);
    const colors = (region: string) => Promise.all(['', ' .z-label', ' .z-toolbarbutton'].map(part =>
      page.locator(`${region} .z-toolbar-tabs${part}`).evaluate(el => {
        const css = getComputedStyle(el);
        return `${css.color} on ${css.backgroundColor}`;
      })));
    for (const [scheme, os] of [[null, 'light'], ['auto', 'light'], ['auto', 'dark'], ['dark', 'light']] as const) {
      await page.emulateMedia({ colorScheme: os });
      await setScheme(page, scheme);
      expect.soft(await colors('.z-north'), `${scheme ?? 'no attribute'} on a ${os} OS`).toEqual(await colors('.z-center'));
    }
  });

  test('toolbar — a fill an application gives the app bar or a part of it keeps its text legible in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/pv/north-toolbar-guard.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    await page.mouse.move(0, 0);
    const parts = {
      '.z-north .z-toolbar .z-bg-error': ['> .z-label', '.z-span .z-label', '.z-toolbarbutton-content'],
      '.z-north .z-toolbar.z-bg-primary': ['.z-label', '.z-toolbarbutton:not(.z-toolbarbutton-checked) .z-toolbarbutton-content',
        '.z-toolbarbutton-checked .z-toolbarbutton-content', '.z-menu-content', '.z-menuitem-content'],
    };
    const failures: string[] = [];
    for (const [filled, texts] of Object.entries(parts)) {
      for (const sel of texts) {
        const { bg, fg } = await readElementColors(page.locator(`${filled} ${sel}`));
        if (contrast(fg, bg) < 4.5) failures.push(`${filled} ${sel} ${fg} on ${bg}: ${contrast(fg, bg).toFixed(2)} < 4.5`);
      }
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });

  test('toolbar — a hovered toolbarbutton of the app bar keeps 4.5:1 in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/pv/north-toolbar-guard.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const bar = page.locator('.z-north .z-toolbar').first();
    const button = bar.locator('.z-toolbarbutton:not(.z-toolbarbutton-checked)').first();
    await button.hover();
    const css = await button.evaluate(el => {
      const layer = getComputedStyle(el, '::before');
      return { label: getComputedStyle(el).color, layer: layer.backgroundColor, opacity: parseFloat(layer.opacity) };
    });
    expect(css.opacity, 'hover layer').toBeCloseTo(0.08, 2);
    const [r, g, b, a] = await cssToRgba(page, css.layer);
    const fill = over([r, g, b, a * css.opacity],
      await cssToRgba(page, await bar.evaluate(el => getComputedStyle(el).backgroundColor)));
    expect(contrast(await cssToRgba(page, css.label), fill), `${css.label} on ${fill}`).toBeGreaterThanOrEqual(4.5);
  });

  test('toolbar — auto on a light OS leaves every colour around the app bar as without the attribute', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/pv/north-toolbar-guard.zul', { waitUntil: 'networkidle' });
    await page.mouse.move(0, 0);
    const read = async (scheme: string | null) => {
      await setScheme(page, scheme);
      return page.evaluate(() => Array.from(document.querySelectorAll('body *:not(style, script)'), el =>
        [null, '::before'].map(pseudo => {
          const css = getComputedStyle(el, pseudo);
          return `${el.tagName}.${el.getAttribute('class')}${pseudo ?? ''}: ${css.color} on ${css.backgroundColor}`;
        })).flat());
    };
    const none = await read(null);
    expect(await read('auto')).toEqual(none);
  });

  test('scrollview — the touch scroll indicator keeps 3:1 against the page in dark and its fill in light', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/scrollview.zul', { waitUntil: 'networkidle' });
    // Scrollview.ts adds the indicator on touch only, so the rule is read from a probe.
    await page.evaluate(() => document.body.insertAdjacentHTML('beforeend',
      '<div class="z-scrollview-scrollbar-indicator" id="indicator-probe"></div>'));
    const fill = () => page.evaluate(() => getComputedStyle(document.getElementById('indicator-probe')!).backgroundColor);
    await setScheme(page, 'dark');
    const surface = (await readTokens(page, ['--zk-color-surface']))['--zk-color-surface'];
    expect(contrast(await cssToRgba(page, await fill()), surface), `dark: ${await fill()} on the page`).toBeGreaterThanOrEqual(3);
    await setScheme(page, null);
    expect(await cssToRgba(page, await fill()), `light: ${await fill()}`).toEqual(await cssToRgba(page, 'rgba(0, 0, 0, 0.5)'));
  });

  test('scrollview — the pull hint sits one surface step up in dark and keeps the surface in light', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/scrollview.zul', { waitUntil: 'networkidle' });
    // Scrollview.ts adds the hint on touch only, so the rule is read from a probe.
    await page.evaluate(() => document.body.insertAdjacentHTML('beforeend',
      '<div class="z-scrollview-load-up" id="load-probe"></div>'));
    const fill = async () => cssToRgba(page,
      await page.evaluate(() => getComputedStyle(document.getElementById('load-probe')!).backgroundColor));
    for (const [scheme, token] of [['dark', '--zk-color-surface-container'], [null, '--zk-color-surface']] as const) {
      await setScheme(page, scheme);
      expect.soft(await fill(), scheme ?? 'no attribute').toEqual((await readTokens(page, [token]))[token]);
    }
    const plain = await fill();
    await setScheme(page, 'auto');
    expect(await fill(), 'auto on a light OS').toEqual(plain);
  });
});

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
    const badges = await page.locator('.z-badge-indicator:visible').all();
    expect(badges.length, 'badges on badge.zul').toBeGreaterThan(0);
    const failures: string[] = [];
    for (const badge of badges) {
      const { bg, fg } = await readElementColors(badge);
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
      const { bg, fg } = await readElementColors(arrow);
      expect(contrast(fg, bg), `arrow ${fg} on ${bg}`).toBeGreaterThanOrEqual(3);
    }
    const ring = await page.locator('.z-carousel-indicator:not(.z-carousel-indicator-active):visible').first()
      .evaluate(el => getComputedStyle(el, '::before').borderTopColor);
    const [onSurface] = Object.values(await readTokens(page, ['--zk-color-on-surface']));
    expect(await cssToRgba(page, ring), 'indicator ring is the light voice').toEqual(onSurface);
  });

  for (const scheme of ['dark', null]) {
    test(`carousel — the halo backs the focus ring in ${scheme ?? 'light'}`, async ({ page }) => {
      await page.goto('/carousel.zul', { waitUntil: 'networkidle' });
      await setScheme(page, scheme);
      for (const part of ['.z-carousel-arrow', '.z-carousel-indicator']) {
        await expect.poll(async () => {
          await page.keyboard.press('Tab');
          return page.evaluate(p => document.activeElement!.matches(`${p}:focus-visible`), part);
        }, { message: `${part} takes the keyboard focus`, intervals: [0] }).toBe(true);
        const { ring, halo } = await page.evaluate(() => {
          const cs = getComputedStyle(document.activeElement!);
          return { ring: cs.outlineColor, halo: cs.boxShadow.replace(/ 0px 0px 0px 2px$/, '') };
        });
        expect.soft(contrast(await cssToRgba(page, ring), await cssToRgba(page, halo)), `${part}: ring ${ring} on halo ${halo}`)
          .toBeGreaterThanOrEqual(3);
      }
    });
  }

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
      const { bg, fg } = await readElementColors(part);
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

test.describe('dark-disabled-mark', () => {
  const SEEDED: [string | null, string][] = [
    [null, ':root{--zk-color-primary:#ffd54f;--zk-color-on-primary:#1f1f1f}'],
    ['dark', ':root{--zk-color-primary:#1565c0}'],
  ];
  for (const [scheme, seed] of SEEDED) {
    test(`checkbox — the mark of a disabled box stands out in ${scheme ?? 'light'} under a brand seed`, async ({ page }) => {
      await page.goto('/checkbox.zul', { waitUntil: 'networkidle' });
      await page.addStyleTag({ content: seed });
      await setScheme(page, scheme);
      const boxes = await page.locator(':is(.z-checkbox-disabled, .z-checkbox-tristate-disabled) > .z-checkbox-mold:visible').evaluateAll(molds => molds
        .map((mold) => {
          const mark = getComputedStyle(mold, '::after');
          const state = mold.parentElement!.className.match(/z-checkbox-(?:tristate-)?(on|indeterminate)\b/)?.[1];
          return { state, mask: mark.maskImage, mark: mark.backgroundColor, fill: getComputedStyle(mold).backgroundColor };
        }).filter(box => box.state));
      expect(boxes.map(box => box.state), 'disabled boxes with a mark').toEqual(expect.arrayContaining(['on', 'indeterminate']));
      for (const { state, mask, mark, fill } of boxes) {
        expect(mask, `${state}: the mark is a mask`).not.toBe('none');
        expect.soft(contrast(await cssToRgba(page, mark), await cssToRgba(page, fill)), `${state}: mark ${mark} on ${fill}`)
          .toBeGreaterThanOrEqual(4.5);
      }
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

  test('an application seed below or at l 0.6 keeps its on colour legible on the fill in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const roles = ['primary', 'secondary', 'success', 'warning', 'error'];
    const failures: string[] = [];
    // The second set sits at the threshold, OKLCH l 0.599 to 0.601.
    for (const seeds of [['#6a1b9a', '#00897b', '#2e7d32', '#bf360c', '#c62828'],
      ['#0d9488', '#808080', '#0d9488', '#0d9488', '#808080']]) {
      await page.addStyleTag({ content: `:root{${roles.map((r, i) => `--zk-color-${r}:${seeds[i]}`).join(';')}}` });
      const t = await readTokens(page, roles.flatMap(r => [`--zk-color-on-${r}`, `--zk-color-${r}-fill`]));
      roles.forEach((r, i) => {
        const ratio = contrast(t[`--zk-color-on-${r}`], t[`--zk-color-${r}-fill`]);
        if (ratio < 4.5) failures.push(`${r} ${seeds[i]}: on-${r} on ${r}-fill: ${ratio.toFixed(2)} < 4.5`);
      });
    }
    expect(failures, failures.join('\n')).toEqual([]);
  });

  test('a later :root secondary seed wins over the copper preset in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await page.evaluate(() => { document.documentElement.dataset.brand = 'copper'; });
    await page.addStyleTag({ content: ':root{--zk-color-secondary:rgb(1, 2, 3)}' });
    for (const scheme of ['dark', 'auto']) {
      await setScheme(page, scheme);
      const t = await readTokens(page, ['--zk-color-secondary']);
      expect(t['--zk-color-secondary'].slice(0, 3), scheme).toEqual([1, 2, 3]);
    }
  });

  test('a later .z-paper knob override wins in a card', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.emulateMedia({ colorScheme: 'light' });
    await page.goto('/usecase/ops-dashboard.zul', { waitUntil: 'networkidle' });
    await page.addStyleTag({ content: '.z-paper{--zk-grid-bg:rgb(1, 2, 3)}' });
    for (const scheme of ['dark', 'auto']) {
      await setScheme(page, scheme);
      const bg = await page.locator('.z-paper .z-grid').first().evaluate(el => getComputedStyle(el).backgroundColor);
      expect(bg, scheme).toBe('rgb(1, 2, 3)');
    }
  });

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
      const embedded = await readElementColors(page.locator('.z-window-embedded').first());
      const floating = await readElementColors(page.locator('.z-window-overlapped > .z-window-header').first());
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
    const embedded = await readElementColors(page.locator('.z-window-embedded').first());
    for (const [os, scheme] of [['light', null], ['light', 'auto'], ['dark', 'dark'], ['dark', 'auto']] as const) {
      await page.emulateMedia({ colorScheme: os });
      await setScheme(page, scheme);
      expect(await floatingFills(page), `${scheme ?? 'no attribute'} on a ${os} OS`).toEqual(['rgb(1, 2, 3)', 'rgb(1, 2, 3)']);
      if (!scheme) expect((await readElementColors(page.locator('.z-window-embedded').first())).bg, 'an embedded window keeps its fill').toEqual(embedded.bg);
    }
  });

  test('window — in dark a floating window stays on surface-container-high under a region override of --zk-window-bg', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/window.zul', { waitUntil: 'networkidle' });
    await setOnRegion(page, '--zk-window-bg', 'rgb(4, 5, 6)');
    for (const [os, scheme] of [['dark', 'dark'], ['dark', 'auto']] as const) {
      await page.emulateMedia({ colorScheme: os });
      await setScheme(page, scheme);
      const high = (await readTokens(page, ['--zk-color-surface-container-high']))['--zk-color-surface-container-high'];
      expect((await readElementColors(page.locator('.z-window-overlapped').first())).bg, scheme).toEqual(high);
      expect((await readElementColors(page.locator('.z-window-overlapped > .z-window-header').first())).bg, scheme).toEqual(high);
    }
  });

  test('button — the light variant takes the inverse surface and the dark one keeps an edge on the dark page', async ({ page }) => {
    await page.goto('/button.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const button = await readElementColors(page.locator('.z-button-dark.z-button:not([disabled])').first());
    const light = await readElementColors(page.locator('.z-button-light.z-button:not([disabled])').first());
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
    expect(contrast(button.fg, button.bg), 'dark button label').toBeGreaterThanOrEqual(4.5);
    expect(contrast(light.fg, light.bg), 'light button label').toBeGreaterThanOrEqual(4.5);
  });

  test('datebox — the calendar header shows the pop-up surface in dark', async ({ page }) => {
    await page.goto('/datebox.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    await page.locator('.z-datebox:not(.z-datebox-disabled):not(.z-datebox-readonly) .z-datebox-button').first().click();
    const popup = page.locator('.z-datebox-popup:visible').first();
    await expect(popup).toBeVisible();
    const header = popup.locator('.z-calendar-header').first();
    expect((await readElementColors(header)).bg, 'header over the pop-up').toEqual((await readElementColors(popup)).bg);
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
    const toast = await readElementColors(page.locator('.z-toast-info .z-toast-content').first());
    await page.goto('/notification.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const info = await readElementColors(page.locator('.z-notification-info .z-notification-content').first());
    expect(info.bg, 'info notification against the info toast').toEqual(toast.bg);
    expect(contrast(info.fg, info.bg), 'info notification text').toBeGreaterThanOrEqual(4.5);
    for (const scheme of ['dark', null]) {
      await setScheme(page, scheme);
      const { bg } = await readElementColors(page.locator('.z-notification-info .z-notification-content').first());
      const token = (await readTokens(page, ['--zk-color-status-info-container']))['--zk-color-status-info-container'];
      expect(bg, `${scheme ?? 'light'}: the info container token`).toEqual(token);
    }
  });

  test('popup — the tooltip variant is the inverse surface in dark and keeps its fill in light', async ({ page }) => {
    await page.goto('/popup.zul', { waitUntil: 'networkidle' });
    await page.getByRole('button', { name: 'Click', exact: true }).click();
    const tip = page.locator('.z-popup-tooltip:visible');
    await expect(tip).toBeVisible();
    // Text that is not a .z-label (a <html> body, say) sits straight in the content, which sets its own colour.
    await tip.evaluate(el => el.querySelector('.z-popup-content')!.insertAdjacentHTML('beforeend', '<b id="tip-plain">Tip</b> <a href="#" id="tip-link">link</a> <a href="#" id="tip-util" class="z-fw-bold">bold link</a> '
      + '<span class="z-breadcrumbitem"><a href="#" id="tip-crumb">crumb</a></span>'));
    const read = () => tip.evaluate(el => ({
      bg: getComputedStyle(el.querySelector('.z-popup-content')!).backgroundColor,
      fg: getComputedStyle(el).color,
      label: getComputedStyle(el.querySelector('.z-label')!).color,
    }));
    const readPlain = () => tip.evaluate(el => getComputedStyle(el.querySelector('#tip-plain')!).color);
    const readLink = (id = 'tip-link') => tip.evaluate((el, id) => getComputedStyle(el.querySelector(`#${id}`)!).color, id);
    await tip.evaluate(el => el.querySelector('.z-popup-content')!.insertAdjacentHTML('beforeend', '<div class="z-html">text'
      + '<h3>heading</h3><a href="#">link</a> <code>code</code><pre>pre</pre><table><tr><th>th</th></tr></table></div>'));
    const readHtml = () => tip.evaluate(el => ['', ' h3', ' a', ' code', ' pre', ' th'].map((part) => {
      const node = el.querySelector(`.z-html${part}`)!;
      const behind: string[] = [];
      for (let e: Element | null = node; e; e = e.parentElement) behind.unshift(getComputedStyle(e).backgroundColor);
      return { part: `.z-html${part}`, fg: getComputedStyle(node).color, fill: getComputedStyle(node).backgroundColor, behind };
    }));
    await setScheme(page, 'dark');
    const t = await readTokens(page, ['--zk-color-inverse-surface', '--zk-color-inverse-on-surface']);
    const dark = await read();
    expect(await cssToRgba(page, dark.bg), 'dark: tooltip fill').toEqual(t['--zk-color-inverse-surface']);
    expect(await cssToRgba(page, dark.fg), 'dark: tooltip text').toEqual(t['--zk-color-inverse-on-surface']);
    expect(await cssToRgba(page, dark.label), 'dark: tooltip label').toEqual(t['--zk-color-inverse-on-surface']);
    const plain = await cssToRgba(page, await readPlain());
    expect(plain, 'dark: tooltip text outside a label').toEqual(t['--zk-color-inverse-on-surface']);
    expect(contrast(plain, await cssToRgba(page, dark.bg)), 'dark: tooltip text outside a label').toBeGreaterThanOrEqual(4.5);
    expect.soft(contrast(await cssToRgba(page, await readLink()), await cssToRgba(page, dark.bg)), 'dark: tooltip native link')
      .toBeGreaterThanOrEqual(4.5);
    expect.soft(contrast(await cssToRgba(page, await readLink('tip-util')), await cssToRgba(page, dark.bg)), 'dark: tooltip link with a utility class')
      .toBeGreaterThanOrEqual(4.5);
    expect.soft(await cssToRgba(page, await readLink('tip-crumb')), 'dark: a link with its own colour')
      .toEqual((await readTokens(page, ['--zk-breadcrumb-fg']))['--zk-breadcrumb-fg']);
    for (const { part, fg, behind } of await readHtml()) {
      let painted: Rgba = [255, 255, 255, 1];
      for (const fill of behind) painted = over(await cssToRgba(page, fill), painted);
      expect.soft(contrast(await cssToRgba(page, fg), painted), `dark: tooltip ${part}`).toBeGreaterThanOrEqual(4.5);
    }
    const light = { bg: 'rgba(97, 97, 97, 0.92)', fg: 'rgb(255, 255, 255)', label: 'rgb(255, 255, 255)' };
    await setScheme(page, null);
    expect(await read(), 'no attribute').toEqual(light);
    const lightHtml = await readHtml();
    const lightLink = await readLink();
    const lightCrumb = await readLink('tip-crumb');
    const lightPlain = await cssToRgba(page, await readPlain());
    expect(lightPlain, 'no attribute: tooltip text outside a label').toEqual((await readTokens(page, ['--zk-popup-fg']))['--zk-popup-fg']);
    await page.emulateMedia({ colorScheme: 'light' });
    await setScheme(page, 'auto');
    expect(await read(), 'auto on a light OS').toEqual(light);
    expect(await cssToRgba(page, await readPlain()), 'auto on a light OS: tooltip text outside a label').toEqual(lightPlain);
    expect(await readHtml(), 'auto on a light OS: <html> in the tooltip').toEqual(lightHtml);
    expect(await readLink(), 'auto on a light OS: native link in the tooltip').toBe(lightLink);
    expect(await readLink('tip-crumb'), 'auto on a light OS: a link with its own colour').toBe(lightCrumb);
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

  test('paper — an even and an odd listbox row in a card hover at one strength', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/usecase/ops-dashboard.zul', { waitUntil: 'networkidle' });
    await setScheme(page, 'dark');
    const hovered = async (row: Locator) => {
      await row.hover();
      return row.evaluate(el => getComputedStyle(el).backgroundColor);
    };
    const rows = page.locator('.z-paper .z-listbox .z-listitem');
    await expect(rows.nth(1)).toHaveClass(/z-listbox-odd/);
    await expect(rows.nth(0)).not.toHaveClass(/z-listbox-odd/);
    expect(await hovered(rows.nth(0)), 'even row against odd row').toBe(await hovered(rows.nth(1)));
  });

  test('paper — a hovered tree row in a card layers on the fill of the card', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/tree.zul', { waitUntil: 'networkidle' });
    const tree = page.locator('.z-tree').first();
    await tree.evaluate(el => el.parentElement!.classList.add('z-paper'));
    await setScheme(page, 'dark');
    const row = tree.locator('.z-treerow').first();
    await row.hover();
    const bg = await cssToRgba(page, await row.evaluate(el => getComputedStyle(el).backgroundColor));
    const t = await readTokens(page, ['--zk-color-on-surface']);
    const card = await cssToRgba(page, await tree.evaluate(el => getComputedStyle(el.parentElement!).backgroundColor));
    const pageFill = await cssToRgba(page, await page.evaluate(() => getComputedStyle(document.body).backgroundColor));
    expect(card, 'the card sits above the page').not.toEqual(pageFill);
    const [r, g, b, a] = t['--zk-color-on-surface'];
    const want = over([r, g, b, a * 0.08], card);
    bg.slice(0, 3).forEach((v, i) => expect(Math.abs(v - want[i]), `rgb(${bg}) against rgb(${want})`).toBeLessThanOrEqual(1.5));
  });

  // The toolbar pop-up is in the DOM while closed; GoldenLayout builds its tab list only when tabs overflow, so a probe.
  for (const [comp, url, sel] of [['toolbar', '/pv/north-toolbar-guard.zul', '.z-toolbar-popup'],
    ['goldenlayout', '/goldenlayout.zul', '.z-goldenlayout-dropdown']]) {
    test(`${comp} — ${sel} takes the pop-up surface in dark and the page surface in light`, { tag: '@ZK-6361' }, async ({ page }) => {
      await page.goto(url, { waitUntil: 'networkidle' });
      if (comp === 'goldenlayout') {
        await page.evaluate(() => document.body.insertAdjacentHTML('beforeend', '<ul class="z-goldenlayout-dropdown"></ul>'));
      }
      for (const [scheme, token] of [['dark', '--zk-color-surface-container'], [null, '--zk-color-surface']] as const) {
        await setScheme(page, scheme);
        const bg = await page.locator(sel).first().evaluate(el => getComputedStyle(el).backgroundColor);
        expect(await cssToRgba(page, bg), scheme ?? 'light').toEqual((await readTokens(page, [token]))[token]);
      }
    });
  }

  test('tbeditor — the dialog stands off its title band in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/tbeditor.zul', { waitUntil: 'networkidle' });
    await page.locator('.z-tbeditor-insertImage-button').click();
    const fill = (sel: string) => page.locator(sel).evaluate(el => getComputedStyle(el).backgroundColor);
    await expect(page.locator('.z-tbeditor-modal-box')).toBeVisible();
    await setScheme(page, 'dark');
    expect(await fill('.z-tbeditor-modal-box'), 'dialog against title band').not.toBe(await fill('.z-tbeditor-modal-title'));
    expect(await fill('.z-tbeditor-modal-box'), 'dialog against Cancel').not.toBe(await fill('.z-tbeditor-modal-reset'));
  });

  test('tbeditor — the placeholder takes the muted text colour', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/tbeditor.zul', { waitUntil: 'networkidle' });
    const editor = page.locator('.z-tbeditor-editor');
    // ZK has no placeholder attribute for the editor box, so the test sets it as an application script would.
    await editor.evaluate(el => { el.setAttribute('placeholder', 'Hint'); el.innerHTML = ''; });
    for (const scheme of ['dark', null]) {
      await setScheme(page, scheme);
      const color = await editor.evaluate(el => getComputedStyle(el, '::before').color);
      const muted = (await readTokens(page, ['--zk-color-on-surface-muted']))['--zk-color-on-surface-muted'];
      expect(await cssToRgba(page, color), scheme ?? 'light').toEqual(muted);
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

  test('progressmeter — the warning and error tracks are a 20% tint of their status colour in both schemes, as the success track is', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/progressmeter.zul', { waitUntil: 'networkidle' });
    const read = () => page.evaluate(() => ['success', 'warning', 'error'].map(v => {
      const probe = document.createElement('div');
      probe.style.backgroundColor = `color-mix(in srgb, var(--zk-color-status-${v}) 20%, transparent)`;
      document.body.appendChild(probe);
      const recipe = getComputedStyle(probe).backgroundColor;
      probe.remove();
      return { v, track: getComputedStyle(document.querySelector(`.z-progressmeter-${v}.z-progressmeter`)!).backgroundColor, recipe };
    }));
    for (const scheme of ['dark', null]) {
      await setScheme(page, scheme);
      for (const { v, track, recipe } of await read()) expect(track, `${scheme ?? 'light'}: ${v} track`).toBe(recipe);
    }
  });

  // Only a browser without `appearance: base-select` paints this image, so the test reads it from the stylesheet.
  test('selectbox — the fallback chevron image keeps 3:1 on a field of the page and of a card in both schemes', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/selectbox.zul', { waitUntil: 'networkidle' });
    const stroke = await page.evaluate(async () => {
      const css = await (await fetch(document.querySelector<HTMLLinkElement>('link[href*="zk.wcs"]')!.href)).text();
      const svg = await (await fetch(css.match(/url\(["']?([^"')]*chevron-down-gray\.svg[^"')]*)/)![1])).text();
      return svg.match(/stroke='(#[^']+)'/)![1];
    });
    const line = await cssToRgba(page, stroke);
    for (const scheme of ['dark', null]) {
      await setScheme(page, scheme);
      for (const [fill, rgba] of Object.entries(await readTokens(page, ['--zk-color-surface', '--zk-paper-bg'])))
        expect(contrast(line, rgba), `${scheme ?? 'light'}: ${stroke} on ${fill}`).toBeGreaterThanOrEqual(3);
    }
  });

  test('dark-mode page — a light root shows one light panel, a dark one a light and a dark panel', { tag: '@ZK-6361' }, async ({ page }) => {
    await page.goto('/usecase/dark-mode.zul', { waitUntil: 'networkidle' });
    const lightness = () => page.locator('.dm-panel').evaluateAll(els => els.filter(el => (el as HTMLElement).offsetWidth)
      .map(el => getComputedStyle(el).backgroundColor)).then(all => Promise.all(all.map(async c => oklabL(await cssToRgba(page, c)))));
    await setScheme(page, null);
    const light = await lightness();
    expect(light, 'light root').toHaveLength(1);
    expect(light[0], 'light root: the panel').toBeGreaterThan(0.95);
    await setScheme(page, 'dark');
    const dark = await lightness();
    expect(dark, 'dark root').toHaveLength(2);
    expect(dark[0], 'dark root: the light panel').toBeGreaterThan(0.95);
    expect(dark[1], 'dark root: the dark panel').toBeLessThan(0.3);
  });

  for (const choice of ['Dark', 'Auto']) {
    test(`dark-mode page — switching to ${choice} at run time re-measures both panels (usecase/dark-mode.zul)`, { tag: '@ZK-6361' }, async ({ page }) => {
      // Through the shell, as deployed: usecase.css is in before the content renders, so the hidden panel is sized at 0.
      await page.goto('/usecase/index.zul#usecase/dark-mode', { waitUntil: 'networkidle' });
      const segment = page.locator('.dm-segment'), panels = page.locator('.dm-panel');
      await expect(segment).toBeVisible();
      await expect(panels.first()).toBeVisible();
      const pick = (name: string) => segment.getByRole('radio', { name, exact: true }).check();
      const soft = expect.configure({ soft: true });
      const listbox = panels.nth(1).locator('.z-listbox');
      const thumbs = (within: Locator) => within.locator('.z-slider').evaluateAll(sliders => sliders.map(el => {
        const track = el.getBoundingClientRect(), thumb = el.querySelector('.z-slider-button')!.getBoundingClientRect();
        return Math.round((thumb.x + thumb.width / 2 - track.x) / track.width * 10) / 10;
      }));
      const expectBothSized = async (when: string) => {
        await expect(listbox).toBeVisible();
        await soft.poll(() => listbox.evaluate(el => {
          const body = el.querySelector('.z-listbox-body')!.getBoundingClientRect();
          return Array.from(el.querySelectorAll('.z-listitem')).filter(row => {
            const r = row.getBoundingClientRect();
            return r.height > 0 && r.top >= body.top - 1 && r.bottom <= body.bottom + 1;
          }).length;
        }), `${when}: rows inside the listbox body`).toBe(3);
        await soft.poll(() => thumbs(panels), `${when}: slider thumbs, as a fraction of the track (curpos 60)`).toEqual([0.6, 0.6]);
      };
      await pick(choice);
      await expectBothSized(choice);
      await pick('Light');
      await expect(listbox).toBeHidden();
      await soft.poll(() => thumbs(panels.first()), 'back to Light: slider thumb of the light panel').toEqual([0.6]);
      await pick(choice);
      await expectBothSized(`${choice} again`);
    });
  }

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
