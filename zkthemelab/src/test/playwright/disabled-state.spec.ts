import { test, expect, Page } from '@playwright/test';
import { cssToRgba, readTokens, Rgba, setScheme } from './dark-scan';

// Disabled state: a disabled part that does nothing when clicked looks disabled, and no hover highlight
// suggests otherwise. Each component keeps its own fixture and helpers inside its describe.

declare const zk: any;

// Guard for tree.css on a disabled treeitem with checkmark="true" (ZK-6112, ZK-332): only the row text is
// dimmed, so the checkbox or radio, whose ::before border the text colour does not reach, must be dimmed on
// its own; clicking it does nothing. Hovering the row must not turn its border primary either.
// Fixture: web/pv/tree-disabled-checkmark-guard.zul
test.describe('treeitem', () => {
  const FIXTURE = '/pv/tree-disabled-checkmark-guard.zul';
  const DISABLED_OPACITY = 0.38;

  // The DOM id of a treeitem's row, by the item's ZUL id.
  const rowId = (page: Page, item: string): Promise<string> =>
    page.evaluate((item) => zk.Widget.$('$' + item).treerow.uuid, item);

  async function effectiveOpacity(page: Page, item: string): Promise<number> {
    const id = await rowId(page, item);
    return page.locator(`[id="${id}"] .z-treerow-checkable`).evaluate((span) => {
      let opacity = 1;
      for (let n: Element | null = span; n && !n.classList.contains('z-tree'); n = n.parentElement)
        opacity *= parseFloat(getComputedStyle(n).opacity);
      return Math.round(opacity * 100) / 100;
    });
  }

  async function borderColor(page: Page, item: string): Promise<string> {
    const id = await rowId(page, item);
    return page.locator(`[id="${id}"] .z-treerow-checkable > i`)
      .evaluate((icon) => getComputedStyle(icon, '::before').borderTopColor);
  }

  async function hover(page: Page, item: string) {
    await page.locator(`[id="${await rowId(page, item)}"] .z-treecell-text`).hover();
  }

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('treeitem — a disabled item dims its checkbox and radio, an enabled one does not', { tag: '@ZK-332' }, async ({ page }) => {
    expect(await effectiveOpacity(page, 'multiOn')).toBe(1);
    expect(await effectiveOpacity(page, 'multiOff')).toBe(DISABLED_OPACITY);
    expect(await effectiveOpacity(page, 'multiOffSelected')).toBe(DISABLED_OPACITY);
    expect(await effectiveOpacity(page, 'singleOn')).toBe(1);
    expect(await effectiveOpacity(page, 'singleOff')).toBe(DISABLED_OPACITY);
  });

  for (const [tree, kind] of [['multi', 'checkbox'], ['single', 'radio']] as const) {
    test(`treeitem — hovering a disabled row keeps its ${kind} border`, { tag: '@ZK-332' }, async ({ page }) => {
      const atRest = await borderColor(page, `${tree}Off`);
      await hover(page, `${tree}On`);
      await expect.poll(() => borderColor(page, `${tree}On`), 'an enabled row highlights its box on hover')
        .not.toBe(atRest);
      await hover(page, `${tree}Off`);
      await expect.poll(() => borderColor(page, `${tree}Off`)).toBe(atRest);
    });
  }
});

// Guard for tbeditor.css: Trumbowyg puts z-tbeditor-disabled on the box itself, not on an ancestor of it.
// Fixture: web/pv/tbeditor-disabled-guard.zul
test.describe('tbeditor', () => {
  const FIXTURE = '/pv/tbeditor-disabled-guard.zul';
  const TOKEN = '--zk-color-outline-variant';

  const boxBorder = async (page: Page, id: string): Promise<Rgba> =>
    cssToRgba(page, await page.evaluate((id) =>
      getComputedStyle(zk.Widget.$('$' + id).$n().querySelector('.z-tbeditor-box')).borderTopColor, id));

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  for (const scheme of [null, 'dark']) {
    test(`tbeditor — a disabled editor draws its border in outline-variant in ${scheme ?? 'light'}`, { tag: '@ZK-6361' }, async ({ page }) => {
      await setScheme(page, scheme);
      const outlineVariant = (await readTokens(page, [TOKEN]))[TOKEN];
      expect(await boxBorder(page, 'enabled'), 'an enabled box keeps its own border').not.toEqual(outlineVariant);
      expect(await boxBorder(page, 'disabled'), 'the disabled box border').toEqual(outlineVariant);
    });
  }
});

// Guard for the disabled field family: a disabled field swaps its outline for outline-variant and its
// fill for surface-container-low, so one disabled field does not read as an enabled one beside the
// textbox. The opacity is left alone; every field dims by the same token.
// Fixture: web/pv/disabled-fields-guard.zul
test.describe('disabled fields', () => {
  const FIXTURE = '/pv/disabled-fields-guard.zul';
  const FIELDS = ['intbox', 'combobox', 'bandbox', 'datebox', 'timebox', 'spinner', 'doublespinner', 'timepicker',
    'daterangebox', 'chosenbox', 'searchbox', 'selectbox', 'cascader', 'colorbox'];

  type Surface = { border: string; background: string };

  // The root's own border and fill, by the field's ZUL id (a textbox or intbox is its own root).
  const surfaceOf = (page: Page, id: string): Promise<Surface> =>
    page.evaluate((id) => {
      const style = getComputedStyle(zk.Widget.$('$' + id).$n());
      return { border: style.borderTopColor, background: style.backgroundColor };
    }, id);

  // A token's computed colour, resolved through a probe element.
  const tokenColor = (page: Page, token: string): Promise<string> =>
    page.evaluate((token) => {
      const probe = document.body.appendChild(document.createElement('span'));
      probe.style.color = `var(${token})`;
      const color = getComputedStyle(probe).color;
      probe.remove();
      return color;
    }, token);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('textbox — a disabled root uses outline-variant and surface-container-low', async ({ page }) => {
    expect(await surfaceOf(page, 'textbox')).toEqual({
      border: await tokenColor(page, '--zk-color-outline-variant'),
      background: await tokenColor(page, '--zk-color-surface-container-low'),
    });
  });

  for (const field of FIELDS) {
    test(`${field} — a disabled root draws the same border and fill as a disabled textbox`, async ({ page }) => {
      expect(await surfaceOf(page, field)).toEqual(await surfaceOf(page, 'textbox'));
    });
  }
});

test.describe('checkbox toggle', () => {
  const FIXTURE = '/pv/checkbox-toggle-disabled-guard.zul';
  const DISABLED_OPACITY = 0.38;

  const labelOpacity = (page: Page, id: string): Promise<number> =>
    page.evaluate((id) => {
      let opacity = 1;
      for (let n: Element | null = zk.Widget.$('$' + id).$n().querySelector('.z-checkbox-content'); n; n = n.parentElement)
        opacity *= parseFloat(getComputedStyle(n).opacity);
      return Math.round(opacity * 100) / 100;
    }, id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('checkbox toggle — a disabled toggle dims its label like the default and switch molds', { tag: '@ZK-6412' }, async ({ page }) => {
    expect(await labelOpacity(page, 'defaultOff')).toBe(DISABLED_OPACITY);
    expect(await labelOpacity(page, 'switchOff')).toBe(DISABLED_OPACITY);
    expect(await labelOpacity(page, 'toggleOff')).toBe(DISABLED_OPACITY);
    expect(await labelOpacity(page, 'toggleOnChecked')).toBe(DISABLED_OPACITY);
    expect(await labelOpacity(page, 'toggleEnabled')).toBe(1);
  });
});

test.describe('chip', () => {
  const FIXTURE = '/pv/chip-disabled-close-guard.zul';

  const closeOpacity = (page: Page, id: string): Promise<number> =>
    page.evaluate((id) => {
      let opacity = 1;
      for (let n: Element | null = zk.Widget.$('$' + id).$n().querySelector('.z-chip-close'); n; n = n.parentElement)
        opacity *= parseFloat(getComputedStyle(n).opacity);
      return Math.round(opacity * 1000) / 1000;
    }, id);

  const chipOpacity = (page: Page, id: string): Promise<number> =>
    page.evaluate((id) => parseFloat(getComputedStyle(zk.Widget.$('$' + id).$n()).opacity), id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('chip — a disabled chip dims its close icon only once', { tag: '@ZK-6413' }, async ({ page }) => {
    const enabled = await closeOpacity(page, 'enabled');
    const expected = Math.round(enabled * await chipOpacity(page, 'disabled') * 1000) / 1000;
    await expect.poll(() => closeOpacity(page, 'disabled')).toBe(expected);
  });
});

test.describe('combobutton toolbar', () => {
  const FIXTURE = '/pv/combobutton-toolbar-disabled-guard.zul';

  const colors = (page: Page, id: string): Promise<{ border: string; divider: string }> =>
    page.evaluate((id) => {
      const root = zk.Widget.$('$' + id).$n();
      return {
        border: getComputedStyle(root).borderTopColor,
        divider: getComputedStyle(root.querySelector('.z-combobutton-button')).borderLeftColor,
      };
    }, id);

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  test('combobutton toolbar — a disabled root border takes the divider\'s disabled colour', { tag: '@ZK-6414' }, async ({ page }) => {
    const enabled = await colors(page, 'enabled');
    const disabled = await colors(page, 'disabled');
    expect(disabled.border).toBe(disabled.divider);
    expect(disabled.border).not.toBe(enabled.border);
  });
});
