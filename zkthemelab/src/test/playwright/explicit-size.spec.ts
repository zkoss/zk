import { test, expect } from '@playwright/test';

// Explicit size: a size the page sets on a component (an attribute, vflex, an anchor) wins over the theme's
// default size or spacing, and an empty grid or listbox body gets no height from the theme. Each component keeps its own fixture and helpers inside its describe.

declare const zk: any;

// Guard for toolbarbutton.css (ZK-6112, ZK-2802): a button without an inline height grows with a large image,
// but an inline height (the height attribute, vflex) still sizes the button, as under IceBlue. A min-height
// on every button would keep these at 36px.
// Fixture: web/pv/toolbarbutton-height-guard.zul
test.describe('toolbarbutton', () => {
  const FIXTURE = '/pv/toolbarbutton-height-guard.zul';
  const IMAGE_HEIGHT = 72;
  // [widget id, what it is, expected height]
  const FIXED = [
    ['plain', 'a button without a height', 36],
    ['height24', 'height="24px"', 24],
    ['vflex', 'vflex in a 24px parent', 24],
    ['imageHeight24', 'a large image with height="24px"', 24],
  ] as const;

  const height = (page: import('@playwright/test').Page, id: string) =>
    page.evaluate((id) => zk.Widget.$('$' + id).$n().offsetHeight, id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  for (const [id, what, expected] of FIXED) {
    test(`toolbarbutton — ${what} is ${expected}px tall`, { tag: '@ZK-2802' }, async ({ page }) => {
      expect(await height(page, id)).toBe(expected);
    });
  }

  test('toolbarbutton — a button without a height grows taller than its large image', { tag: '@ZK-2802' }, async ({ page }) => {
    await expect.poll(() => height(page, 'image')).toBeGreaterThan(IMAGE_HEIGHT);
  });
});

// Guard for portallayout.css (ZK-6112): vflex panels are CSS flex items, which keep room for their margin, so a
// margin under the last panel of a column without a title is an empty strip at the column's bottom, as it is not
// under IceBlue. The panels are spaced by --zk-spacing-3 only between each other.
// Fixture: web/pv/portallayout-last-panel-guard.zul
test.describe('portallayout', () => {
  const FIXTURE = '/pv/portallayout-last-panel-guard.zul';

  // Vertical bounds of the elements matching a selector inside the portallayout with that widget id
  const bounds = (page: import('@playwright/test').Page, layoutId: string, selector: string) =>
    page.evaluate(({ layoutId, selector }) =>
      Array.from(zk.Widget.$('$' + layoutId).$n().querySelectorAll(selector), (el: Element) => {
        const { top, bottom } = el.getBoundingClientRect();
        return { top, bottom };
      }), { layoutId, selector });

  const spacing3 = (page: import('@playwright/test').Page) =>
    page.evaluate(() => {
      const probe = document.createElement('div');
      probe.style.width = 'var(--zk-spacing-3)';
      document.body.appendChild(probe);
      const width = probe.getBoundingClientRect().width;
      probe.remove();
      return width;
    });

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await page.evaluate(() => document.fonts.ready);
  });

  test('portallayout — the last panel of a column without a title reaches the column bottom', { tag: '@ZK-6112' }, async ({ page }) => {
    const columns = await bounds(page, 'plain', '.z-portalchildren-content');
    const panels = await bounds(page, 'plain', '.z-portalchildren-content > .z-panel');
    // Panel 2 closes column 1 and Panel 3 closes column 2
    expect(panels[1].bottom).toBeCloseTo(columns[0].bottom, 0);
    expect(panels[2].bottom).toBeCloseTo(columns[1].bottom, 0);
  });

  test('portallayout — panels in a column without a title are spaced by --zk-spacing-3', { tag: '@ZK-6112' }, async ({ page }) => {
    const panels = await bounds(page, 'plain', '.z-portalchildren-content > .z-panel');
    expect(panels[1].top - panels[0].bottom).toBeCloseTo(await spacing3(page), 0);
  });

  test('portallayout — a column with a title keeps its spacing under the last panel', { tag: '@ZK-6112' }, async ({ page }) => {
    const [column] = await bounds(page, 'framedAuto', '.z-portalchildren-frame');
    const [panel] = await bounds(page, 'framedAuto', '.z-portalchildren-content > .z-panel');
    // the frame's border and the column's 1px clearing spacer add to the spacing
    expect(column.bottom - panel.bottom).toBeGreaterThanOrEqual(await spacing3(page));
  });
});

// Guard for anchorlayout.css (ZK-6112): the children float, as under IceBlue, so a child that fits beside a taller
// sibling goes there. In a wrapping flex row each line is as tall as its tallest item, so "b" would start a new
// line under "tall", outside the layout.
// Fixture: web/pv/anchorlayout-float-guard.zul
test.describe('anchorlayout', () => {
  const FIXTURE = '/pv/anchorlayout-float-guard.zul';

  const rect = (page: import('@playwright/test').Page, id: string) =>
    page.evaluate((id) => {
      const { left, top, right, bottom } = zk.Widget.$('$' + id).$n().getBoundingClientRect();
      return { left, top, right, bottom };
    }, id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await page.evaluate(() => document.fonts.ready);
  });

  test('anchorlayout — a child that fits beside a taller sibling sits beside it', { tag: '@ZK-6112' }, async ({ page }) => {
    const [layout, a, b] = await Promise.all(['layout', 'a', 'b'].map((id) => rect(page, id)));
    const layoutWidth = layout.right - layout.left;
    expect(b.left - layout.left).toBeCloseTo(layoutWidth / 2, -1);
    expect(b.top).toBeCloseTo(a.bottom, 0);
  });

  test('anchorlayout — the children stay inside the layout box', { tag: '@ZK-6112' }, async ({ page }) => {
    const layout = await page.evaluate(() => {
      const n = zk.Widget.$('$layout').$n();
      return { scrollHeight: n.scrollHeight, clientHeight: n.clientHeight };
    });
    expect(layout.scrollHeight).toBeLessThanOrEqual(layout.clientHeight);
  });

  // A layout with overflow:hidden would clip the ring of a child at its edge. The ring is compared on a strip
  // above the focused button: it differs from the unfocused strip only if the ring is drawn there.
  test("anchorlayout — a focused child's focus ring is not clipped by the layout", { tag: '@ZK-6112' }, async ({ page }) => {
    const button = await page.evaluate(() => {
      const { x, y, width } = zk.Widget.$('$focusable').$n().getBoundingClientRect();
      return { x, y, width };
    });
    const strip = { x: button.x - 4, y: button.y - 4, width: button.width + 8, height: 3 };
    const unfocused = await page.screenshot({ clip: strip });
    await page.keyboard.press('Tab');
    await expect(page.locator('.z-button:focus-visible')).toHaveCount(1);
    const focused = await page.screenshot({ clip: strip });
    expect(focused.equals(unfocused)).toBe(false);
  });
});

// Guard for grid.css and listbox.css (ZK-6112, B36-2805177): a Grid or Listbox without rows shows no height of its own,
// as under IceBlue (at most the 1px its empty cell gets there), and with an emptyMessage the body is as tall as the
// message box plus that same 1px (a8d0d9c1de keeps it so an empty table can still scroll sideways, B70-ZK-2290). The
// empty cell must not keep the browser's default td padding, which added 2px both times.
// A Tree has no empty cell (Tree.ts renders none), so it is not covered.
// Fixture: web/pv/empty-mesh-body-guard.zul
test.describe('empty mesh body', () => {
  const EMPTY_CELL_BOTTOM_PADDING_PX = 1;

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto('/pv/empty-mesh-body-guard.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await page.evaluate(() => document.fonts.ready);
  });

  const bodyHeight = (page: import('@playwright/test').Page, id: string) =>
    page.evaluate((id) => zk.Widget.$('$' + id).$n('body').getBoundingClientRect().height, id);
  const messageBoxHeight = (page: import('@playwright/test').Page, id: string, name: string) =>
    page.evaluate(({ id, name }) => zk.Widget.$('$' + id).$n().querySelector('.z-' + name + '-emptybody-content').getBoundingClientRect().height, { id, name });

  for (const name of ['listbox', 'grid']) {
    test(`${name} — an empty body shows no height of its own`, { tag: '@ZK-6112' }, async ({ page }) => {
      expect(await bodyHeight(page, name)).toBeLessThanOrEqual(EMPTY_CELL_BOTTOM_PADDING_PX);
    });

    test(`${name} — with an emptyMessage the body is as tall as the message box plus the empty cell's bottom padding`, { tag: '@ZK-6112' }, async ({ page }) => {
      const id = name + 'Message';
      expect(await messageBoxHeight(page, id, name)).toBeGreaterThan(0);
      expect(await bodyHeight(page, id)).toBeCloseTo(await messageBoxHeight(page, id, name) + EMPTY_CELL_BOTTOM_PADDING_PX, 0);
    });
  }
});

// ZK-6461 (misc.css): the placeholder has the widget's own tag and inline size; only its ::before spins.
// Fixture: web/pv/renderdefer-placeholder-guard.zul
test.describe('renderdefer placeholder', () => {
  // A deferred widget is not bound, so only its uuid reaches the placeholder
  const probe = (page: import('@playwright/test').Page, id: string) =>
    page.evaluate((id) => {
      const widget = zk.Widget.$('$' + id);
      const el = widget.$n() || document.getElementById(widget.uuid)!;
      const { top, bottom, left, width, height } = el.getBoundingClientRect();
      const { display, transform } = getComputedStyle(el);
      const ring = getComputedStyle(el, '::before');
      return { top, bottom, left, width, height, display, transform,
        ring: [ring.width, ring.height, ring.animationName] };
    }, id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto('/pv/renderdefer-placeholder-guard.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    await page.evaluate(() => document.fonts.ready);
  });

  test('div — a deferred placeholder keeps the set size, stays still and spins a 24px ring', { tag: '@ZK-6461' }, async ({ page }) => {
    const div = await probe(page, 'd');
    expect(div.transform).toBe('none');
    expect(div.width).toBeCloseTo(400, 0);
    expect(div.height).toBeCloseTo(120, 0);
    expect((await probe(page, 'after')).top).toBeGreaterThanOrEqual(div.bottom - 1);
    expect(div.ring).toEqual(['24px', '24px', 'z-loading-spin']);
  });

  test('grid — a deferred placeholder keeps the set size and leaves the labels above and below in place', { tag: '@ZK-6461' }, async ({ page }) => {
    const grid = await probe(page, 'g');
    expect(grid.transform).toBe('none');
    expect(grid.width).toBeCloseTo(640, 0);
    expect(grid.height).toBeCloseTo(300, 0);
    expect((await probe(page, 'above')).bottom).toBeLessThanOrEqual(grid.top + 1);
    expect((await probe(page, 'below')).top).toBeGreaterThanOrEqual(grid.bottom - 1);
  });

  test('tab — a deferred placeholder in a horizontal tabbox centres the ring', { tag: '@ZK-6461' }, async ({ page }) => {
    for (const id of ['tabTop', 'tabBottom']) {
      const { height } = await probe(page, id);
      expect(height, id).toBeGreaterThan(24);
      const marginTop = await page.evaluate((id) =>
        parseFloat(getComputedStyle(document.getElementById(zk.Widget.$('$' + id).uuid)!, '::before').marginTop), id);
      expect.soft(Math.abs(marginTop - (height - 24) / 2), id).toBeLessThanOrEqual(1);
    }
  });

  test('row — a deferred placeholder keeps its own line', { tag: '@ZK-6461' }, async ({ page }) => {
    const first = await probe(page, 'r1');
    const second = await probe(page, 'r2');
    expect([first.display, second.display]).toEqual(['table-row', 'table-row']);
    expect(second.top).toBeGreaterThanOrEqual(first.bottom - 1);
  });

  test('listcell — a deferred placeholder stays a table cell under its header', { tag: '@ZK-6461' }, async ({ page }) => {
    expect((await probe(page, 'lc')).display).toBe('table-cell');
    const header = await page.locator('.z-listheader').nth(1).boundingBox();
    expect((await probe(page, 'next')).left).toBeCloseTo(header!.x, 0);
  });
});
