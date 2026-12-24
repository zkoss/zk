import type { Locator, Page } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';

export type Rgba = [number, number, number, number];

// A computed relative colour may serialise as oklch(), so a canvas converts it to 8-bit sRGB.
export async function readTokens(page: Page, tokens: string[]): Promise<Record<string, Rgba>> {
  return page.evaluate((names) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const out: Record<string, Rgba> = {};
    for (const name of names) {
      const probe = document.createElement('div');
      probe.style.backgroundColor = `var(${name})`;
      document.body.appendChild(probe);
      const css = getComputedStyle(probe).backgroundColor;
      probe.remove();
      ctx.clearRect(0, 0, 1, 1);
      ctx.fillStyle = css;
      ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      out[name] = [d[0], d[1], d[2], d[3] / 255];
    }
    return out;
  }, tokens);
}

export async function cssToRgba(page: Page, css: string): Promise<Rgba> {
  return page.evaluate((value) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = value; ctx.fillRect(0, 0, 1, 1);
    const d = ctx.getImageData(0, 0, 1, 1).data;
    return [d[0], d[1], d[2], d[3] / 255] as Rgba;
  }, css);
}

export async function readElementColors(target: Locator): Promise<{ bg: Rgba; fg: Rgba }> {
  return target.evaluate((el) => {
    const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
    const rgba = (css: string): Rgba => {
      ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
      const d = ctx.getImageData(0, 0, 1, 1).data;
      return [d[0], d[1], d[2], d[3] / 255];
    };
    let bg: Rgba = [255, 255, 255, 1];
    for (let e: Element | null = el; e; e = e.parentElement) {
      const c = rgba(getComputedStyle(e).backgroundColor);
      if (c[3] > 0.5) { bg = c; break; }
    }
    return { bg, fg: rgba(getComputedStyle(el).color) };
  });
}

// What PageRenderer.outThemeStyle renders for a hex org.zkoss.theme.marble.brand, after the theme stylesheets.
export const hexSeedStyle = (seed: string) => `:root{--zk-color-primary:${seed}}`
  + `:root:where([data-color-scheme=dark],[data-color-scheme=auto]){--zk-color-primary:light-dark(${seed},`
  + `oklch(from ${seed} 0.83 min(0.09, c) h))}`;

export function over(fg: Rgba, bg: Rgba): Rgba {
  const a = fg[3];
  return [fg[0] * a + bg[0] * (1 - a), fg[1] * a + bg[1] * (1 - a), fg[2] * a + bg[2] * (1 - a), 1];
}

export function luminance([r, g, b]: Rgba): number {
  const lin = (c: number) => { const s = c / 255; return s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4; };
  return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
}

export function contrast(fg: Rgba, bg: Rgba): number {
  const a = luminance(over(fg, bg)), b = luminance(bg);
  return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
}

export function oklabL([r, g, b]: Rgba): number {
  const lin = (c: number) => { const s = c / 255; return s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4; };
  const [R, G, B] = [lin(r), lin(g), lin(b)];
  const l = Math.cbrt(0.4122214708 * R + 0.5363020237 * G + 0.0514459929 * B);
  const m = Math.cbrt(0.2119034982 * R + 0.6806995451 * G + 0.1073969566 * B);
  const s = Math.cbrt(0.0883024619 * R + 0.2817188376 * G + 0.6299787005 * B);
  return 0.2104542553 * l + 0.793617931 * m - 0.0040720468 * s;
}

export async function setScheme(page: Page, scheme: string | null): Promise<void> {
  // Read the settled colours, not the start of a background-color transition.
  await page.addStyleTag({ content: '*,*::before,*::after{transition:none !important}' });
  await page.evaluate((s) => {
    if (s === null) document.documentElement.removeAttribute('data-color-scheme');
    else document.documentElement.setAttribute('data-color-scheme', s);
  }, scheme);
  await page.evaluate(() => new Promise<void>(r => requestAnimationFrame(() => requestAnimationFrame(() => r()))));
}

export const DARK = (c: Rgba) => oklabL(c) < 0.3;
export const LIGHT = (c: Rgba) => oklabL(c) > 0.95;

export type ResidualScan = { docBg: string; docL: number; hits: { sel: string; bg: string; area: number; pageOwned: boolean }[] };

// Alpha includes the element's and its ancestors' opacity: a fill under opacity 0.38 is a translucent layer, not a light surface.
export function scanResidual(threshold: number): ResidualScan {
  const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
  const lin = (c: number) => { const s = c / 255; return s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4; };
  const rgba = (css: string) => {
    ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = '#000'; ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
    return Array.from(ctx.getImageData(0, 0, 1, 1).data);
  };
  const L = (css: string, opacity = 1) => {
    const d = rgba(css);
    if (d[3] * opacity < 128) return -1;
    const [R, G, B] = [lin(d[0]), lin(d[1]), lin(d[2])];
    const l = Math.cbrt(0.4122214708 * R + 0.5363020237 * G + 0.0514459929 * B);
    const m = Math.cbrt(0.2119034982 * R + 0.6806995451 * G + 0.1073969566 * B);
    const s = Math.cbrt(0.0883024619 * R + 0.2817188376 * G + 0.6299787005 * B);
    return 0.2104542553 * l + 0.793617931 * m - 0.0040720468 * s;
  };
  const opacity = (el: Element) => {
    let o = 1;
    for (let e: Element | null = el; e; e = e.parentElement) o *= parseFloat(getComputedStyle(e).opacity);
    return o;
  };
  // Page-owned: a style attribute up the tree sets this colour as a background (or --zk-*-bg), or forces color-scheme light.
  const probe = document.createElement('div');
  const pageOwned = (el: Element, bg: string) => {
    const own = rgba(bg).join();
    for (let e: Element | null = el; e && e !== document.body; e = e.parentElement) {
      const style = (e as HTMLElement).style;
      if (!style?.length) continue;
      if (style.colorScheme === 'light') return true;
      const declared = [style.getPropertyValue('background-color'), style.getPropertyValue('background'),
        ...Array.from(style).filter(p => /^--zk-[\w-]*-bg$/.test(p)).map(p => style.getPropertyValue(p))];
      for (const value of declared.filter(Boolean)) {
        probe.style.cssText = '';
        probe.style.background = value;
        if (!probe.style.background) probe.style.backgroundColor = value;
        document.body.appendChild(probe);
        const resolved = getComputedStyle(probe).backgroundColor;
        probe.remove();
        if (rgba(resolved).join() === own) return true;
      }
    }
    return false;
  };
  const docBg = [document.documentElement, document.body]
    .map(e => getComputedStyle(e).backgroundColor).find(c => L(c) >= 0) ?? 'transparent';
  const hits: ResidualScan['hits'] = [];
  for (const el of Array.from(document.querySelectorAll<HTMLElement>('body *'))) {
    const cs = getComputedStyle(el);
    if (cs.visibility === 'hidden' || cs.display === 'none') continue;
    if (L(cs.backgroundColor) <= threshold || L(cs.backgroundColor, opacity(el)) <= threshold) continue;
    const r = el.getBoundingClientRect();
    if (r.width * r.height < 1) continue;
    const cls = typeof el.className === 'string' ? el.className.trim().split(/\s+/).filter(Boolean) : [];
    hits.push({ sel: el.tagName.toLowerCase() + cls.map(c => `.${c}`).join(''), bg: cs.backgroundColor,
      area: Math.round(r.width * r.height), pageOwned: pageOwned(el, cs.backgroundColor) });
  }
  return { docBg, docL: L(docBg), hits };
}

export type TextHit = { sel: string; text: string; ratio: number; min: number; fg: string; bg: string;
  disabled: boolean; inline: boolean };
export type ScanResult = { texts: (TextHit | null)[]; skipped: number[]; borders: ({ sel: string; ratio: number } | null)[] };

// Runs in the page. Elements are numbered in document order so the light and dark scans line up.
export function scanContrast(): ScanResult {
  const ctx = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!;
  const rgba = (css: string): number[] => {
    ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = '#000'; ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
    const d = ctx.getImageData(0, 0, 1, 1).data;
    return [d[0], d[1], d[2], d[3] / 255];
  };
  const over = (f: number[], b: number[]) => [0, 1, 2].map(i => f[i] * f[3] + b[i] * (1 - f[3])).concat(1);
  const lin = (c: number) => { const s = c / 255; return s <= 0.04045 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4; };
  const lum = (c: number[]) => 0.2126 * lin(c[0]) + 0.7152 * lin(c[1]) + 0.0722 * lin(c[2]);
  const ratio = (a: number[], b: number[]) => {
    const x = lum(a), y = lum(b);
    return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
  };
  const hex = (c: number[]) => '#' + c.slice(0, 3).map(v => Math.round(v).toString(16).padStart(2, '0')).join('');
  const canvasBg = (() => {
    const probe = document.createElement('div');
    probe.style.backgroundColor = 'Canvas';
    document.body.appendChild(probe);
    const c = rgba(getComputedStyle(probe).backgroundColor);
    probe.remove();
    return c;
  })();
  // The composited background behind el, and the opacity of the layers above it; null over an image or gradient.
  const backdrop = (el: Element): { bg: number[]; opacity: number; inline: boolean } | null => {
    const layers: number[][] = [];
    let opacity = 1, inline = false;
    for (let e: Element | null = el; e; e = e.parentElement) {
      const cs = getComputedStyle(e);
      if (/color|background/.test(e.getAttribute('style') ?? '')) inline = true;
      if (cs.backgroundImage !== 'none' || /^(IMG|CANVAS|VIDEO|SVG|IFRAME)$/i.test(e.tagName)) return null;
      const c = rgba(cs.backgroundColor);
      if (c[3] > 0) layers.push(c);
      if (c[3] >= 1) break;
      opacity *= parseFloat(cs.opacity);
    }
    let bg = canvasBg;
    for (let i = layers.length - 1; i >= 0; i--) bg = over(layers[i], bg);
    return { bg, opacity, inline };
  };
  const visible = (el: Element) => {
    const cs = getComputedStyle(el);
    if (cs.visibility !== 'visible' || cs.display === 'none') return false;
    const r = el.getBoundingClientRect();
    return r.width > 1 && r.height > 1 && (el as HTMLElement).checkVisibility?.({ opacityProperty: true }) !== false;
  };
  const label = (el: Element) => {
    const cls = typeof el.className === 'string' ? el.className.trim().split(/\s+/).filter(Boolean).slice(0, 2) : [];
    const p = el.parentElement;
    const pc = p && typeof p.className === 'string' ? p.className.trim().split(/\s+/)[0] : '';
    return (pc ? `.${pc} > ` : '') + el.tagName.toLowerCase() + cls.map(c => `.${c}`).join('');
  };
  const isDisabled = (el: Element) => !!el.closest('[disabled], [aria-disabled="true"]')
    || (() => { for (let e: Element | null = el; e; e = e.parentElement) {
      if (typeof e.className === 'string' && /\bz-[\w-]*disabled\b/.test(e.className)) return true;
    } return false; })();

  const w = window as unknown as { __zkScan?: Element[]; __zkFields?: Element[] };
  if (!w.__zkScan) {
    w.__zkScan = Array.from(document.querySelectorAll('body *')).filter(el =>
      !/^(SCRIPT|STYLE|NOSCRIPT|OPTION|TEMPLATE)$/.test(el.tagName)
      && Array.from(el.childNodes).some(n => n.nodeType === 3 && n.textContent!.trim()));
    w.__zkFields = Array.from(document.querySelectorAll(
      'input:not([type=hidden]), select, textarea, .z-checkbox-mold, .z-radio-mold'));
  }
  const skipped: number[] = [];
  const texts = w.__zkScan.map((el, i) => {
    if (!visible(el)) return null;
    const cs = getComputedStyle(el);
    const fg = rgba(cs.color);
    if (fg[3] === 0) return null;
    const back = backdrop(el);
    if (!back) { skipped.push(i); return null; }
    const shown = over([fg[0], fg[1], fg[2], fg[3] * back.opacity], back.bg);
    const size = parseFloat(cs.fontSize), bold = parseInt(cs.fontWeight, 10) >= 700;
    const text = Array.from(el.childNodes).filter(n => n.nodeType === 3).map(n => n.textContent).join('').trim();
    return { sel: label(el), text: text.slice(0, 40), ratio: Math.round(ratio(shown, back.bg) * 100) / 100,
      min: size >= 24 || (bold && size >= 18.66) ? 3 : 4.5, fg: hex(shown), bg: hex(back.bg),
      disabled: isDisabled(el), inline: back.inline };
  });
  // A fixed field wholly outside the viewport (Jcrop's key manager sits at left: -120px) is never seen at any scroll.
  const offScreen = (el: Element) => {
    const r = el.getBoundingClientRect();
    return getComputedStyle(el).position === 'fixed'
      && (r.right <= 0 || r.bottom <= 0 || r.left >= innerWidth || r.top >= innerHeight);
  };
  const borders = w.__zkFields!.map(el => {
    if (!visible(el) || isDisabled(el) || offScreen(el)) return null;
    for (let e: Element | null = el, k = 0; e && k < 3; e = e.parentElement, k++) {
      const cs = getComputedStyle(e);
      const side = (['Top', 'Right', 'Bottom', 'Left'] as const)
        .find(s => parseFloat(cs[`border${s}Width`]) > 0 && rgba(cs[`border${s}Color`])[3] > 0);
      if (!side) continue;
      const back = e.parentElement ? backdrop(e.parentElement) : null;
      if (!back) return null;
      return { sel: label(e), ratio: Math.round(ratio(over(rgba(cs[`border${side}Color`]), back.bg), back.bg) * 100) / 100 };
    }
    return null;
  });
  return { texts, skipped, borders };
}

export type Allowed = { page: string; sel: string; text?: string; reason: string };
export const readAllowed = (file: string): Allowed[] =>
  JSON.parse(fs.readFileSync(path.resolve(__dirname, '../../../doc', file), 'utf8'));
export const isAllowed = (list: Allowed[], comp: string, sel: string, text?: string) =>
  list.find(a => a.page === comp && sel.includes(a.sel) && (a.text === undefined || a.text === text));

export function darkOnlyFailures(light: ScanResult, dark: ScanResult): TextHit[] {
  const fails = (h: TextHit | null): h is TextHit => !!h && h.ratio < h.min;
  return dark.texts.filter((h, i): h is TextHit => fails(h) && !h.disabled && !h.inline && !fails(light.texts[i]));
}
