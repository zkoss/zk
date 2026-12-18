/* domopera.ts

	Purpose:

	Description:

	History:
		Mon Jun 15 10:44:24     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
Object.assign<zk.JQZK, Partial<zk.JQZK>>(zjq.prototype, {
	/**
	 * Calculates the cumulative scroll offset of the first matched element, as
	 * {@link JQZK.scrollOffset} does, except that only `body` and `div` ancestors are
	 * counted (no `div` is counted if the element is an `img` or a `tr`), to work around
	 * an Opera bug.
	 * @returns the cumulative scroll offset `[left, top]`
	 */
	scrollOffset(): zk.Offset {
		//Fix opera bug (see the page function)
		// If tag is "img" or "tr", the "div" element's scrollTop should be ignored.
		// Because the offsetTop of element "img" or "tr" is excluded its scrollTop.
		var node = this.jq![0],
			normaltag = !jq.nodeName(node, 'tr', 'img'),
			t = 0, l = 0,
			// eslint-disable-next-line zk/noNull
			el: HTMLElement | null = node;
		do {
			var tag = jq.nodeName(el as Node);
			if (tag == 'body' || (normaltag && tag == 'div')) {
				t += el?.scrollTop || 0;
				l += el?.scrollLeft || 0;
			}
			el = el.parentElement;
		} while (el);
		return [l, t];
	}
});

Object.assign(zjq, {
	/** @internal */
	_cleanVisi(n: HTMLElement): void {
		n.style.visibility = n.getElementsByTagName('input').length ? 'visible' : 'inherit';
		// visible will cause elements that shall be cropped become visible, but we need do it if it has INPUT
	},
	/** @internal */
	_fixCSS(el: HTMLElement): void {
		var old = el.style.display,
			top = el.scrollTop,
			lft = el.scrollLeft;
		el.style.display = 'none'; //force redraw
		if (el.offsetWidth) {
			//force recalc
		}
		el.style.display = old;
		el.scrollTop = top;
		el.scrollLeft = lft;
	}
});