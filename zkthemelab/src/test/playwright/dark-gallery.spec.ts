import { test, expect, type Page } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';
import { AGGREGATE_PAGES } from './aggregate-pages';
import { darkOnlyFailures, isAllowed, oklabL, readAllowed, readTokens, Rgba, scanContrast, scanResidual, TextHit } from './dark-scan';

const WEB_DIR = path.resolve(__dirname, '../../main/webapp/web');

// The SKIP set of forced-colors-gallery.spec.ts: pages a page scan cannot judge (non-visual, device or animated).
const SKIP = new Set([
  ...AGGREGATE_PAGES,
  'area', 'html', 'iframe', 'imagemap',
  'scrollbar',
  'camera', 'barcodescanner', 'captcha', 'video', 'audio', 'fileupload', 'loading', 'loadingbar',
]);

const pages = fs.readdirSync(WEB_DIR)
  .filter(f => f.endsWith('.zul'))
  .map(f => f.replace(/\.zul$/, ''))
  .filter(name => !SKIP.has(name))
  .sort();

const NEAR_WHITE_L = 0.9;

const DESIGNED_LIGHT: [RegExp, string][] = [
  [/\.z-button-light\b/, 'the light button keeps its light fill (dark-mode.spec.ts dark-hierarchy)'],
];

const PAGE_ERRORS: [string, RegExp, string][] = [
  ['avatar', /\/img\/does-not-exist\.jpg/, 'the page shows the fallback of an image that fails to load'],
];

const TEXT_ALLOWED = readAllowed('text-contrast-allow.json');

// The attribute is set as soon as <html> exists, before the stylesheets apply: what the library property renders.
async function loadDark(page: Page, url: string): Promise<string[]> {
  const errors: string[] = [];
  const comp = url.replace(/^\/|\.zul$/g, '');
  page.on('console', m => {
    if (m.type() !== 'error' || PAGE_ERRORS.some(([c, re]) => c === comp && re.test(m.location().url))) return;
    errors.push(`${m.text()} ${m.location().url}`);
  });
  page.on('pageerror', e => errors.push(e.message));
  await page.addInitScript(() => {
    const set = () => document.documentElement.setAttribute('data-color-scheme', 'dark');
    if (document.documentElement) set();
    else new MutationObserver((_, o) => { if (document.documentElement) { set(); o.disconnect(); } }).observe(document, { childList: true });
  });
  await page.goto(url, { waitUntil: 'networkidle' });
  await page.waitForFunction(() => {
    const zk = (window as unknown as { zk?: { booted: boolean; loading: number; mounting: boolean; processing: boolean } }).zk;
    return !zk || (zk.booted && !zk.loading && !zk.mounting && !zk.processing);
  });
  await page.addStyleTag({ content: '*,*::before,*::after{transition:none !important}' });
  return errors;
}

async function rescan(page: Page) {
  return page.evaluate(() => { delete (window as unknown as { __zkScan?: unknown }).__zkScan; })
    .then(() => page.evaluate(scanContrast));
}

async function lightThenDark(page: Page): Promise<TextHit[]> {
  await page.evaluate(() => document.documentElement.removeAttribute('data-color-scheme'));
  const light = await rescan(page);
  await page.evaluate(() => {
    document.documentElement.setAttribute('data-color-scheme', 'dark');
    delete (window as unknown as { __zkScan?: unknown }).__zkScan;
  });
  await page.evaluate(() => new Promise<void>(r => requestAnimationFrame(() => requestAnimationFrame(() => r()))));
  const dark = await page.evaluate(scanContrast);
  return darkOnlyFailures(light, dark);
}

const USECASE_PAGES = [['usecase/dark-mode', '/usecase/dark-mode.zul']];

test.describe('dark-gallery', () => {
  for (const [comp, url] of [...pages.map(c => [c, `/${c}.zul`]), ...USECASE_PAGES]) {
    test(comp, async ({ page }) => {
      const errors = await loadDark(page, url);
      const failures: string[] = [];
      const scheme = await page.evaluate(() => getComputedStyle(document.documentElement).colorScheme);
      if (scheme !== 'dark') failures.push(`used color-scheme is "${scheme}"`);
      const residual = await page.evaluate(scanResidual, NEAR_WHITE_L);
      if (!(residual.docL < 0.3)) failures.push(`document background ${residual.docBg} is not dark`);
      const inverse = await page.evaluate(() => {
        const probe = document.body.appendChild(document.createElement('div'));
        probe.style.background = 'var(--zk-color-inverse-surface)';
        const bg = getComputedStyle(probe).backgroundColor;
        probe.remove();
        return bg;
      });
      for (const hit of residual.hits) {
        if (hit.pageOwned || hit.bg === inverse || DESIGNED_LIGHT.some(([re]) => re.test(hit.sel))) continue;
        failures.push(`residual light surface ${hit.sel} ${hit.bg} (${hit.area}px²)`);
      }
      for (const h of await lightThenDark(page)) {
        if (!isAllowed(TEXT_ALLOWED, comp, h.sel, h.text)) failures.push(`text only fails in dark: ${h.sel} "${h.text}" ${h.fg} on ${h.bg} = ${h.ratio}`);
      }
      failures.push(...errors.map(e => `console error: ${e}`));
      expect(failures, `${comp}.zul in dark:\n${failures.join('\n')}`).toEqual([]);
    });
  }
});

const PLAIN = ':not([class*="-disabled"]):not([class*="-readonly"]):not([class*="-inplace"])';

// Toast and notification close after 3 s; a timer of exactly that delay is dropped (popup-gallery.spec.ts).
async function keepAutoCloseFromFiring(page: Page): Promise<void> {
  await page.addInitScript(ms => {
    const realSetTimeout = window.setTimeout.bind(window);
    window.setTimeout = ((handler: TimerHandler, delay?: number, ...args: unknown[]) =>
      delay === ms ? 0 : realSetTimeout(handler, delay, ...args)) as typeof window.setTimeout;
  }, 3000);
}

const OPEN_STATES: [string, string, (page: Page) => Promise<void>, string, 'inverse'?][] = [
  ['combobox', 'combobox', p => p.locator(`.z-combobox${PLAIN} .z-combobox-button`).first().click(), '.z-combobox-popup'],
  ['menu', 'menubar', p => p.getByText('Project', { exact: true }).first().click(), '.z-menupopup'],
  // A tablet renders every datebox readonly (no on-screen keyboard), so readonly is not excluded here.
  ['datebox', 'datebox', p => p.locator('.z-datebox:not([class*="-disabled"]):not([class*="-inplace"]) .z-datebox-button:visible').first().click(), '.z-datebox-popup'],
  ['colorbox', 'colorbox', p => p.locator('.z-colorbox:not(.z-colorbox-disabled)').first().click(), '.z-colorbox-popup'],
  ['messagebox', 'messagebox', p => p.getByRole('button', { name: 'Warning', exact: true }).click(), '.z-messagebox-window'],
  ['notification', 'notification', p => p.getByRole('button', { name: 'Info', exact: true }).click(), '.z-notification-open'],
  ['tooltip', 'popup', p => p.getByRole('button', { name: 'Click', exact: true }).click(), '.z-popup-tooltip', 'inverse'],
];

test.describe('dark-gallery open-state', () => {
  for (const [comp, url, open, root, role] of OPEN_STATES) {
    test(`${comp} — the open pop-up is ${role ? 'the inverse surface' : 'a dark surface'} with legible text`, async ({ page }) => {
      await keepAutoCloseFromFiring(page);
      const errors = await loadDark(page, `/${url}.zul`);
      await open(page);
      const popup = page.locator(`${root}:visible`).first();
      await expect(popup, `${root} opens`).toBeVisible();
      await page.mouse.move(0, 0);
      const failures: string[] = [];
      const surface = await popup.evaluate((el) => {
        const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
        const rgba = (css: string): number[] => {
          ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
          const d = ctx.getImageData(0, 0, 1, 1).data;
          return [d[0], d[1], d[2], d[3] / 255];
        };
        for (const e of [el, ...Array.from(el.querySelectorAll('*'))]) {
          const c = rgba(getComputedStyle(e).backgroundColor);
          if (c[3] > 0.5) return c;
        }
        return null;
      }) as Rgba | null;
      const inverse = role && (await readTokens(page, ['--zk-color-inverse-surface']))['--zk-color-inverse-surface'];
      if (!surface) failures.push(`${root} paints no surface`);
      else if (inverse) {
        if (surface.join() !== inverse.join()) failures.push(`${root} surface rgb(${surface.slice(0, 3).join(', ')}) is not the inverse surface rgb(${inverse.slice(0, 3).join(', ')})`);
      } else if (oklabL(surface) > 0.5) failures.push(`${root} surface rgb(${surface.slice(0, 3).join(', ')}) is light`);
      for (const h of await lightThenDark(page)) {
        if (!isAllowed(TEXT_ALLOWED, comp, h.sel, h.text)) failures.push(`text only fails in dark: ${h.sel} "${h.text}" ${h.fg} on ${h.bg} = ${h.ratio}`);
      }
      failures.push(...errors.map(e => `console error: ${e}`));
      expect(failures, `${comp} open in dark:\n${failures.join('\n')}`).toEqual([]);
    });
  }
});

test.describe('dark-gallery tablet sheet', () => {
  test('timebox — the tablet wheel sheet takes the pop-up surface of the datebox sheet in dark', async ({ page }, testInfo) => {
    test.skip(!testInfo.project.name.endsWith('-tablet'), 'the wheel sheet is the mobile mold');
    await loadDark(page, '/timebox.zul');
    const btn = page.locator('.z-timebox .z-timebox-button').first();
    const box = (await btn.boundingBox())!;
    await page.touchscreen.tap(box.x + box.width / 2, box.y + box.height / 2);
    const sheet = page.locator('.z-timebox-popup:visible').first();
    await expect(sheet).toBeVisible();
    const [bg, popupBg] = await sheet.evaluate((el) => {
      const probe = document.body.appendChild(document.createElement('div'));
      probe.style.background = 'var(--zk-datebox-popup-bg)';
      const want = getComputedStyle(probe).backgroundColor;
      probe.remove();
      return [getComputedStyle(el).backgroundColor, want];
    });
    expect(bg, 'timebox sheet background').toBe(popupBg);
  });
});
