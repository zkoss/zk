import { test, expect, Page } from '@playwright/test';
import { contrast, cssToRgba, over, readTokens, Rgba, setScheme } from './dark-scan';

// Colour: a component takes its container's text colour, warning and error containers keep distinct hues,
// and status surfaces keep legible pairs in both schemes. Each component keeps its fixture inside its describe.

const SCHEMES = [null, 'dark'] as const;
const schemeName = (scheme: string | null) => scheme ?? 'light';

// The colour `color-mix(in oklab, <tone> <share>, <surface>)` resolves to: a status surface's fill in that scheme.
async function tint(page: Page, tone: string, scheme: string | null): Promise<Rgba> {
  return cssToRgba(page, await page.evaluate((value) => {
    const probe = document.createElement('div');
    probe.style.backgroundColor = value;
    document.body.append(probe);
    const resolved = getComputedStyle(probe).backgroundColor;
    probe.remove();
    return resolved;
  }, `color-mix(in oklab, var(${tone}) ${scheme ? 22 : 8}%, var(--zk-color-surface))`));
}

// A status card's resolved background, text and icon colours, and its pointer's colour when it has one.
async function cardColors(page: Page, root: string, content: string, icon: string, pointer?: string) {
  const css = await page.locator(root).first().evaluate((el, [c, i, p]) => {
    const pointerEl = p ? el.querySelector(p) : null;
    const side = pointerEl && ['Top', 'Right', 'Bottom', 'Left']
      .map(s => getComputedStyle(pointerEl).getPropertyValue(`border-${s.toLowerCase()}-color`))
      .find(v => v !== 'rgba(0, 0, 0, 0)');
    return { bg: getComputedStyle(el.querySelector(c)!).backgroundColor, fg: getComputedStyle(el.querySelector(c)!).color,
      icon: getComputedStyle(el.querySelector(i)!).color, pointer: side ?? null };
  }, [content, icon, pointer ?? '']);
  const rgba = (v: string) => cssToRgba(page, v);
  return { bg: await rgba(css.bg), fg: await rgba(css.fg), icon: await rgba(css.icon), pointer: css.pointer ? await rgba(css.pointer) : null };
}

// Guard for Label colour: a label inherits its container's colour, so no theme rule may set a
// colour on .z-label. IceBlue sets none either (ZK-6112).
// Fixture: web/pv/label-color-guard.zul.
test.describe('label', () => {
  const FIXTURE = '/pv/label-color-guard.zul';
  const RED = 'rgb(204, 0, 0)';
  const DEFAULT_TEXT = 'rgba(0, 0, 0, 0.87)';

  const colorOf = (page: import('@playwright/test').Page, selector: string) =>
    page.locator(selector).evaluate(el => getComputedStyle(el).color);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('plain text follows the red container', async ({ page }) => {
    expect(await colorOf(page, '.z-label:has-text("Plain text")')).toBe(RED);
  });

  test('label follows the red container', async ({ page }) => {
    expect(await colorOf(page, '.z-label:has-text("Label in a red div")')).toBe(RED);
  });

  test('label in a container without a colour keeps the default text colour', async ({ page }) => {
    expect(await colorOf(page, '.z-label:has-text("Label in a default div")')).toBe(DEFAULT_TEXT);
  });
});

// ZK-6112: `--zk-color-warning-container` must not read as the error container's peach.
// Fixtures: web/pv/warning-container-guard.zul, web/pv/notification-fill-guard.zul
test.describe('notification', () => {
  const FIXTURE = '/pv/warning-container-guard.zul';
  const MIN_HUE_GAP = 30;
  const TOLERANCE_DEG = 2;

  // Chrome serialises `color-mix(in oklab, …)` as `oklab(L a b)`; an 8-bit read is too coarse for the hue of so light a tint.
  function oklabHue(css: string): number {
    const m = css.match(/^oklab\([\d.]+ (-?[\d.]+) (-?[\d.]+)/);
    expect(m, `not an oklab() colour: ${css}`).not.toBeNull();
    return ((Math.atan2(Number(m![2]), Number(m![1])) * 180) / Math.PI + 360) % 360;
  }

  async function open(page: Page, css?: string) {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    if (css) await page.addStyleTag({ content: css });
    await expect(page.locator('.z-notification-warning .z-notification-content')).toBeVisible();
    await expect(page.locator('.z-notification-error .z-notification-content')).toBeVisible();
  }

  const computed = (page: Page, value: string) => page.evaluate((v) => {
    const probe = document.createElement('span');
    probe.style.backgroundColor = v;
    document.body.append(probe);
    const resolved = getComputedStyle(probe).backgroundColor;
    probe.remove();
    return resolved;
  }, value);

  test('warning and error notification containers are at least 30° apart in hue', async ({ page }) => {
    await open(page);
    const warning = oklabHue(await computed(page, 'var(--zk-color-warning-container)'));
    const error = oklabHue(await computed(page, 'var(--zk-color-error-container)'));
    expect(warning - error, `warning h ${warning}, error h ${error}`).toBeGreaterThanOrEqual(MIN_HUE_GAP);
  });

  test('an overridden status-warning tone drives the warning container, and the overridden seed its text', { tag: ['@ZK-6361', '@marble-issue-111'] }, async ({ page }) => {
    await open(page, ':root { --zk-color-warning: #2e7d32; --zk-color-status-warning: #43a047; }');
    const container = await computed(page, 'var(--zk-color-warning-container)');
    const tone = await computed(page, 'color-mix(in oklab, #43a047, #43a047)');
    expect(Math.abs(oklabHue(container) - oklabHue(tone)), `tone ${tone}, container ${container}`).toBeLessThanOrEqual(TOLERANCE_DEG);
    const text = (await readTokens(page, ['--zk-color-on-warning-container']))['--zk-color-on-warning-container'];
    expect(text[1], `text ${text} takes the green seed`).toBeGreaterThan(text[0]);
    expect(contrast(text, await cssToRgba(page, container)), 'text on the container').toBeGreaterThanOrEqual(4.5);
  });

  test('notification — each type is a light tint of its status tone, the pointer takes the fill, text and icon stay legible', { tag: ['@ZK-6361', '@marble-issue-111'] }, async ({ page }) => {
    const resp = await page.goto('/pv/notification-fill-guard.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await expect(page.locator('.z-notification-pointer:visible')).toHaveCount(3);
    for (const scheme of SCHEMES) {
      await setScheme(page, scheme);
      for (const [type, tone] of [['info', '--zk-color-status-info'], ['warning', '--zk-color-status-warning'], ['error', '--zk-color-error']]) {
        const at = `${schemeName(scheme)} ${type}`;
        const card = await cardColors(page, `.z-notification-${type}`, '.z-notification-content', ':scope > .z-notification-icon', '.z-notification-pointer');
        expect(card.bg, `${at}: fill`).toEqual(await tint(page, tone, scheme));
        expect(card.pointer, `${at}: pointer`).toEqual(card.bg);
        expect(contrast(card.fg, card.bg), `${at}: text`).toBeGreaterThanOrEqual(4.5);
        expect(contrast(card.icon, card.bg), `${at}: icon`).toBeGreaterThanOrEqual(3);
      }
    }
  });
});

// The toast takes the same status surfaces as the notification (notification.css, toast.css).
test.describe('toast', () => {
  test('toast — each type is a light tint of its status tone, as the notification is, with legible text and icon', { tag: ['@ZK-6361', '@marble-issue-111'] }, async ({ page }) => {
    const resp = await page.goto('/toast.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    for (const scheme of SCHEMES) {
      await setScheme(page, scheme);
      for (const [type, tone] of [['info', '--zk-color-status-info'], ['warning', '--zk-color-status-warning'], ['error', '--zk-color-error']]) {
        const at = `${schemeName(scheme)} ${type}`;
        const card = await cardColors(page, `.z-toast-${type}`, '.z-toast-content', ':scope > .z-toast-icon');
        expect(card.bg, `${at}: fill`).toEqual(await tint(page, tone, scheme));
        expect(contrast(card.fg, card.bg), `${at}: text`).toBeGreaterThanOrEqual(4.5);
        expect(contrast(card.icon, card.bg), `${at}: icon`).toBeGreaterThanOrEqual(3);
      }
    }
  });
});

// A badge carries the same fill and label pair as the filled button of its severity (button.css), so a count reads
// as white on a capped fill in light and dark on a light fill in dark.
test.describe('badge', () => {
  const PAIRS: [string, string, string][] = [
    ['success', '--zk-color-success', '--zk-color-on-success'],
    ['warning', '--zk-color-warning-fill', '--zk-color-on-warning'],
    ['error', '--zk-color-error', '--zk-color-on-error'],
    ['info', '--zk-color-status-info-fill', '--zk-color-on-status'],
    ['neutral', '--zk-color-status-neutral-fill', '--zk-color-on-status'],
  ];

  test('badge — each severity takes its filled-button pair and a count clears 4.5:1 in both schemes', { tag: ['@ZK-6361', '@marble-issue-95'] }, async ({ page }) => {
    const resp = await page.goto('/badge.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    for (const scheme of SCHEMES) {
      await setScheme(page, scheme);
      for (const [severity, fill, label] of PAIRS) {
        const at = `${schemeName(scheme)} ${severity}`;
        const indicator = page.locator(`.z-badge-${severity}:not(.z-badge-dot) > .z-badge-indicator`).first();
        const css = await indicator.evaluate(el => [getComputedStyle(el).backgroundColor, getComputedStyle(el).color]);
        const [bg, fg]: Rgba[] = [await cssToRgba(page, css[0]), await cssToRgba(page, css[1])];
        const tokens = await readTokens(page, [fill, label]);
        expect(bg, `${at}: fill`).toEqual(tokens[fill]);
        expect(fg, `${at}: count`).toEqual(tokens[label]);
        expect(contrast(fg, bg), `${at}: count on fill`).toBeGreaterThanOrEqual(4.5);
      }
    }
  });
});

// errorbox.css: the constraint error bubble writes its message in --zk-color-on-error-container on the
// error container. A screenshot does not catch the text colour falling back to the ordinary text
// colour (both are near-black), so the computed colour is compared with the token.
test.describe('errorbox', () => {
  test('errorbox text is drawn in --zk-color-on-error-container', async ({ page }) => {
    const resp = await page.goto('/errorbox.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    const box = page.locator('.z-errorbox').first();
    await expect(box).toBeVisible();
    const { text, token } = await box.evaluate((el) => {
      const probe = document.createElement('span');
      probe.style.color = 'var(--zk-color-on-error-container)';
      document.body.appendChild(probe);
      const resolved = getComputedStyle(probe).color;
      probe.remove();
      return { text: getComputedStyle(el).color, token: resolved };
    });
    expect(text).toBe(token);
  });
});

// The success and warning seeds hold 4.5:1 as text on the surface and on their own hover tint, and under a filled label.
// Fixture: web/pv/button-status-color-guard.zul
test.describe('button', () => {
  const SEEDS = { success: [0, 125, 76], warning: [186, 74, 0] } as const;

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto('/pv/button-status-color-guard.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('button — the light success and warning seeds are #007d4c and #ba4a00', { tag: '@ZK-6431' }, async ({ page }) => {
    await setScheme(page, null);
    const tokens = await readTokens(page, ['--zk-color-success', '--zk-color-warning']);
    for (const tone of ['success', 'warning'] as const)
      expect(tokens[`--zk-color-${tone}`], tone).toEqual([...SEEDS[tone], 1]);
  });

  for (const scheme of SCHEMES) {
    for (const tone of ['success', 'warning'] as const) {
      test(`button — ${schemeName(scheme)} ${tone}: text holds 4.5:1 on the surface and on its hover tint, the filled label 4.5:1 on its fill`, { tag: '@ZK-6431' }, async ({ page }) => {
        await setScheme(page, scheme);
        const surface = (await readTokens(page, ['--zk-color-surface']))['--zk-color-surface'];
        for (const variant of ['outlined', 'text']) {
          const btn = page.locator(`.z-button-${variant}-${tone}`);
          const fg = await cssToRgba(page, await btn.evaluate(el => getComputedStyle(el).color));
          expect(contrast(fg, surface), `${variant}: text on the surface`).toBeGreaterThanOrEqual(4.5);
          await btn.hover();
          const layer = await btn.evaluate(el => {
            const cs = getComputedStyle(el, '::before');
            return { bg: cs.backgroundColor, opacity: parseFloat(cs.opacity) };
          });
          expect(layer.opacity, `${variant}: the hover state layer shows`).toBeGreaterThan(0);
          const [r, g, b, a] = await cssToRgba(page, layer.bg);
          const tint = over([r, g, b, a * layer.opacity], surface);
          expect(contrast(fg, tint), `${variant}: text on the hover tint`).toBeGreaterThanOrEqual(4.5);
          await page.mouse.move(0, 0);
        }
        const filled = await page.locator(`.z-button-${tone}`).evaluate(el =>
          ({ fg: getComputedStyle(el).color, bg: getComputedStyle(el).backgroundColor }));
        expect(contrast(await cssToRgba(page, filled.fg), await cssToRgba(page, filled.bg)), 'filled: label on the fill')
          .toBeGreaterThanOrEqual(4.5);
      });
    }
  }
});
