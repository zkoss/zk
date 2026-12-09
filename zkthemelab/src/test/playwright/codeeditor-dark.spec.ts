import { test, expect, type Page } from '@playwright/test';
import { contrast, cssToRgba, readTokens, Rgba, setScheme } from './dark-scan';

const LADDER = ['surface-container-lowest', 'surface', 'surface-container-low', 'surface-container',
  'surface-container-high', 'surface-container-highest'].map(t => `--zk-color-${t}`);

async function editorBackground(page: Page, selector: string): Promise<Rgba> {
  return page.locator(selector).first().evaluate((el) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const layers: number[][] = [];
    for (let e: Element | null = el; e; e = e.parentElement) {
      ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = getComputedStyle(e).backgroundColor; ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      if (d[3] > 0) layers.push([d[0], d[1], d[2], d[3] / 255]);
      if (d[3] === 255) break;
    }
    let bg = [255, 255, 255];
    for (let i = layers.length - 1; i >= 0; i--) {
      const [r, g, b, a] = layers[i];
      bg = [Math.round(r * a + bg[0] * (1 - a)), Math.round(g * a + bg[1] * (1 - a)), Math.round(b * a + bg[2] * (1 - a))];
    }
    return [...bg, 1] as Rgba;
  });
}

async function openDark(page: Page): Promise<void> {
  await page.goto('/codeeditor.zul', { waitUntil: 'networkidle' });
  await page.waitForSelector('.z-codeeditor .cm-editor');
  await setScheme(page, 'dark');
}

test.describe('codeeditor-dark', () => {
  test('codeeditor — the default editor follows the surface token on a dark page', async ({ page }) => {
    await openDark(page);
    const [surface] = Object.values(await readTokens(page, ['--zk-color-surface']));
    expect(await editorBackground(page, '.z-codeeditor:not(.z-codeeditor-dark):not(.z-codeeditor-disabled) .cm-editor')).toEqual(surface);
  });

  test('codeeditor — the dark editor sits on the dark surface ladder', async ({ page }) => {
    await openDark(page);
    const ladder = Object.values(await readTokens(page, LADDER)).map(c => JSON.stringify(c));
    const bg = await editorBackground(page, '.z-codeeditor-dark');
    expect(ladder, `dark editor rgb(${bg.slice(0, 3)}) is one of the dark surface tokens`).toContain(JSON.stringify(bg));
  });

  // The caret is the browser's native one, painted in caret-color: the CE build has no drawSelection to draw its own.
  for (const [name, editor] of [['default', '.z-codeeditor:not(.z-codeeditor-dark):not(.z-codeeditor-disabled)'], ['dark', '.z-codeeditor-dark']]) {
    test(`codeeditor — the caret of the ${name} editor keeps 3:1 against its background on a dark page`, async ({ page }) => {
      await openDark(page);
      const caret = await cssToRgba(page, await page.locator(`${editor} .cm-content`).first().evaluate(el => getComputedStyle(el).caretColor));
      const bg = await editorBackground(page, `${editor} .cm-editor`);
      expect(contrast(caret, bg), `caret rgb(${caret.slice(0, 3)}) on rgb(${bg.slice(0, 3)})`).toBeGreaterThanOrEqual(3);
    });
  }

  test('codeeditor — the default editor keeps the light syntax palette on a light page whose color-scheme is dark', async ({ page }) => {
    await page.goto('/codeeditor.zul', { waitUntil: 'networkidle' });
    await page.waitForSelector('.z-codeeditor .cm-editor');
    await setScheme(page, null);
    await page.evaluate(() => { document.documentElement.style.colorScheme = 'dark'; });
    const editor = '.z-codeeditor:not(.z-codeeditor-dark):not(.z-codeeditor-disabled)';
    const colors = await page.locator(`${editor} .cm-content`).first()
      .evaluate(el => Array.from(el.querySelectorAll('span'), s => getComputedStyle(s).color));
    expect(colors, 'a keyword in the light palette, #708').toContain('rgb(119, 0, 136)');
    const caret = await cssToRgba(page, await page.locator(`${editor} .cm-content`).first().evaluate(el => getComputedStyle(el).caretColor));
    const bg = await editorBackground(page, `${editor} .cm-editor`);
    expect(contrast(caret, bg), `caret rgb(${caret.slice(0, 3)}) on rgb(${bg.slice(0, 3)})`).toBeGreaterThanOrEqual(3);
  });

  test('codeeditor — auto is no third color scheme: the widget renders it as light, while dark switches', async ({ page }) => {
    await openDark(page);
    const classes = await page.evaluate(() => {
      const zk = (window as unknown as { zk: { Widget: { $(n: Element): { setColorScheme(s: string): void } } } }).zk;
      const el = document.querySelector('.z-codeeditor:not(.z-codeeditor-dark):not(.z-codeeditor-disabled)')!;
      const before = el.className;
      zk.Widget.$(el).setColorScheme('auto');
      const auto = el.className;
      zk.Widget.$(el).setColorScheme('dark');
      return { before, auto, dark: el.className };
    });
    expect(classes.auto).toBe(classes.before);
    expect(classes.dark.split(' '), 'the control: dark does switch the class').toContain('z-codeeditor-dark');
  });
});
