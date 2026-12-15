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
  // ZK-6406: disabled, these still take the pointer: the tooltip shows, and a hover or a click changes nothing.
  const CONTROLS = ['textbox', ...FIELDS, 'select', 'button', 'combobutton', 'toolbarbutton', 'a',
    'checkbox', 'checkboxSwitch', 'checkboxToggle', 'radio', 'tab', 'tabAccordion', 'tabAccordionSelected',
    'listitem', 'listitemOdd', 'listitemSelected', 'listitemMultiple', 'codeeditor', 'codeeditorDark', 'rangeslider', 'multislider'];
  // A test title starts with the widget name; the id of a variant, such as listitemOdd, comes last.
  const widgetOf = (id: string): string => id.replace(/[A-Z].*/, '');
  const variantOf = (id: string): string => widgetOf(id) === id ? '' : ` (${id})`;
  // The tooltip attribute is missing, or ignored on colorbox, so these use tooltiptext (the root's title).
  const TITLE_ONLY = ['chosenbox', 'searchbox', 'selectbox', 'cascader', 'colorbox'];

  const INPLACE = ['textbox', 'combobox', 'bandbox', 'datebox', 'timebox', 'spinner', 'doublespinner', 'timepicker', 'chosenbox'];
  // The children an inputgroup accepts that still take focus on a click when disabled.
  const IN_GROUP = ['combobox', 'bandbox', 'datebox', 'timepicker', 'a', 'toolbarbutton', 'combobutton'];
  const READONLY = ['textbox', 'intbox', 'combobox', 'bandbox', 'datebox', 'timebox', 'spinner', 'doublespinner', 'timepicker', 'daterangebox'];
  // What a user aims at inside the root: [ZUL id, selector].
  const PARTS = [['combobox', '.z-combobox-button'], ['bandbox', '.z-bandbox-button'], ['datebox', '.z-datebox-button'],
    ['timebox', '.z-timebox-icon'], ['spinner', '.z-spinner-icon'], ['doublespinner', '.z-doublespinner-icon'],
    ['timepicker', '.z-timepicker-button'], ['daterangebox', '.z-daterangebox-button'], ['searchbox', '.z-searchbox-icon'],
    ['cascaderSelected', '.z-icon-times'], ['selectRows', 'option'], ['combobutton', '.z-combobutton-icon'],
    ['paging', '.z-paging-button'], ['pagingOs', '.z-paging-button'],
    ['checkbox', '.z-checkbox-mold'], ['checkbox', '.z-checkbox-content'], ['checkboxSwitch', '.z-checkbox-mold'], ['checkboxToggle', '.z-checkbox-mold'],
    ['radio', 'input'], ['radio', '.z-radio-content'], ['tab', '.z-tab-icon'], ['tabAccordion', '.z-tab-icon'], ['listitem', '.z-listitem-icon'],
    ['rangeslider', '.z-sliderbuttons-area'], ['multislider', '.z-sliderbuttons-area']];
  const INVALID = ['textbox', 'intbox', 'combobox', 'bandbox', 'datebox', 'timebox', 'spinner', 'doublespinner', 'timepicker', 'daterangebox'];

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

  // No transition, so a highlight shows at once; no tooltip, so it cannot cover the next part (a slider shows its value in one).
  const STEADY = '*, *::before, *::after { transition: none !important; } .z-popup, .z-sliderbuttons-tooltip { display: none !important; }';

  type Point = { x: number; y: number };

  // Scrolls the control into view; returns the centre of its root, then of each part inside the root's box.
  const partCentres = (page: Page, id: string): Promise<Point[]> =>
    page.evaluate((id) => {
      const root: HTMLElement = zk.Widget.$('$' + id).$n();
      root.scrollIntoView({ block: 'center' });
      const box = root.getBoundingClientRect();
      const points: Point[] = [];
      for (const part of [root, ...root.querySelectorAll('*')]) {
        const r = part.getBoundingClientRect();
        const x = r.left + r.width / 2, y = r.top + r.height / 2;
        if (r.width && r.height && x > box.left && x < box.right && y > box.top && y < box.bottom)
          points.push({ x, y });
      }
      return points;
    }, id);

  // What a hover highlight would change, for the root, each part and their pseudo-elements.
  const paintOf = (page: Page, id: string): Promise<string[]> =>
    page.evaluate((id) => {
      const root: HTMLElement = zk.Widget.$('$' + id).$n();
      return [root, ...root.querySelectorAll('*')].flatMap((part) => ['', '::before', '::after'].map((pseudo) => {
        const style = getComputedStyle(part, pseudo || null);
        return style.display === 'none' ? 'none'
          : [style.color, style.backgroundColor, style.borderTopColor, style.opacity, style.boxShadow,
            style.outlineStyle, style.outlineWidth, style.textDecorationLine, style.transform].join(' ');
      }));
    }, id);

  const hovered = (page: Page, id: string): Promise<boolean> =>
    page.evaluate((id) => zk.Widget.$('$' + id).$n().matches(':hover'), id);

  const expectSteadyOnHover = async (page: Page, id: string): Promise<void> => {
    await page.addStyleTag({ content: STEADY });
    const points = await partCentres(page, id);
    await page.mouse.move(page.viewportSize()!.width - 1, 0);
    const atRest = await paintOf(page, id);
    for (const { x, y } of points) {
      await page.mouse.move(x, y);
      expect(await hovered(page, id), 'the pointer is on the control').toBe(true);
      expect(await paintOf(page, id), `hovering ${Math.round(x)},${Math.round(y)}`).toEqual(atRest);
    }
  };

  const expectSteadyOnClick = async (page: Page, id: string): Promise<void> => {
    await page.addStyleTag({ content: STEADY });
    const points = await partCentres(page, id);
    const away = { x: page.viewportSize()!.width - 1, y: 0 };
    await page.mouse.move(away.x, away.y);
    const atRest = await paintOf(page, id);
    for (const { x, y } of points) {
      await page.mouse.click(x, y);
      await page.mouse.move(away.x, away.y);
      expect(await paintOf(page, id), `clicked ${Math.round(x)},${Math.round(y)}`).toEqual(atRest);
    }
    await expect(page.locator('[id$="-pp"]').filter({ visible: true })).toHaveCount(0);
  };

  test.beforeEach(async ({ page }) => {
    const resp = await page.goto(FIXTURE, { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
  });

  for (const control of CONTROLS) {
    test(`${widgetOf(control)} — a disabled control takes the pointer${variantOf(control)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      const points = await partCentres(page, control);
      const wrong = await page.evaluate(({ id, points }) => {
        const root: HTMLElement = zk.Widget.$('$' + id).$n();
        return points.flatMap(({ x, y }) => {
          const hit = document.elementFromPoint(x, y)!;
          return root.contains(hit) ? [] : [hit.getAttribute('class') ?? hit.tagName];
        });
      }, { id: control, points });
      expect(wrong, 'what the pointer hits behind the control').toEqual([]);
    });

    test(`${widgetOf(control)} — hovering a disabled control shows its tooltip${variantOf(control)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      const [centre] = await partCentres(page, control);
      await page.mouse.move(centre.x, centre.y, { steps: 5 });
      if (TITLE_ONLY.includes(control))
        expect(await page.evaluate(({ x, y }) => document.elementFromPoint(x, y)!.closest('[title]')?.getAttribute('title'), centre),
          'the title the browser shows for the element under the pointer').toBe('Tip');
      else
        await expect(page.locator('.z-popup')).toBeVisible();
    });

    test(`${widgetOf(control)} — hovering a disabled control changes none of its colours${variantOf(control)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      await expectSteadyOnHover(page, control);
    });

    test(`${widgetOf(control)} — clicking a disabled control opens nothing and draws no focus ring${variantOf(control)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      await expectSteadyOnClick(page, control);
    });

    test(`${widgetOf(control)} — clicking a disabled control in forced colours draws no focus outline${variantOf(control)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.emulateMedia({ forcedColors: 'active' });
      await expectSteadyOnClick(page, control);
    });
  }

  for (const field of INPLACE) {
    test(`${field} — hovering a disabled inplace field changes none of its colours`, { tag: '@ZK-6406' }, async ({ page }) => {
      await expectSteadyOnHover(page, `${field}Inplace`);
    });

    // a click on a disabled inplace chosenbox opens its list, as in ZK 10.3
    if (field === 'chosenbox') continue;
    test(`${field} — clicking a disabled inplace field opens nothing and changes none of its colours`, { tag: '@ZK-6406' }, async ({ page }) => {
      await expectSteadyOnClick(page, `${field}Inplace`);
    });
  }

  for (const paging of ['paging', 'pagingOs']) {
    test(`paging — hovering, pressing or clicking a disabled paging changes none of its buttons${variantOf(paging)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.addStyleTag({ content: STEADY });
      const buttons = page.locator('#' + await page.evaluate((id) => zk.Widget.$('$' + id).uuid, paging)).locator('.z-paging-button');
      await page.evaluate((id) => {
        (window as any).fired = 0;
        zk.Widget.$('$' + id).listen({ onPaging: () => { (window as any).fired++; } });
      }, paging);
      await buttons.first().scrollIntoViewIfNeeded();
      await page.mouse.move(0, 0);
      const atRest = await paintOf(page, paging);
      for (const button of await buttons.all()) {
        const box = (await button.boundingBox())!;
        await page.mouse.move(box.x + box.width / 2, box.y + box.height / 2);
        expect(await button.evaluate((element) => element.matches(':hover'))).toBe(true);
        expect(await paintOf(page, paging), 'hovered').toEqual(atRest);
        await page.mouse.down();
        expect(await paintOf(page, paging), 'pressed').toEqual(atRest);
        await page.mouse.up();
      }
      await page.mouse.move(0, 0);
      expect(await paintOf(page, paging), 'clicked').toEqual(atRest);
      expect(await page.evaluate(() => (window as any).fired)).toBe(0);
    });
  }

  for (const slider of ['rangeslider', 'multislider']) {
    test(`${slider} — pressing the handle of a disabled slider changes nothing`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.addStyleTag({ content: STEADY });
      const handle = page.locator('#' + await page.evaluate((id) => zk.Widget.$('$' + id).uuid, slider)).locator('.z-sliderbuttons-button').first();
      await handle.scrollIntoViewIfNeeded();
      const box = (await handle.boundingBox())!;
      await page.mouse.move(page.viewportSize()!.width - 1, 0);
      const atRest = await paintOf(page, slider);
      await page.mouse.move(box.x + box.width / 2, box.y + box.height / 2);
      await page.mouse.down();
      expect(await paintOf(page, slider)).toEqual(atRest);
      expect(await handle.evaluate((element) => getComputedStyle(element).cursor)).toBe('default');
      await page.mouse.up();
    });
  }

  test('pdfviewer — a disabled toolbar button shows its title and does not react to a hover or a press', { tag: '@ZK-6406' }, async ({ page }) => {
    const resp = await page.goto('/pdfviewer.zul', { waitUntil: 'networkidle' });
    expect(resp?.status()).toBe(200);
    const button = page.locator('.z-pdfviewer-toolbar-button[disabled]').first();
    await button.scrollIntoViewIfNeeded();
    const box = (await button.boundingBox())!;
    const centre = { x: box.x + box.width / 2, y: box.y + box.height / 2 };
    const background = () => button.evaluate((element) => getComputedStyle(element).backgroundColor);
    await page.mouse.move(0, 0);
    const atRest = await background();
    await page.mouse.move(centre.x, centre.y);
    expect(await page.evaluate(({ x, y }) => document.elementFromPoint(x, y)!.closest('[title]')?.getAttribute('title'), centre),
      'the title the browser shows').toBe(await button.getAttribute('title'));
    expect(await background(), 'hovered').toBe(atRest);
    await page.mouse.down();
    expect(await background(), 'pressed').toBe(atRest);
    await page.mouse.up();
  });

  for (const [widget, id] of [['select', 'selectRows'], ['selectbox', 'selectbox']]) {
    test(`${widget} — hovering or pressing a disabled multi-row list changes none of its options`, { tag: '@ZK-6406' }, async ({ page }) => {
      // Selectbox has no rows attribute; only multiple, which the client widget has, draws it as an in-page list.
      if (widget === 'selectbox')
        await page.evaluate(() => { zk.Widget.$('$selectbox').setMultiple(true); });
      await expectSteadyOnHover(page, id);
      await page.mouse.move(page.viewportSize()!.width - 1, 0);
      const atRest = await paintOf(page, id);
      for (const { x, y } of await partCentres(page, id)) {
        await page.mouse.move(x, y);
        await page.mouse.down();
        expect(await paintOf(page, id), `pressing ${Math.round(x)},${Math.round(y)}`).toEqual(atRest);
        await page.mouse.up();
      }
    });
  }

  // The components in the cells of a disabled row still work, so they must not look disabled.
  test('listitem — a disabled row dims its text, image and checkbox, not the components in its cells', { tag: '@ZK-6406' }, async ({ page }) => {
    const looks = (id: string, selector: string) => page.evaluate(({ id, selector }) => {
      const part: HTMLElement = zk.Widget.$('$' + id).$n().querySelector(selector);
      let opacity = 1;
      for (let n: Element | null = part; n; n = n.parentElement)
        opacity *= parseFloat(getComputedStyle(n).opacity);
      const { color, backgroundColor, borderTopColor, cursor } = getComputedStyle(part);
      return { opacity: Math.round(opacity * 100) / 100, color, backgroundColor, borderTopColor, cursor };
    }, { id, selector });
    for (const component of ['.z-button', '.z-textbox'])
      expect(await looks('listitemCells', component), component).toEqual(await looks('listitemCellsEnabled', component));
    expect((await looks('listitemCells', '.z-image')).opacity, 'an Image component').toBe(1);

    expect((await looks('listitemCells', '.z-listcell-content')).color, 'the text').toBe(await tokenColor(page, '--zk-color-disabled'));
    expect((await looks('listitemCellsEnabled', '.z-listcell-content')).color, 'the text of an enabled row')
      .toBe(await tokenColor(page, '--zk-color-on-surface'));
    for (const part of ['.z-listcell-content > img', '.z-listitem-checkable']) {
      expect((await looks('listitemCells', part)).opacity, part).toBe(0.38);
      expect((await looks('listitemCellsEnabled', part)).opacity, `${part} of an enabled row`).toBe(1);
    }
  });

  test('listitem — a disabled row of a stacked listbox dims its column names', { tag: '@ZK-6406' }, async ({ page }) => {
    const columnName = (id: string) => page.evaluate((id) => {
      const { content, opacity } = getComputedStyle(zk.Widget.$('$' + id).$n().cells[0], '::before');
      return { content, opacity };
    }, id);
    await expect.poll(() => columnName('listitemStackedEnabled')).toEqual({ content: '"Name"', opacity: '1' });
    expect(await columnName('listitemStacked')).toEqual({ content: '"Name"', opacity: '0.38' });
  });

  // WebDriver refuses a click on a part when the field around it takes the hit; a mouse click works either way.
  for (const [id, selector] of PARTS) {
    test(`${widgetOf(id)} — the ${selector} of a disabled control takes the pointer and shows no hand cursor${variantOf(id)}`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.addStyleTag({ content: STEADY });
      const root = page.locator('#' + await page.evaluate((id) => zk.Widget.$('$' + id).uuid, id));
      const part = root.locator(selector).filter({ visible: true }).first();
      await part.scrollIntoViewIfNeeded();
      const box = (await part.boundingBox())!;
      const centre = { x: box.x + box.width / 2, y: box.y + box.height / 2 };
      await page.mouse.move(centre.x, centre.y);
      expect(await part.evaluate((element, { x, y }) => {
        const hit = document.elementFromPoint(x, y)!;
        return { reached: element.contains(hit), hand: getComputedStyle(hit).cursor === 'pointer' };
      }, centre)).toEqual({ reached: true, hand: false });
    });
  }

  for (const field of READONLY) {
    test(`${field} — a disabled readonly field shows the default cursor everywhere and does not react to a hover`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.evaluate((id) => { zk.Widget.$('$' + id).setReadonly(true); }, field);
      const points = await partCentres(page, field);
      const cursors = await page.evaluate((points) =>
        points.map(({ x, y }) => getComputedStyle(document.elementFromPoint(x, y)!).cursor), points);
      expect(cursors).toEqual(cursors.map(() => 'default'));
      await expectSteadyOnHover(page, field);
    });
  }

  for (const child of IN_GROUP) {
    test(`${child} — clicking a disabled child of an inputgroup draws no ring around the group`, { tag: '@ZK-6406' }, async ({ page }) => {
      await expectSteadyOnClick(page, `${child}Group`);
    });
  }

  test('inputgroup — an enabled field beside a disabled one still draws the ring around the group', { tag: '@ZK-6406' }, async ({ page }) => {
    const outline = (): Promise<string> =>
      page.evaluate(() => getComputedStyle(zk.Widget.$('$mixedGroup').$n()).outlineStyle);
    expect(await outline()).toBe('none');
    await page.evaluate(() => zk.Widget.$('$mixedTextbox').getInputNode().focus());
    expect(await outline()).toBe('solid');
  });

  for (const field of INVALID) {
    test(`${field} — clicking a disabled invalid field draws no focus ring`, { tag: '@ZK-6406' }, async ({ page }) => {
      await page.evaluate((id) => {
        const widget = zk.Widget.$('$' + id);
        // ZK puts the class on the root of a daterangebox and on the input of the others.
        const target: HTMLElement = id === 'daterangebox' ? widget.$n() : widget.getInputNode();
        target.classList.add(widget.$s('invalid'));
      }, field);
      await expectSteadyOnClick(page, field);
    });
  }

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

test.describe('checkbox molds', () => {
  const FIXTURE = '/pv/checkbox-toggle-disabled-guard.zul';
  const DISABLED_OPACITY = 0.38;
  const MOLD = '.z-checkbox-mold';

  // the part's opacity times every ancestor's: what the eye sees
  const opacity = (page: Page, id: string, part: string): Promise<number> =>
    page.evaluate(([id, part]) => {
      let opacity = 1;
      for (let n: Element | null = zk.Widget.$('$' + id).$n().querySelector(part); n; n = n.parentElement)
        opacity *= parseFloat(getComputedStyle(n).opacity);
      return Math.round(opacity * 100) / 100;
    }, [id, part]);
  const labelOpacity = (page: Page, id: string): Promise<number> => opacity(page, id, '.z-checkbox-content');
  const moldStyle = (page: Page, id: string, pseudo: string, prop: string): Promise<string> =>
    page.evaluate(([id, mold, pseudo, prop]) =>
      getComputedStyle(zk.Widget.$('$' + id).$n().querySelector(mold), pseudo).getPropertyValue(prop),
    [id, MOLD, pseudo, prop]);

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

  test('checkbox — a disabled tristate looks like the disabled default mold and shows no hover ring', { tag: '@ZK-6412' }, async ({ page }) => {
    for (const id of ['tristateOff', 'tristateOn', 'tristateIndeterminate'])
      expect.soft(await labelOpacity(page, id), `${id} label`).toBe(DISABLED_OPACITY);
    expect.soft(await labelOpacity(page, 'tristateEnabled'), 'enabled tristate label').toBe(1);
    expect.soft(await opacity(page, 'tristateOff', MOLD), 'tristate box').toBe(await opacity(page, 'defaultOff', MOLD));
    expect.soft(await opacity(page, 'tristateOn', MOLD), 'checked tristate box').toBe(await opacity(page, 'defaultOn', MOLD));
    expect.soft(await moldStyle(page, 'tristateOn', '::after', 'background-color'), 'checked tristate mark')
      .toBe(await moldStyle(page, 'defaultOn', '::after', 'background-color'));
    expect.soft(await moldStyle(page, 'tristateIndeterminate', '::after', 'background-color'), 'indeterminate tristate mark')
      .toBe(await moldStyle(page, 'defaultIndeterminate', '::after', 'background-color'));

    const mold = page.locator(`[id="${await page.evaluate(() => zk.Widget.$('$tristateOff').uuid)}"] > ${MOLD}`);
    await mold.hover();
    expect(await mold.evaluate((element) => element.matches(':hover')), 'the pointer is on the box').toBe(true);
    await page.waitForTimeout(500);
    expect(await moldStyle(page, 'tristateOff', '::before', 'opacity'), 'hover ring').toBe('0');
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
