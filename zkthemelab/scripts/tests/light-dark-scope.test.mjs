// The light scheme supports Chrome 122, which lacks light-dark(): it may appear only under a [data-color-scheme] rule. ZKCML_ROOT scans another zkcml checkout.
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { describe, it } from 'node:test';
import postcss from 'postcss';
import { ZKTHEMELAB_DIR } from './helpers.mjs';

const ZK_ROOT = path.resolve(ZKTHEMELAB_DIR, '..');
const ZKCML_ROOT = process.env.ZKCML_ROOT ?? path.resolve(ZK_ROOT, '../zkcml');
const CE_ROOT = path.join(ZK_ROOT, 'zul/src/main/resources/web');
const EE_ROOTS = ['zkex', 'zkmax', 'za11y'].map(module => path.join(ZKCML_ROOT, module, 'src/main/resources/web'));

function cssFiles(dir) {
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const file = path.join(dir, entry.name);
    if (entry.isDirectory()) return cssFiles(file);
    return entry.name.endsWith('.css') ? [file] : [];
  });
}

function unscopedLightDark(css) {
  const found = [];
  postcss.parse(css).walkDecls((decl) => {
    if (!decl.value.includes('light-dark(')) return;
    for (let node = decl.parent; node; node = node.parent)
      if (node.type === 'rule' && node.selector.includes('[data-color-scheme')) return;
    found.push(`${decl.source.start.line}: ${decl.toString()}`);
  });
  return found;
}

describe('light-dark() scope', () => {
  it('flags a light-dark() declaration outside a [data-color-scheme] rule', () => {
    assert.deepEqual(unscopedLightDark(`.a { color: light-dark(#000, #fff); }
:root:where([data-color-scheme="dark"]) .a { color: light-dark(#000, #fff); }
@layer x { :where(:root[data-color-scheme="auto"]) .b { color: light-dark(#000, #fff); } }`),
    ['1: color: light-dark(#000, #fff)']);
  });

  const assertScoped = (roots) => {
    for (const root of roots) assert.ok(cssFiles(root).length > 0, `no stylesheet under ${root}`);
    const offenders = roots.flatMap(cssFiles).flatMap(file => unscopedLightDark(fs.readFileSync(file, 'utf8'))
      .map(hit => `${path.relative(path.dirname(ZK_ROOT), file)}:${hit}`));
    assert.deepEqual(offenders, []);
  };

  it('every CE stylesheet keeps light-dark() under a [data-color-scheme] rule', () => assertScoped([CE_ROOT]));

  it('every EE stylesheet keeps light-dark() under a [data-color-scheme] rule', (t) => {
    if (!fs.existsSync(ZKCML_ROOT)) return t.skip(`no zkcml checkout at ${ZKCML_ROOT}`);
    // A zkcml checkout on another branch has no dark rules, so a pass would have checked nothing.
    for (const root of EE_ROOTS) assert.ok(cssFiles(root).length > 0, `no stylesheet under ${root}`);
    if (!EE_ROOTS.flatMap(cssFiles).some(file => fs.readFileSync(file, 'utf8').includes('light-dark(')))
      return t.skip(`no light-dark() in the stylesheets under ${ZKCML_ROOT}; point ZKCML_ROOT at a checkout with the dark rules`);
    assertScoped(EE_ROOTS);
  });
});
