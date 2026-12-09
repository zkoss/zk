import { test, expect, type Locator, type Page } from '@playwright/test';
import { contrast, cssToRgba, oklabL, readTokens, Rgba, setScheme } from './dark-scan';

const { PNG } = require('playwright-core/lib/utilsBundle');

async function open(page: Page, url: string): Promise<void> {
  await page.goto(url, { waitUntil: 'networkidle' });
  await setScheme(page, 'dark');
}

async function colorsOf(target: Locator): Promise<{ bg: Rgba; fg: Rgba }> {
  return target.evaluate((el) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const rgba = (css: string): [number, number, number, number] => {
      ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      return [d[0], d[1], d[2], d[3] / 255];
    };
    const layers: [number, number, number, number][] = [];
    for (let e: Element | null = el; e; e = e.parentElement) {
      const c = rgba(getComputedStyle(e).backgroundColor);
      if (c[3] > 0) layers.push(c);
      if (c[3] >= 1) break;
    }
    let bg: [number, number, number, number] = [255, 255, 255, 1];
    for (let i = layers.length - 1; i >= 0; i--) {
      const [r, g, b, a] = layers[i];
      bg = [r * a + bg[0] * (1 - a), g * a + bg[1] * (1 - a), b * a + bg[2] * (1 - a), 1];
    }
    return { bg, fg: rgba(getComputedStyle(el).color) };
  });
}

async function expectLighterHover(page: Page, item: Locator, what: string): Promise<void> {
  await page.mouse.move(0, 0);
  const rest = await colorsOf(item);
  await item.hover();
  await page.evaluate(() => new Promise<void>(r => requestAnimationFrame(() => requestAnimationFrame(() => r()))));
  const hovered = await colorsOf(item);
  expect(oklabL(hovered.bg) - oklabL(rest.bg), `${what}: hover rgb(${hovered.bg.slice(0, 3)}) over rest rgb(${rest.bg.slice(0, 3)})`)
    .toBeGreaterThan(0.02);
  expect(contrast(hovered.fg, hovered.bg), `${what}: hovered label`).toBeGreaterThanOrEqual(4.5);
}

async function lightSurfacesIn(root: Locator, except = ''): Promise<string[]> {
  return root.evaluate((el, skip) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const lin = (c: number) => { const s = c / 255; return s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4; };
    const L = (css: string) => {
      ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      if (d[3] < 128) return -1;
      const [R, G, B] = [lin(d[0]), lin(d[1]), lin(d[2])];
      return 0.2104542553 * Math.cbrt(0.4122214708 * R + 0.5363020237 * G + 0.0514459929 * B)
        + 0.793617931 * Math.cbrt(0.2119034982 * R + 0.6806995451 * G + 0.1073969566 * B)
        - 0.0040720468 * Math.cbrt(0.0883024619 * R + 0.2817188376 * G + 0.6299787005 * B);
    };
    const out: string[] = [];
    for (const e of [el, ...Array.from(el.querySelectorAll('*'))]) {
      const cs = getComputedStyle(e);
      const r = e.getBoundingClientRect();
      if (cs.display === 'none' || cs.visibility !== 'visible' || r.width * r.height < 1) continue;
      if (skip && e.matches(skip)) continue;
      if (L(cs.backgroundColor) > 0.9) out.push(`${e.tagName.toLowerCase()}.${String(e.className).trim().split(/\s+/).join('.')} ${cs.backgroundColor}`);
    }
    return out;
  }, except);
}

test.describe('dark-ee', () => {
  test('navitem — the hover state layer lightens the item in dark', async ({ page }) => {
    await open(page, '/navbar.zul');
    const item = page.locator('.z-navbar:not(.z-navbar-collapsed) .z-navitem:not(.z-navitem-selected):not(.z-navitem-disabled) .z-navitem-content:visible').first();
    await expect(item).toBeVisible();
    await expectLighterHover(page, item, 'navitem');
  });

  test('cascader — the hover state layer lightens an option in dark', async ({ page }) => {
    await open(page, '/cascader.zul');
    await page.locator('.z-cascader:not(.z-cascader-disabled)').first().click();
    const item = page.locator('.z-cascader-popup:visible .z-cascader-item:not(.z-cascader-selected):not(.z-cascader-active)').first();
    await expect(item).toBeVisible();
    await expectLighterHover(page, item, 'cascader item');
  });

  test('daterangebox — the open pop-up, its header included, paints no light surface in dark', async ({ page }) => {
    await open(page, '/daterangebox.zul');
    await page.locator('.z-daterangebox:not(.z-daterangebox-disabled):not(.z-daterangebox-readonly) .z-daterangebox-button').first().click();
    const popup = page.locator('.z-daterangebox-popup:visible').first();
    await expect(popup).toBeVisible();
    expect(await lightSurfacesIn(popup)).toEqual([]);
  });

  test('daterangebox — the calendar header shows the pop-up surface in dark', async ({ page }) => {
    await open(page, '/daterangebox.zul');
    await page.locator('.z-daterangebox:not(.z-daterangebox-disabled):not(.z-daterangebox-readonly) .z-daterangebox-button').first().click();
    const popup = page.locator('.z-daterangebox-popup:visible').first();
    await expect(popup).toBeVisible();
    const header = popup.locator('.z-calendar-header').first();
    expect((await colorsOf(header)).bg, 'header over the pop-up').toEqual((await colorsOf(popup)).bg);
  });

  test('timepicker — the open pop-up paints no light surface in dark', async ({ page }) => {
    await open(page, '/timepicker.zul');
    await page.locator('.z-timepicker:not(.z-timepicker-disabled):not(.z-timepicker-readonly) .z-timepicker-button').first().click();
    const popup = page.locator('.z-timepicker-popup:visible').first();
    await expect(popup).toBeVisible();
    expect(await lightSurfacesIn(popup)).toEqual([]);
  });

  test('timepicker — the hover state layer lightens an option in dark', async ({ page }) => {
    await open(page, '/timepicker.zul');
    await page.locator('.z-timepicker:not(.z-timepicker-disabled):not(.z-timepicker-readonly) .z-timepicker-button').first().click();
    const item = page.locator('.z-timepicker-popup:visible .z-timepicker-option:not(.z-timepicker-option-selected)').first();
    await expect(item).toBeVisible();
    await expectLighterHover(page, item, 'timepicker option');
  });

  test('tbeditor — the hover state layer lightens a dropdown entry in dark', async ({ page }) => {
    await open(page, '/tbeditor.zul');
    await page.locator('.z-tbeditor-open-dropdown:visible').first().click();
    const item = page.locator('.z-tbeditor-dropdown:visible button').first();
    await expect(item).toBeVisible();
    await expectLighterHover(page, item, 'tbeditor dropdown entry');
  });

  test('signature — the pad stays white paper in dark', async ({ page }) => {
    await open(page, '/signature.zul');
    const pad = page.locator('.z-signature canvas:visible').first();
    await expect(pad).toBeVisible();
    const png = PNG.sync.read(await pad.screenshot());
    const at = ((png.height >> 1) * png.width + (png.width >> 1)) * 4;
    const paper: Rgba = [png.data[at], png.data[at + 1], png.data[at + 2], 1];
    expect(oklabL(paper), `pad centre rgb(${paper.slice(0, 3)})`).toBeGreaterThan(0.95);
  });

  test('drawer — an open drawer sits on the dialog surface in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await open(page, '/drawer.zul');
    await page.getByRole('button', { name: 'Open Left', exact: true }).click();
    const drawer = page.locator('.z-drawer-real:visible').first();
    await expect(drawer).toBeVisible();
    const bg = await cssToRgba(page, await drawer.evaluate(el => getComputedStyle(el).backgroundColor));
    expect(bg).toEqual((await readTokens(page, ['--zk-color-surface-container-high']))['--zk-color-surface-container-high']);
  });

  test('skeleton — the placeholder stands above every surface step up to a dialog in dark', { tag: '@ZK-6361' }, async ({ page }) => {
    await open(page, '/skeleton.zul');
    const fill = await page.locator('.z-skeleton-active').first().evaluate(el => getComputedStyle(el, '::after').backgroundColor);
    const t = await readTokens(page, ['--zk-color-surface-container-high']);
    expect(oklabL(await cssToRgba(page, fill)), `placeholder ${fill}`).toBeGreaterThan(oklabL(t['--zk-color-surface-container-high']));
  });

  test('grid stacking — odd and even cards share one fill in dark, as the stacking listbox does', { tag: '@ZK-6361' }, async ({ page }) => {
    await open(page, '/grid-responsive.zul');
    const rows = page.locator('.z-grid--stacking > .z-grid-body > table > tbody:not(.z-grid-emptybody) > tr.z-row');
    const odd = await colorsOf(rows.and(page.locator('.z-grid-odd')).first());
    const even = await colorsOf(rows.and(page.locator(':not(.z-grid-odd)')).first());
    expect(odd.bg, `odd card rgb(${odd.bg.slice(0, 3)}), even card rgb(${even.bg.slice(0, 3)})`).toEqual(even.bg);
  });

  test('cropper — the frame and toolbar take dark surfaces; only the handles stay white', async ({ page }) => {
    await open(page, '/cropper.zul');
    const cropper = page.locator('.z-cropper:visible').first();
    await expect(cropper).toBeVisible();
    expect(await lightSurfacesIn(cropper, 'img, canvas, [class*="ord-"], [class*="ord-"] *')).toEqual([]);
  });
});
