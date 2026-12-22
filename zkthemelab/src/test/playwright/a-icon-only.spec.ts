import { test, expect, Page } from '@playwright/test';

// Guard for zul a.css (ZK-6112): the icon/label gap of an A is a flex gap, so it only appears
// between an icon and a label. An icon-only A is as wide as its icon (a margin on the icon left
// 8px of trailing space), and dir="reverse" still separates the label from the icon.
// Fixture: web/pv/a-icon-only-guard.zul

const FIXTURE = '/pv/a-icon-only-guard.zul';
const MIN_ICON_GAP_PX = 4;
const MIN_TARGET_PX = 24; // the width za11y gives an icon-only A for WCAG 2.5.8 where no line is cut; its height stays the line's
declare const zk: any;

test.beforeEach(async ({ page }) => {
  const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
  expect(resp?.status()).toBe(200);
});

test('an icon-only A is as wide as its icon', async ({ page }) => {
  const link = page.locator('.icon-only');
  const linkBox = (await link.boundingBox())!;
  const iconBox = (await link.locator('[class*="z-icon-"]').boundingBox())!;
  expect(Math.abs(linkBox.width - iconBox.width)).toBeLessThanOrEqual(0.5);
});

for (const [sclass, iconFirst] of [['labelled', true], ['reversed', false]] as const) {
  test(`${sclass}: the label keeps its gap from the icon`, async ({ page }) => {
    const gap = await page.locator(`.${sclass}`).evaluate((a, iconFirst) => {
      const icon = a.querySelector('[class*="z-icon-"]')!.getBoundingClientRect();
      const range = document.createRange();
      range.selectNodeContents(a);
      range.setStartAfter(a.querySelector('[class*="z-icon-"]')!);
      if (!iconFirst) {
        range.setStart(a, 0);
        range.setEndBefore(a.querySelector('[class*="z-icon-"]')!);
      }
      const label = range.getBoundingClientRect();
      return iconFirst ? label.left - icon.right : icon.left - label.right;
    }, iconFirst);
    expect(gap).toBeGreaterThanOrEqual(MIN_ICON_GAP_PX);
  });
}

// The glyph is the icon's ::before, which only the DevTools protocol can measure.
async function glyphBox(page: Page, selector: string) {
  const cdp = await page.context().newCDPSession(page);
  const { root } = await cdp.send('DOM.getDocument', {});
  const { nodeId } = await cdp.send('DOM.querySelector', { nodeId: root.nodeId, selector });
  const { node } = await cdp.send('DOM.describeNode', { nodeId });
  const before = node.pseudoElements!.find((p) => p.pseudoType === 'before')!;
  const { model } = await cdp.send('DOM.getBoxModel', { backendNodeId: before.backendNodeId });
  return { x: model.border[0], width: model.border[2] - model.border[0] };
}

test('a — an icon-only link is a 24px wide target with its icon centred', { tag: '@ZK-6112' }, async ({ page }) => {
  const linkBox = (await page.locator('.icon-only').boundingBox())!;
  const glyph = await glyphBox(page, '.icon-only > [class*="z-icon-"]');
  expect(linkBox.width).toBeGreaterThanOrEqual(MIN_TARGET_PX);
  expect(Math.abs((glyph.x - linkBox.x) - (linkBox.x + linkBox.width - glyph.x - glyph.width))).toBeLessThanOrEqual(1);
});

const geometry = (page: Page, selector: string) => page.locator(selector).evaluateAll((links) => links.map((a) => {
  const icon = a.querySelector('[class*="z-icon-"]')!;
  const range = document.createRange();
  range.selectNodeContents(a);
  range.setStartAfter(icon);
  const origin = a.getBoundingClientRect();
  return [origin, icon.getBoundingClientRect(), range.getBoundingClientRect()]
    .flatMap((r) => [r.left - origin.left, r.top - origin.top, r.width, r.height])
    .map((v) => Math.round(v * 10) / 10);
}));

async function withAndWithoutSheet<T>(page: Page, measure: () => Promise<T>) {
  const withSheet = await measure();
  const disabled = await page.evaluate(() => {
    const sheets = Array.from(document.styleSheets).filter((sheet) => sheet.href?.includes('/za11y/css/marble'));
    sheets.forEach((sheet) => { sheet.disabled = true; });
    return sheets.length;
  });
  expect(disabled).toBe(1);
  return [withSheet, await measure()] as const;
}

test('a — the za11y sheet leaves a labelled icon link alone', { tag: '@ZK-6112' }, async ({ page }) => {
  const [withSheet, without] = await withAndWithoutSheet(page, () => geometry(page, '.column > .z-a, .row > .z-a'));
  expect(withSheet).toHaveLength(4);
  expect(withSheet).toEqual(without);
});

const widths = (page: Page, selector: string) => page.locator(selector).evaluateAll((links) => links.map((a) =>
  [a, a.querySelector('[class*="z-icon-"]')!].map((el) => Math.round(el.getBoundingClientRect().width * 10) / 10)));

// These containers cut a line too long for them, so a wider link could hide the next one.
test('a — the za11y sheet keeps the width of an icon-only link in a container that cuts a line', { tag: '@ZK-6112' }, async ({ page }) => {
  const [withSheet, without] = await withAndWithoutSheet(page,
    () => widths(page, ':is(.z-grid, .z-listbox, .z-tree, .z-hlayout, .z-caption, .z-splitlayout) a.z-a'));
  expect(withSheet).toHaveLength(18);
  expect(withSheet).toEqual(without);
});

test('a — the za11y sheet keeps an icon-only link that is 24px wide already', { tag: '@ZK-6112' }, async ({ page }) => {
  const [withSheet, without] = await withAndWithoutSheet(page, () => widths(page, '.wide'));
  expect(withSheet).toHaveLength(3);
  expect(withSheet).toEqual(without);
});

test('a — a label set later drops the 24px icon box', { tag: '@ZK-6112' }, async ({ page }) => {
  await page.evaluate(() => zk.Widget.$(document.querySelector('.icon-only')).setLabel('Home'));
  expect(await geometry(page, '.icon-only')).toEqual(await geometry(page, '.labelled'));
});
