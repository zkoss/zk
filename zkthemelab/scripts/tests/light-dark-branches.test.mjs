// What a dark rule gives a custom property in light (the light-dark() light branch, else the whole value) must equal its light declaration.
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { describe, it } from 'node:test';
import postcss from 'postcss';
import { ZKTHEMELAB_DIR } from './helpers.mjs';

const TOKENS_DIR = path.resolve(ZKTHEMELAB_DIR, '../zul/src/main/resources/web/zul/css/tokens');
const FILES = ['_colors.css', '_component-theme.css', '_elevation.css'];

function lightBranch(value) {
  const start = value.indexOf('light-dark(');
  if (start < 0) return value;
  let depth = 0, comma = -1, i = start + 'light-dark'.length;
  for (; i < value.length; i++) {
    if (value[i] === '(') depth++;
    else if (value[i] === ')' && --depth === 0) break;
    else if (value[i] === ',' && depth === 1 && comma < 0) comma = i;
  }
  return value.slice(0, start) + value.slice(start + 'light-dark('.length, comma) + lightBranch(value.slice(i + 1));
}

const normalize = value => value.replace(/\s+/g, '').toLowerCase();

function compareBranches(sheets) {
  const light = new Map(); // `selector property` -> value
  const dark = [];
  for (const [file, css] of sheets) {
    postcss.parse(css).walkRules((rule) => {
      if (rule.selector === ':root' || /^:root\[data-brand="[\w-]+"\]$/.test(rule.selector))
        rule.each((decl) => { if (decl.type === 'decl') light.set(`${rule.selector} ${decl.prop}`, decl.value); });
      else if (rule.selector.includes('[data-color-scheme'))
        rule.each((decl) => { if (decl.type === 'decl' && decl.prop.startsWith('--')) dark.push({ file, rule, decl }); });
    });
  }
  const mismatches = dark.flatMap(({ file, rule, decl }) => {
    // --zk-paper-bg is --zk-color-surface in its own light branch, so the card's surface is unchanged in light.
    if (decl.prop === '--zk-color-surface' && rule.selector.endsWith(':where(.z-paper)')) return [];
    const brand = rule.selector.match(/\[data-brand="[\w-]+"\]/)?.[0];
    const expected = (brand && light.get(`:root${brand} ${decl.prop}`)) ?? light.get(`:root ${decl.prop}`);
    const actual = lightBranch(decl.value);
    if (expected !== undefined && normalize(actual) === normalize(expected)) return [];
    return [`${file}:${decl.source.start.line} ${decl.prop}: light branch ${actual}, light rule ${expected}`];
  });
  return { compared: dark.length, mismatches };
}

describe('light-dark() light branch', () => {
  it('flags a light branch that differs from the light declaration', () => {
    const css = `:root { --a: #000; --b: 1px var(--x); } :root[data-brand="copper"] { --a: #111; }
:root:where([data-color-scheme="dark"]) { --a: light-dark(#000, #fff); --b: 1px light-dark(var(--y), red); }
:root[data-brand="copper"]:where([data-color-scheme="dark"]) { --a: light-dark(#000, #fff); }
:root:where([data-color-scheme="dark"]) { --a: var(--z); --b: 1px var(--x); }`;
    assert.deepEqual(compareBranches([['x.css', css]]), { compared: 5, mismatches: [
      'x.css:2 --b: light branch 1px var(--y), light rule 1px var(--x)',
      'x.css:3 --a: light branch #000, light rule #111',
      'x.css:4 --a: light branch var(--z), light rule #000',
    ] });
  });

  it('every dark token keeps its light declaration in the light branch', () => {
    const { compared, mismatches } = compareBranches(
      FILES.map(file => [file, fs.readFileSync(path.join(TOKENS_DIR, file), 'utf8')]));
    assert.ok(compared > 0, `no custom property under a [data-color-scheme] rule in ${TOKENS_DIR}`);
    assert.deepEqual(mismatches, []);
  });
});
