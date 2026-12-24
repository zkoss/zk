import { test, expect } from '@playwright/test';

// Guard for the width attribute on <popup> and <menupopup>: ZK writes it to the inline width, so no
// theme rule may put a min-width on .z-popup or .z-menupopup that overrides it. IceBlue has none
// either (ZK-6112).
// Fixture: web/pv/popup-width-guard.zul.

const FIXTURE = '/pv/popup-width-guard.zul';

async function openFixture(page: import('@playwright/test').Page) {
  const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
  expect(resp?.status()).toBe(200);
}

async function expectRenderedWidth(popup: import('@playwright/test').Locator, expected: number) {
  await expect(popup).toHaveCount(1);
  await expect.poll(async () => Math.round((await popup.boundingBox())!.width)).toBe(expected);
}

test('<popup width="100px"> renders 100px wide', async ({ page }) => {
  await openFixture(page);
  await page.locator('.z-button').click();
  await expectRenderedWidth(page.locator('.z-popup:visible'), 100);
});

test('<menupopup width="100px"> renders 100px wide', async ({ page }) => {
  await openFixture(page);
  await page.getByText('Right-click for menu').click({ button: 'right' });
  await expectRenderedWidth(page.locator('.z-menupopup:visible'), 100);
});

// Guard for Bandbox popupWidth: ComboWidget._fixsz() writes popupWidth (or the percentage of the
// input width) to the popup's inline width, so no theme rule may put a min-width on
// .z-bandbox-popup that overrides it. IceBlue has none either (ZK-6112).
// Fixture: web/pv/bandbox-popupwidth-guard.zul.

const BANDBOX_FIXTURE = '/pv/bandbox-popupwidth-guard.zul';

// [popupWidth, expected width]: the input is 150px wide, so 120% is 180px.
const CASES = [['200px', 200], ['120%', 180]] as const;

CASES.forEach(([popupWidth, expected], i) => {
  test(`popupWidth="${popupWidth}" renders the popup ${expected}px wide`, async ({ page }) => {
    const resp = await page.goto(BANDBOX_FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await page.locator('.z-bandbox').nth(i).locator('.z-bandbox-button').click();
    const popup = page.locator('.z-bandbox-popup:visible');
    await expect(popup).toHaveCount(1);
    await expect.poll(async () => Math.round((await popup.boundingBox())!.width)).toBe(expected);
  });
});

// Guard for the datebox popup: Datebox.ts widens the popup to the input when the input is wider,
// so the calendar inside must fill it instead of stopping at calendar.css's max-width, which
// would leave a blank strip on the right. IceBlue's calendar fills it too (ZK-6112). A default
// datebox keeps the popup at the calendar's natural width.
// Fixture: web/pv/datebox-popup-fill-guard.zul.

const DATEBOX_FIXTURE = '/pv/datebox-popup-fill-guard.zul';

async function openDatebox(page: import('@playwright/test').Page, i: number) {
  const resp = await page.goto(DATEBOX_FIXTURE, { waitUntil: 'networkidle' });
  expect(resp?.status()).toBe(200);
  await page.locator('.z-datebox').nth(i).locator('.z-datebox-button').click();
  const popup = page.locator('.z-datebox-popup:visible');
  await expect(popup).toHaveCount(1);
  return popup;
}

test('datebox — the calendar fills a popup widened to the input', { tag: '@ZK-6112' }, async ({ page }) => {
  const popup = await openDatebox(page, 0);
  const inputWidth = Math.round((await page.locator('.z-datebox').nth(0).boundingBox())!.width);
  await expect.poll(async () => Math.round((await popup.boundingBox())!.width)).toBe(inputWidth);
  const calendarWidth = Math.round((await popup.locator('.z-calendar').boundingBox())!.width);
  expect(calendarWidth).toBe(inputWidth);
});

test('datebox — a default datebox keeps the popup at the calendar width', { tag: '@ZK-6112' }, async ({ page }) => {
  const popup = await openDatebox(page, 1);
  const calendarMax = await popup.locator('.z-calendar').evaluate(el => getComputedStyle(el).maxWidth);
  await expect.poll(async () => `${Math.round((await popup.boundingBox())!.width)}px`).toBe(calendarMax);
});

test('cascader — the first column has its final width while the popup slides down', { tag: '@ZK-6415' }, async ({ page }) => {
  const resp = await page.goto('/pv/cascader-slide-guard.zul', { waitUntil: 'networkidle' });
  expect(resp?.status()).toBe(200);
  await page.evaluate(() => {
    const frames: { wrapped: boolean; width: number }[] = [];
    (window as any).__cascaderFrames = frames;
    const start = performance.now();
    const sample = () => {
      const cave = document.querySelector('.z-cascader-popup .z-cascader-cave');
      if (cave && cave.getBoundingClientRect().height > 0)
        frames.push({ wrapped: !!cave.closest('.ui-effects-wrapper'), width: cave.getBoundingClientRect().width });
      if (performance.now() - start < 2000) requestAnimationFrame(sample);
    };
    requestAnimationFrame(sample);
  });
  await page.locator('.z-cascader').click();
  await page.waitForTimeout(2100);
  const frames: { wrapped: boolean; width: number }[] = await page.evaluate(() => (window as any).__cascaderFrames);
  const during = frames.filter(f => f.wrapped);
  const after = frames.filter(f => !f.wrapped);
  expect(during.length, 'frames sampled while the slide wrapper is present').toBeGreaterThan(0);
  expect(after.length, 'frames sampled after the slide').toBeGreaterThan(0);
  const final = after[after.length - 1].width;
  for (const f of during) expect(Math.abs(f.width - final)).toBeLessThan(1);
});
