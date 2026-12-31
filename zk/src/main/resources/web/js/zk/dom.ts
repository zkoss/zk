/* dom.ts

	Purpose:
		Enhance jQuery
	Description:

	History:
		Fri Jun 12 10:44:53 2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The options of the slide animations, such as {@link zjq.slideDown}
 * (see {@link zk.eff.Effect} too).
 */
export interface SlideOptions {
	/**
	 * The anchor position: `t` (top), `b` (bottom), `l` (left) or `r` (right).
	 * @defaultValue `t`
	 */
	anchor?: string;
	/**
	 * The name of the easing effect (a plugin might be required). jQuery has
	 * two built-in ones: `linear` and `swing`.
	 * @defaultValue jQuery's default easing
	 */
	easing?: string;
	/**
	 * The duration of the animation in milliseconds. The attribute
	 * `data-animationspeed` of the main node of the widget that owns the element, or of
	 * the closest ancestor that has it, overrides it.
	 * @defaultValue 250 for the slide down and up, and 350 for the slide in and out
	 */
	duration?: number;
	/**
	 * The function to invoke before the animation starts. `this` is the widget
	 * and the argument is the object returned by `zk(el)`.
	 */
	beforeAnima?(self: zk.JQZK): void;
	/**
	 * The function to invoke after the animation. `this` is the widget and the argument
	 * is the animated element. It is called after the element is restored.
	 */
	afterAnima?(node: HTMLElement): void; // zul/inp/ComboWidget
}

/**
 * The position and size of an element, in pixels.
 */
export interface Dimension {
	/** The width. */
	width: number;
	/** The height. */
	height: number;
	/** The X coordinate of the left edge. */
	left: number;
	/** The Y coordinate of the top edge. */
	top: number;
}

/**
 * The options of {@link JQZK.position}.
 */
export interface PositionOptions {
	/**
	 * Whether to allow the element to go out of the visible area of the browser window.
	 * If false or omitted, the position is adjusted to keep the element visible.
	 * @defaultValue `false`
	 */
	overflow?: boolean;
	/**
	 * Whether to dodge the reference element, i.e., not to cover the anchor
	 * (such as the input the popup belongs to) when the element would overlap it.
	 * @defaultValue `false`
	 */
	dodgeRef?: boolean;
}

/**
 * The options of {@link JQZK.redoCSS}.
 */
export interface RedoCSSOptions {
	/**
	 * If true, {@link JQZK.redoCSS} does nothing.
	 */
	fixFontIcon: boolean;
	/** A selector. Not used by {@link JQZK.redoCSS}. */
	selector: string;
}

var _txtStyles = [ //refer to http://www.w3schools.com/css/css_text.asp
		'font-family', 'font-size', 'font-weight', 'font-style',
		'letter-spacing', 'line-height', 'text-align', 'text-decoration',
		'text-indent', 'text-shadow', 'text-transform', 'text-overflow',
		'direction', 'word-spacing', 'white-space'],
	_txtFontStyles = ['font-style', 'font-variant', 'font-weight', 'font-size', 'font-family'],
	_txtStyles2 = ['color', 'background-color', 'background'],
	_zsyncs: ZSyncObject[] = [],
	_pendzsync = 0,
	_vpId = 0, //id for virtual parent's reference node
	_sbwDiv: undefined | HTMLDivElement & {_value?: number}; //scrollbarWidth

function _overflowElement(self: JQZK, recursive): [HTMLElement, HTMLElement][] {
	// eslint-disable-next-line zk/noNull
	var el: Node | undefined | null = self.jq[0],
		te, le, oels: [HTMLElement, HTMLElement][] = [];
	do {
		if (!te) {
			if (el == DocRoot() || (el as HTMLElement).style.overflow == 'auto' || (el as HTMLElement).style.overflowY == 'auto' || jq(el).css('overflow-y') == 'auto')
				te = el;
		}
		if (!le) {
			if (el == DocRoot() || (el as HTMLElement).style.overflow == 'auto' || (el as HTMLElement).style.overflowX == 'auto' || jq(el).css('overflow-x') == 'auto')
				le = el;
		}
		if (te && le) {
			oels.push([le as HTMLElement, te as HTMLElement]);
			if (!recursive)
				break;
			te = le = undefined;
		}
		el = el.parentNode;
	} while (el && (el != document));

	return oels;
}

// Derived from Position.offsetParent of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
function _ofsParent(el: HTMLElement): HTMLElement {
	if (el.offsetParent) return el.offsetParent as HTMLElement;
	if (el == document.body) return el;

	// eslint-disable-next-line zk/noNull
	let curr: HTMLElement | null = el;
	while ((curr = curr.parentElement) && curr != document.body)
		if (curr.style && jq(curr).css('position') != 'static') //in IE, style might not be available
			return curr;

	return document.body;
}
function _zsync(org: zk.Object): void {
	if (--_pendzsync <= 0)
		for (var j = _zsyncs.length; j--;)
			_zsyncs[j].zsync(org);
}
function _focus(n: HTMLElement): void {
	zk.afterAnimate(function () {
		try {
			n.focus();
			var w = zk.Widget.$(n);
			if (w) zk.currentFocus = w;

			zjq.fixInput(n);
		} catch (e) {
			zk.debugLog((e as Error).message ?? e);
		}
	}, -1); //FF cannot change focus to a DOM element being animated
}
function _select(n: HTMLInputElement | HTMLTextAreaElement): void {
	try {
		n.select();
	} catch (e) {
		zk.debugLog((e as Error).message ?? e);
	}
}

// ZK-851, ZK-1324, ZK-1955, ZK-6417: Firefox and Safari fire no blur when the focused node is moved
function _blurInside(el: HTMLElement): void {
	const focused = document.activeElement;
	if (focused && el.contains(focused)) (focused as HTMLElement).blur();
}

function _submit(this: HTMLElement): void {
	if (this instanceof HTMLFormElement) {
		if (this.requestSubmit) {
			this.requestSubmit();
		} else {
			jq.Event.fire(this, 'submit');
			this.submit();
		}
	}
}

function _dissel(this: HTMLElement): void {
	var $this = jq(this);
	$this.css('user-select', 'none');
}
function _ensel(this: HTMLElement): void {
	var $this = jq(this);
	$this.css('user-select', '');
}

type ScrollIntoViewInfo = { oft: zk.Offset; h: number; w: number; el: HTMLElement } | undefined;
// eslint-disable-next-line zk/noNull
function _scrlIntoView(outer: HTMLElement | null, inner: HTMLElement | null, info: ScrollIntoViewInfo | undefined, excludeHorizontal: boolean): ScrollIntoViewInfo {
	if (outer && inner) {
		var ooft = zk(outer).revisedOffset(),
			ioft = info ? info.oft : zk(inner).revisedOffset(),
			top = ioft[1] - ooft[1]
				+ (outer == DocRoot() ? 0 : outer.scrollTop),
			left = ioft[0] - ooft[0]
				+ (outer == DocRoot() ? 0 : outer.scrollLeft),
			ih = info ? info.h : inner.offsetHeight,
			iw = info ? info.w : inner.offsetWidth,
			right = left + iw,
			bottom = top + ih,
			updated;
		//for fix the listbox(livedate) keydown select always at top
		if (/*outer.clientHeight < inner.offsetHeight || */ outer.scrollTop > top) {
			outer.scrollTop = top;
			updated = true;
		} else if (bottom > outer.clientHeight + outer.scrollTop) {
			outer.scrollTop = !info ? bottom : bottom - (outer.clientHeight + (inner.parentNode == outer ? 0 : outer.scrollTop));
			updated = true;
		}

		// ZK-1924:	scrollIntoView can also adjust horizontal scroll position.
		// ZK-2193: scrollIntoView support exclude horizontal
		if (!excludeHorizontal)
			if (outer.scrollLeft > left) {
				outer.scrollLeft = left;
				updated = true;
			} else if (right > outer.clientWidth + outer.scrollLeft) {
				outer.scrollLeft = !info ? right : right - (outer.clientWidth + (inner.parentNode == outer ? 0 : outer.scrollLeft));
				updated = true;
			}

		if (updated || !info) {
			if (!info)
				info = {
					oft: ioft,
					h: inner.offsetHeight,
					w: inner.offsetWidth,
					el: inner
				};
			else info.oft = zk(info.el).revisedOffset();
		}

		return info;
	}
	return undefined;
}


// Derived from Position.cumulativeOffset of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
function _cmOffset(el: HTMLElement): zk.Offset {
	var t = 0, l = 0, operaBug;
	//Fix gecko difference, the offset of gecko excludes its border-width when its CSS position is relative or absolute
	if (zk.gecko) {
		var p = el.parentElement;
		while (p && p != document.body) {
			var $p = jq(p),
				style = $p.css('position');
			if (style == 'relative' || style == 'absolute') {
				t += zk.parseInt($p.css('border-top-width'));
				l += zk.parseInt($p.css('border-left-width'));
			}
			p = p.offsetParent as HTMLElement;
		}
	}

	do {
		//Bug 1577880: fix originated from http://dev.rubyonrails.org/ticket/4843
		var $el = jq(el);
		if ($el.css('position') == 'fixed') {
			t += jq.innerY() + el.offsetTop;
			l += jq.innerX() + el.offsetLeft;
			break;
		} else {
			//Fix opera bug. If the parent of "input" or "span" is "div"
			// and the scrollTop of "div" is more than 0, the offsetTop of "input" or "span" always is wrong.
			if (zk.opera) {
				if (operaBug && jq.nodeName(el, 'div') && el.scrollTop != 0)
					t += el.scrollTop || 0;
				operaBug = jq.nodeName(el, 'span', 'input');
			}
			t += el.offsetTop || 0;
			l += el.offsetLeft || 0;
			//Bug 1721158: In FF, el.offsetParent is null in this case
			el = zk.gecko && el != document.body ?
				_ofsParent(el) : el.offsetParent as HTMLElement;
		}
	} while (el);
	return [l, t];
}
// Where `el` is laid out on the page: unlike cmOffset(), it follows the scroll of the containers;
// unlike revisedOffset(), it leaves out the CSS transform of `el`, which e.g. centers the slider's tip
function _pageOffset(el: HTMLElement): zk.Offset {
	var ofs = zk(el).cmOffset(),
		parent = el.offsetParent;
	if (!parent) return ofs; // fixed

	if (parent != document.body) {
		ofs = zk(parent).revisedOffset();
		ofs[0] += parent.clientLeft - parent.scrollLeft + el.offsetLeft;
		ofs[1] += parent.clientTop - parent.scrollTop + el.offsetTop;
	}
	if (jq(el).css('position') != 'absolute') {
		for (var p = el.parentElement; p && p != parent; p = p.parentElement) {
			ofs[0] -= p.scrollLeft;
			ofs[1] -= p.scrollTop;
		}
	}
	return ofs;
}
// Derived from Position.positionedOffset of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
function _posOffset(el: HTMLElement): zk.Offset {
	if (zk.webkit && el instanceof HTMLTableRowElement && el.cells.length)
		el = el.cells[0];

	var t = 0, l = 0;
	do {
		t += el.offsetTop || 0;
		l += el.offsetLeft || 0;
		//Bug 1721158: In FF, el.offsetParent is null in this case
		el = zk.gecko && el != document.body ?
			_ofsParent(el) : el.offsetParent as HTMLElement;
		if (el) {
			if (jq.nodeName(el, 'body')) break;
			var p = jq(el).css('position');
			if (p == 'relative' || p == 'absolute') break;
		}
	} while (el);
	return [l, t];
}
function _addOfsToDim($this: JQZK, dim: Partial<zk.Dimension>, revised?: boolean): zk.Dimension {
	if (revised) {
		var ofs = $this.revisedOffset();
		dim.left = ofs[0];
		dim.top = ofs[1];
	} else {
		dim.left = $this.offsetLeft();
		dim.top = $this.offsetTop();
	}
	return dim as zk.Dimension;
}

var _rdcss: HTMLElement[] = [];
function _redoCSS0(): void {
	if (_rdcss.length) {
		for (var el: HTMLElement | undefined; el = _rdcss.pop();)
			try {
				zjq._fixCSS(el);
			} catch (e) {
				zk.debugLog((e as Error).message ?? e);
			}

		// just in case
		setTimeout(_redoCSS0);
	}
}

// since ZK 7.0.0
var isHTML5DocType = (function () {
	var html5;
	return function (): boolean {
		if (html5 === undefined) {
			// eslint-disable-next-line zk/noNull
			if (document.doctype === null) return false;

			var node = document.doctype,
				doctype_string = '<!DOCTYPE ' + node.name
					+ (node.publicId ? ' PUBLIC"' + node.publicId + '"' : '')
					+ (!node.publicId && node.systemId ? ' SYSTEM' : '')
					+ (node.systemId ? ' "' + node.systemId + '"' : '') + '>';

			html5 = doctype_string === '<!DOCTYPE html>';
		}
		return !!html5;
	};
})();

// cache
let _txtStylesCamel: string[] = [],
	// eslint-disable-next-line zk/noNull
	_txtSizDiv: HTMLElement | null,
	_defaultStyle = 'left:-1000px;top:-1000px;position:absolute;visibility:hidden;border:none;display:none;',
	_cache: Record<string, zk.Offset | undefined> = {};

// refix ZK-2371
var DocRoot = (function () {
	var docRoot: undefined | HTMLElement,
		// document.body may not be initiated.
		initDocRoot = function (): HTMLElement {
			return docRoot = document.documentElement;
		};
	return function (): HTMLElement {
		return docRoot || initDocRoot();
	};
})();

/**
 * @import zk.Widget
 * Represents the object returned by the `zk` function, or by `jq(...).zk`.
 * For example, `zk('#id')`. It adds ZK's DOM utilities to the jQuery object
 * wrapped in {@link JQZK.jq}; most methods work on the first matched element.
 *
 * Other extensions:
 * - {@link JQZK.jq}: the object returned by `jq(...)`, the original jQuery API.
 * - `jq` static utilities, such as `jq.innerX()`.
 * - `jq.Event`: the event object passed to an event listener.
 */
export class JQZK {
	/**
	 * The jQuery object wrapped by this object, i.e., the object returned by `jq(...)`.
	 */
	declare jq: JQuery;
	/**
	 * @param jq - the jQuery object to wrap
	 */
	constructor(jq: JQuery) { //ZK extension
		this.jq = jq;
	}
	/**
	 * Cleans, i.e., resets, the visibility (the CSS style) of the matched elements
	 * by setting it to `inherit`.
	 * @returns the jQuery object of the matched elements
	 */
	cleanVisibility(): JQuery {
		return this.jq.each(function (this: HTMLElement) {
			zjq._cleanVisi(this);
		});
	}
	/**
	 * Tests whether the first matched element is visible.
	 * @param strict - whether the visibility property must not be hidden (or collapse),
	 * too.
	 * If false, only the style.display property is tested.
	 * If true, both the style.display and style.visibility properties are tested.
	 * @returns whether the first matched element is visible. It is falsy if no element is
	 * matched, and `true` if the element has no style object (such as a non-HTMLElement).
	 */
	isVisible(strict?: boolean): boolean {
		var n = this.jq[0];
		return n && (!n.style || (n.style.display != 'none' && (!strict || jq.inArray(n.style.visibility, ['hidden', 'collapse']) == -1)));
	}
	/**
	 * Tests whether the first matched element is really visible.
	 * By real visible we mean the element and all its ancestors are visible.
	 * @param strict - whether the visibility property must not be hidden, too.
	 * If false, only the style.display property is tested.
	 * If true, both the style.display and style.visibility properties are tested.
	 * @returns whether the first matched element is really visible. It is falsy if no
	 * element is matched.
	 */
	isRealVisible(strict?: boolean): boolean {
		// eslint-disable-next-line zk/noNull
		var n: HTMLElement | null = this.jq[0];
		return n && this.isVisible(strict) && (n.offsetWidth > 0 || n.offsetHeight > 0
			|| (!n.firstChild
				&& (!(n = n.parentElement) || n == document.body || zk(n).isRealVisible(strict))));
		//Bug 3141549: look up parent if !firstChild (no check if firstChild for better performance)
	}

	/**
	 * Scrolls the browser window to make the first matched element appear at the
	 * top-left corner of the window.
	 *
	 * Notice that it scrolls only the browser window. If the element is obscured by
	 * another element, it is still not visible. To really make it visible, use
	 * {@link scrollIntoView} instead.
	 * @returns this object
	 */
	scrollTo(): this {
		if (this.jq.length) {
			var pos = this.cmOffset();
			scrollTo(pos[0], pos[1]);
		}
		return this;
	}
	/**
	 * Causes the first matched element to scroll into view. If an animation is taking
	 * place, it is done after the animation (see {@link zk.afterAnimate}).
	 * @param parent - scrolls the first matched element into the parent's view,
	 * if any. Otherwise, `document.documentElement` is assumed. Nothing is scrolled if
	 * the element is already in view.
	 * @returns this object
	 */
	scrollIntoView(parent?: Element): this {
		// ZK-3330: scroll into view after animation
		zk.afterAnimate(() => {
			this._scrollIntoView(parent);
		}, -1);
		return this;
	}
	/** @internal */
	_scrollIntoView(parent?: Element | boolean): this {
		// eslint-disable-next-line zk/noNull
		var n: HTMLElement | null = this.jq[0];
		if (n) {
			var real = jq('#' + n.id + '-real')[0];
			if (real)
				n = real;

			// only scroll when the target is not into view
			// for test case B60-ZK-1202.zul
			if (!this.isScrollIntoView(true)) {
				// fix browser's scrollIntoView issue, when offsetParent has absolute position.
				// for example, B65-ZK-2296-1.zul and B60-ZK-1202.zul
				var isAbsolute = parent,
					p = n;
				if (!isAbsolute) {
					while (p) {
						if (p == document.body) break;
						if (jq(p).css('position') == 'absolute') {
							isAbsolute = true;
							break;
						}
						p = p.offsetParent as HTMLElement;
					}
				}

				// check whether the n is an instance of ItemWidget
				// for B65-ZK-2193.zul, to have better scrollIntoView's behavior
				if (!isAbsolute && zk.isLoaded('zul.sel')) {
					var w = zk.Widget.$(n);
					isAbsolute = w && w instanceof zul.sel.ItemWidget;
				}

				if (isAbsolute) {
					const parent1 = parent || document.documentElement;
					// eslint-disable-next-line zk/noNull
					for (let p: HTMLElement | null = n, c: undefined | ScrollIntoViewInfo; (p = p.parentElement) && n != parent1; n = p)
						c = _scrlIntoView(p, n, c, true);
				} else {
					// use browser's scrollIntoView() method instead of ours for F70-ZK-1924.zul
					const wgt = this.$();
					zk.delayFunction(wgt ? wgt.uuid : 'nouuid', function () {
						n!.scrollIntoView();
					}, {urgent: true});
				}
			}
		}
		return this;
	}
	/**
	 * Checks whether the element is shown in the current viewport, considering both the
	 * native and the fake scrollbars of the ancestor widgets.
	 * @param opt - whether to check if the element is partially visible in the viewport.
	 * @returns false if the element is not shown (or does not belong to a widget).
	 * @since 7.0.6
	 * @since 11.0.0 Support partial visibility check via the `opt` parameter.
	 */
	isRealScrollIntoView(opt?: boolean): boolean {
		var wgt = this.$();
		if (!wgt)
			return false;
		var desktop = wgt.desktop,
			p = wgt.parent,
			n = this.jq[0],
			bar: undefined | zul.Scrollbar,
			inView = true;

		// ZK-2069: check whether the input is shown in parents' viewport.
		while (p && p != desktop) {
			bar = p['_scrollbar'] as undefined | zul.Scrollbar;
			if (bar && (bar.hasVScroll() || bar.hasHScroll())) {
				inView = bar.isScrollIntoView(n, opt);
				if (!inView)
					return inView;
			}
			bar = undefined;
			p = p.parent;
		}
		// ZK-2069: should check native and fake scrollbar case
		return inView && this.isScrollIntoView(true, opt); // ZK-6047
	}
	/**
	 * Checks whether the element is shown in the current viewport.
	 * @param recursive - whether to check the scrollable (`overflow: auto`) ancestors
	 * one by one. If false or omitted, only the nearest one is checked.
	 * @param partial - whether to check if the element is partially visible in the viewport.
	 * @returns false if the element is not shown.
	 * @since 6.5.2
	 * @since 11.0.0 Added the `partial` parameter.
	 */
	isScrollIntoView(recursive?: boolean, partial?: boolean): boolean {// ZK-2069: can check whether the element is shown in parents' viewport.
		var vOffset = this.viewportOffset(),
			x = vOffset[0],
			y = vOffset[1],
			w = this.jq[0].offsetWidth,
			h = this.jq[0].offsetHeight,
			x1 = x + w,
			y1 = y + h,
			iw = jq.innerWidth(),
			ih = jq.innerHeight();

		// browser's viewport
		if (partial ? (x < iw && x1 > 0 && y < ih && y1 > 0) : (x >= 0 && y >= 0 && x1 <= iw && y1 <= ih)) {
			var oels = _overflowElement(this, recursive),
				inView = true;
			for (var i = 0; i < oels.length; i++) {
				// ZK-2619 : Errorbox not shown when WrongValueException is thrown on a multiline textbox
				var oel = oels[i],
					le = this.jq[0] == oel[0] ? oel[0].parentElement : oel[0],
					te = this.jq[0] == oel[1] ? oel[1].parentElement : oel[1],
					lex = le ? zk(le).viewportOffset()[0] : 0,
					tey = te ? zk(te).viewportOffset()[1] : 0,
					lew = le?.offsetWidth ?? 0,
					teh = te?.offsetHeight ?? 0;
				// scrollbar's viewport
				if (partial)
					inView = (x < lex + lew && x1 > lex && y < tey + teh && y1 > tey);
				else
					inView = (x >= lex && x1 <= lex + lew && y >= tey && y1 <= tey + teh);
				if (!inView)
					return inView;
			}
			return inView;
		}
		return false;
	}

	/**
	 * Tests whether the first matched element has a vertical scrollbar. If the
	 * element belongs to a widget with a fake scrollbar, the fake one is checked.
	 * @returns whether the first matched DOM element has the vertical scrollbar
	 * @since 5.0.8
	 */
	hasVScroll(): boolean {
		var w: zk.Widget & {_scrollbar?: zul.Scrollbar} | undefined;
		if ((w = this.$()) && w._scrollbar) {// support a fake scrollbar
			return w._scrollbar.hasVScroll();
		}
		var n: undefined | HTMLElement, scrollbarWidth = 0; //zk-3938: if zoom-in, the scrollbarWidth will be smaller than 11.
		if (n = this.jq[0]) {
			var borderWidth = Math.round(jq.css(n, 'borderLeftWidth', true))
				+ Math.round(jq.css(n, 'borderRightWidth', true));
			scrollbarWidth = n.offsetWidth - borderWidth - n.clientWidth;
		}
		return scrollbarWidth > 0;
	}
	/**
	 * Tests whether the first matched element has a horizontal scrollbar. If the
	 * element belongs to a widget with a fake scrollbar, the fake one is checked.
	 * @returns whether the first matched DOM element has the horizontal scrollbar
	 * @since 5.0.8
	 */
	hasHScroll(): boolean {
		var w: zk.Widget & {_scrollbar?: zul.Scrollbar} | undefined;
		if ((w = this.$()) && w._scrollbar) {// support a fake scrollbar
			return w._scrollbar.hasHScroll();
		}
		var n: undefined | HTMLElement, scrollbarHeight = 0; //zk-3938: if zoom-in, the scrollbarHeight will be smaller than 11.
		if (n = this.jq[0]) {
			var borderHeight = Math.round(jq.css(n, 'borderTopWidth', true))
				+ Math.round(jq.css(n, 'borderBottomWidth', true));
			scrollbarHeight = n.offsetHeight - borderHeight - n.clientHeight;
		}
		return scrollbarHeight > 0;
	}

	/**
	 * Tests if the first matched element is overlapped with the specified element.
	 * @param el - the element to check with
	 * @param tolerant - the tolerance in pixels: if specified, elements that overlap by
	 * no more than it at an edge are not taken as overlapped. An element inside the other
	 * one can still be overlapped even if it is smaller than the tolerance.
	 * @returns true if they are overlapped (false if no element is matched).
	 * @see {@link jq.isOverlapped}
	 */
	isOverlapped(el: HTMLElement, tolerant?: number): boolean {
		var n: undefined | HTMLElement;
		if (n = this.jq[0])
			return jq.isOverlapped(
				// use revisedOffset instead of cmOffset for body's scroll issue
				this.revisedOffset(), [n.offsetWidth, n.offsetHeight], zk(el).revisedOffset(),
				[el.offsetWidth, el.offsetHeight], tolerant);
		return false;
	}

	/**
	 * Sums up the specified styles of the first matched element, each rounded to an
	 * integer.
	 * @example
	 * Sum the left and right paddings.
	 * ```ts
	 * zk(el).sumStyles('lr', jq.paddings);
	 * ```
	 * @param areas - the abbreviation of the areas: left `l`, right `r`, top `t` and
	 * bottom `b`. For example, `lr` or `tb` or more.
	 * @param styles - a map from an area to a style name, such as {@link jq.paddings},
	 * {@link jq.margins} or {@link jq.borders}.
	 * @returns the summation (a style that is not a number is ignored)
	 */
	sumStyles(areas: string, styles: Record<string, string>): number {
		var val = 0;
		for (var i = 0, len = areas.length, $jq = this.jq; i < len; i++) {
			var w = Math.round(zk.parseFloat($jq.css(styles[areas.charAt(i)])));
			if (!isNaN(w)) val += w;
		}
		return val;
	}

	/**
	 * Converts the specified offset to the revised (calibrated) offset, i.e., the
	 * offset in the page coordinate (the coordinate of the document, which counts
	 * the scroll position of the browser window).
	 *
	 * If `ofs` is omitted, it is the position of the first matched element's top-left
	 * corner (its bounding rectangle plus {@link jq.innerX} and {@link jq.innerY},
	 * rounded up). Otherwise, the scrolling offset of the element's parent
	 * ({@link scrollOffset}) is subtracted from `ofs`, and the scroll position of the
	 * window is added.
	 * @param ofs - the offset to revise (such as that returned by {@link cmOffset}).
	 * If not specified, the first matched element's bounding rectangle is assumed.
	 * @returns the revised offset of the left-top corner
	 * @see {@link cmOffset}
	 */
	revisedOffset(ofs?: zk.Offset): zk.Offset {
		var el = this.jq[0];
		if (!ofs) {
			if (el.getBoundingClientRect) { // IE and FF3
				var elst: undefined | CSSStyleDeclaration, oldvisi: undefined | string,
					rect = el.getBoundingClientRect(),
					b = [rect.left + jq.innerX() - el.ownerDocument.documentElement.clientLeft,
						rect.top + jq.innerY() - el.ownerDocument.documentElement.clientTop] as zk.Offset;

				if (elst) {
					elst.display = 'none';
					elst.visibility = oldvisi!;
				}
				// fix float number issue for ZTL B50-3298164
				b[0] = Math.ceil(b[0]);
				b[1] = Math.ceil(b[1]);

				return b;
				// IE adds the HTML element's border, by default it is medium which is 2px
				// IE 6 and 7 quirks mode the border width is overwritable by the following css html { border: 0; }
				// IE 7 standards mode, the border is always 2px
				// This border/offset is typically represented by the clientLeft and clientTop properties
				// However, in IE6 and 7 quirks mode the clientLeft and clientTop properties are not updated when overwriting it via CSS
				// Therefore this method will be off by 2px in IE while in quirksmode
			}
			ofs = this.cmOffset();
		}
		var parent = el.parentElement,
			scrolls = parent ? zk(parent).scrollOffset() : [0, 0];
		scrolls[0] -= jq.innerX(); scrolls[1] -= jq.innerY();
		return [ofs[0] - scrolls[0], ofs[1] - scrolls[1]];
	}
	/**
	 * Revises the width to assign to the first matched element: subtracts the width of
	 * its CSS border and padding if the `box-sizing` is not `border-box`.
	 * It is usually used to assign the width to an element (since we have to subtract
	 * the padding).
	 * @example
	 * Assign the width to an element.
	 * ```ts
	 * el.style.width = zk(el).revisedWidth(100) + 'px';
	 * ```
	 * @param size - the width to be assigned to the specified element.
	 * @param excludeMargin - whether to subtract the margins, too.
	 * You rarely need this unless the width is specified in term of the parent's perspective.
	 * @returns the revised width, 0 if it would be negative
	 * @see {@link contentWidth}
	 */
	revisedWidth(size: number, excludeMargin?: boolean): number {
		if (this.jq.css('box-sizing') != 'border-box')
			size -= this.padBorderWidth();
		if (size > 0 && excludeMargin)
			size -= this.marginWidth();
		return size < 0 ? 0 : size;
	}
	/**
	 * Revises the height to assign to the first matched element: subtracts the height of
	 * its CSS border and padding if the `box-sizing` is not `border-box`.
	 * It is usually used to assign the height to an element (since we have to subtract
	 * the padding).
	 * @example
	 * Assign the height to an element.
	 * ```ts
	 * el.style.height = zk(el).revisedHeight(100) + 'px';
	 * ```
	 * @param size - the height to be assigned to the first matched element.
	 * @param excludeMargin - whether to subtract the margins, too.
	 * You rarely need this unless the height is specified in term of the parent's perspective.
	 * @returns the revised height, 0 if it would be negative
	 * @see {@link contentHeight}
	 */
	revisedHeight(size: number, excludeMargin?: boolean): number {
		if (this.jq.css('box-sizing') != 'border-box')
			size -= this.padBorderHeight();
		if (size > 0 && excludeMargin)
			size -= this.marginHeight();
		return size < 0 ? 0 : size;
	}
	/**
	 * Gets the content width of the first matched element: its offset width minus the
	 * width of its CSS border and padding. Unlike {@link revisedWidth}, it ignores
	 * `box-sizing`.
	 * @param excludeMargin - whether to subtract the margins, too.
	 * @returns the content width, 0 if it would be negative
	 * @since 7.0.0
	 */
	contentWidth(excludeMargin?: boolean): number {
		var size = this.jq[0].offsetWidth;
		size -= this.padBorderWidth();
		if (size > 0 && excludeMargin)
			size -= this.marginWidth();
		return size < 0 ? 0 : size;
	}
	/**
	 * Gets the content height of the first matched element: its offset height minus the
	 * height of its CSS border and padding. Unlike {@link revisedHeight}, it ignores
	 * `box-sizing`.
	 * @param excludeMargin - whether to subtract the margins, too.
	 * @returns the content height, 0 if it would be negative
	 * @since 7.0.0
	 */
	contentHeight(excludeMargin?: boolean): number {
		var size = this.jq[0].offsetHeight;
		size -= this.padBorderHeight();
		if (size > 0 && excludeMargin)
			size -= this.marginHeight();
		return size < 0 ? 0 : size;
	}
	/**
	 * Sums up the margin width of the first matched element.
	 * @returns the summation of the margin width
	 * @since 7.0.0
	 */
	marginWidth(): number {
		return this.sumStyles('lr', jq.margins);
	}
	/**
	 * Sums up the margin height of the first matched element.
	 * @returns the summation of the margin height
	 * @since 7.0.0
	 */
	marginHeight(): number {
		return this.sumStyles('tb', jq.margins);
	}
	/**
	 * Sums up the border width of the first matched element.
	 * @returns the summation of the border width
	 */
	borderWidth(): number {
		return this.sumStyles('lr', jq.borders);
	}
	/**
	 * Sums up the border height of the first matched element.
	 * @returns the summation of the border height
	 */
	borderHeight(): number {
		return this.sumStyles('tb', jq.borders);
	}
	/**
	 * Sums up the padding width of the first matched element.
	 * @returns the summation of the padding width
	 */
	paddingWidth(): number {
		return this.sumStyles('lr', jq.paddings);
	}
	/**
	 * Sums up the padding height of the first matched element.
	 * @returns the summation of the padding height
	 */
	paddingHeight(): number {
		return this.sumStyles('tb', jq.paddings);
	}
	/**
	 * Sums up the padding width and the border width of the first matched element.
	 * @returns the summation of the padding width and the border width
	 */
	padBorderWidth(): number {
		return this.borderWidth() + this.paddingWidth();
	}
	/**
	 * Sums up the padding height and the border height of the first matched element.
	 * @returns the summation of the padding height and the border height
	 */
	padBorderHeight(): number {
		return this.borderHeight() + this.paddingHeight();
	}
	/**
	 * Calculates the maximal allowed height of the first matched element: the client
	 * height of its parent minus the heights of all its visible siblings.
	 * @returns the maximal allowed height
	 */
	vflexHeight(): number {
		var el = this.jq[0],
			parent = el.parentElement,
			hgh = parent ? zk(parent).clientHeightDoubleValue() : 0,
			zkp: undefined | zk.JQZK;
		// eslint-disable-next-line zk/noNull
		for (let p: Element | null = el.previousElementSibling; p; p = p.previousElementSibling) {
			zkp = zk(p);
			if (zkp.isVisible())
				hgh -= zkp.offsetHeightDoubleValue();
		}
		// eslint-disable-next-line zk/noNull
		for (let p: Element | null = el.nextElementSibling; p; p = p.nextElementSibling) {
			zkp = zk(p);
			if (zkp.isVisible())
				hgh -= zkp.offsetHeightDoubleValue();
		}
		return hgh;
	}
	/**
	 * Gets the index of the first matched (table) cell in the cells collection of a
	 * (table) row.
	 * @returns the index, or 0 if the element is not a table cell
	 * @see {@link ncols}
	 */
	cellIndex(): number {
		var cell = this.jq[0];
		return cell instanceof HTMLTableCellElement ? cell.cellIndex : 0;
	}
	/**
	 * Counts the columns of a (table) row. Unlike `row.cells.length`, it takes `colSpan`
	 * into account, and it can skip invisible cells.
	 * @param visibleOnly - whether not to count invisible cells
	 * @returns the number of columns, or 0 if the element is not a table row
	 * @see {@link cellIndex}
	 */
	ncols(visibleOnly?: boolean): number {
		var row = this.jq[0],
			cnt = 0;
		if (row instanceof HTMLTableRowElement) {
			var cells = row.cells;
			for (var j = 0, cl = cells.length; j < cl; ++j) {
				var cell = cells[j];
				if (!visibleOnly || zk(cell).isVisible()) {
					var span = cell.colSpan;
					if (span >= 1) cnt += span;
					else ++cnt;
				}
			}
		}
		return cnt;
	}
	/**
	 * Converts an offset (x, y) from the absolute coordinate to the element's style
	 * coordinate, such that you can assign it to `el.style.left` and `el.style.top`.
	 * @param x - the X coordinate
	 * @param y - the Y coordinate
	 * @returns the offset (left, top) to assign to the style
	 */
	toStyleOffset(x: number, y: number): zk.Offset {
		var el = this.jq[0],
			oldx = el.style.left, oldy = el.style.top,
			x2 = Math.ceil(zk.parseFloat(oldx)),
			y2 = Math.ceil(zk.parseFloat(oldy)),
			hidden = !this.isVisible() && !this.offsetWidth();
		// ZK-6422: offsetLeft and offsetTop round, so use whole pixels; not 0, as the page may scroll
		el.style.left = jq.px(x2);
		el.style.top = jq.px(y2);
		if (hidden) el.style.display = '';

		// ZK-6425: not cmOffset(), which ignores the scroll of a container
		var ofs1 = _pageOffset(el);
		ofs1 = [x - ofs1[0] + x2, y - ofs1[1] + y2];

		if (hidden) el.style.display = 'none';
		el.style.left = oldx; el.style.top = oldy;
		return ofs1;
	}
	/**
	 * Positions the first matched element at the particular location of the browser
	 * window. The element is never moved out of the top-left of the visible area.
	 * @example
	 * Position the element.
	 * ```ts
	 * jq(el).zk.center('left top');
	 * jq(el).zk.center('left center');
	 * jq(el).zk.center('left'); //not to change the Y coordinate
	 * jq(el).zk.center(); //same as 'center'
	 * ```
	 * @param flags - A combination of `center`, `left`, `right`, `top` and `bottom`.
	 * The horizontal and vertical parts are decided independently; a coordinate for which
	 * there is no matching word is not changed. If omitted, `center` is assumed.
	 * @returns this object
	 * @see {@link position}
	 */
	center(flags?: string): this {
		var el = this.jq[0],
			wdgap = this.offsetWidth(),
			hghgap = this.offsetHeight();

		if ((!wdgap || !hghgap) && !this.isVisible()) {
			el.style.left = el.style.top = '-10000px'; //avoid annoying effect
			el.style.display = 'block'; //we need to calculate the size
			wdgap = this.offsetWidth();
			hghgap = this.offsetHeight();
			el.style.display = 'none'; //avoid Firefox to display it too early
		}

		var left = jq.innerX(), top = jq.innerY(),
			x, y, skipx, skipy;

		wdgap = jq.innerWidth() - wdgap;
		if (!flags) x = left + wdgap / 2;
		else if (flags.includes('left')) x = left;
		else if (flags.includes('right')) x = left + wdgap - 1; //just in case
		else if (flags.includes('center')) x = left + wdgap / 2;
		else {
			x = 0; skipx = true;
		}

		hghgap = jq.innerHeight() - hghgap;
		if (!flags) y = top + hghgap / 2;
		else if (flags.includes('top')) y = top;
		else if (flags.includes('bottom')) y = top + hghgap - 1; //just in case
		else if (flags.includes('center')) y = top + hghgap / 2;
		else {
			y = 0; skipy = true;
		}

		if (x < left) x = left;
		if (y < top) y = top;

		var ofs = this.toStyleOffset(x as number, y as number);

		if (!skipx) el.style.left = jq.px(ofs[0]);
		if (!skipy) el.style.top = jq.px(ofs[1]);
		return this;
	}
	/**
	 * Positions the first matched element at the specified location relative to an
	 * anchor.
	 *
	 * Unless `opts.overflow` is set, the element is kept inside the visible area of the
	 * browser window.
	 * @param dim - the dimension of the anchor location. If omitted, the visible viewport
	 * is used.
	 * @param where - where to position. Default: `overlap`. Allowed values:
	 *
	 * - `before_start`: above the anchor, aligned to the left.
	 * - `before_center`: above the anchor, aligned to the center.
	 * - `before_end`: above the anchor, aligned to the right.
	 * - `after_start`: below the anchor, aligned to the left.
	 * - `after_center`: below the anchor, aligned to the center.
	 * - `after_end`: below the anchor, aligned to the right.
	 * - `start_before`: to the left of the anchor, aligned to the top.
	 * - `start_center`: to the left of the anchor, aligned to the middle.
	 * - `start_after`: to the left of the anchor, aligned to the bottom.
	 * - `end_before`: to the right of the anchor, aligned to the top.
	 * - `end_center`: to the right of the anchor, aligned to the middle.
	 * - `end_after`: to the right of the anchor, aligned to the bottom.
	 * - `overlap`/`top_left`: overlapping the anchor, aligned at top-left.
	 * - `top_center`: overlapping the anchor, aligned at top-center.
	 * - `overlap_end`/`top_right`: overlapping the anchor, aligned at top-right.
	 * - `middle_left`: overlapping the anchor, aligned at middle-left.
	 * - `middle_center`: overlapping the anchor, aligned at middle-center.
	 * - `middle_right`: overlapping the anchor, aligned at middle-right.
	 * - `overlap_before`/`bottom_left`: overlapping the anchor, aligned at bottom-left.
	 * - `bottom_center`: overlapping the anchor, aligned at bottom-center.
	 * - `overlap_after`/`bottom_right`: overlapping the anchor, aligned at bottom-right.
	 * - `at_pointer`: the upper-left corner is at the mouse cursor (`dim` is ignored).
	 * - `after_pointer`: the left side is at the horizontal position of the mouse cursor
	 * and the top is 20 pixels below the cursor (`dim` is ignored).
	 *
	 * Any other value is treated as `overlap`.
	 * @param opts - the additional options, see {@link PositionOptions}.
	 * @returns this object
	 * @see {@link center}
	 */
	position(dim?: Dimension, where?: string, opts?: PositionOptions): this
	/**
	 * Positions the first matched element at the specified location relative to an
	 * anchor element.
	 * @param dim - the element used to get the dimension of the anchor location
	 * (by use of {@link dimension} with the revised offset). If omitted, the visible
	 * viewport is used.
	 * @param where - where to position, see the other overload of this method.
	 * Default: `overlap`.
	 * @param opts - the additional options, see {@link PositionOptions}.
	 * @returns this object
	 * @see {@link center}
	 */
	position(dim?: Element, where?: string, opts?: PositionOptions): this
	position(dim?: Dimension | Element, where?: string, opts?: PositionOptions): this {
		where = where || 'overlap';

		if (!dim) {
			dim = {
				left: jq.innerX(), top: jq.innerY(),
				width: jq.innerWidth(), height: jq.innerHeight()
			};
		}

		if (dim instanceof Element)
			dim = zk(dim).dimension(true);
		var x = dim.left, y = dim.top,
			wd = this.dimension(), hgh = wd.height, //only width and height
			wdh = wd.width;

		/*Fixed since ios safari 5.0.2(webkit 533.17.9)
		if (zk.ios) { // Bug 3042165(iphone/ipad)
			x -= jq.innerX();
			y -= jq.innerY();
		}
		*/
		switch (where) {
			case 'before_start':
				y -= hgh;
				break;
			case 'before_center':
				y -= hgh;
				x += (dim.width - wdh) / 2 | 0;
				break;
			case 'before_end':
				y -= hgh;
				x += dim.width - wdh;
				break;
			case 'after_start':
				y += dim.height;
				break;
			case 'after_center':
				y += dim.height;
				x += (dim.width - wdh) / 2 | 0;
				break;
			case 'after_end':
				y += dim.height;
				x += dim.width - wdh;
				break;
			case 'start_before':
				x -= wdh;
				break;
			case 'start_center':
				x -= wdh;
				y += (dim.height - hgh) / 2 | 0;
				break;
			case 'start_after':
				x -= wdh;
				y += dim.height - hgh;
				break;
			case 'end_before':
				x += dim.width;
				break;
			case 'end_center':
				x += dim.width;
				y += (dim.height - hgh) / 2 | 0;
				break;
			case 'end_after':
				x += dim.width;
				y += dim.height - hgh;
				break;
			case 'at_pointer':
				var offset = zk.currentPointer;
				x = offset[0];
				y = offset[1];
				break;
			case 'after_pointer':
				var offset = zk.currentPointer;
				x = offset[0];
				y = offset[1] + 20;
				break;
			case 'top_right':
			case 'overlap_end':
				x += dim.width - wdh;
				break;
			case 'top_center':
				x += (dim.width - wdh) / 2 | 0;
				break;
			case 'middle_left':
				y += (dim.height - hgh) / 2 | 0;
				break;
			case 'middle_center':
				x += (dim.width - wdh) / 2 | 0;
				y += (dim.height - hgh) / 2 | 0;
				break;
			case 'middle_right':
				x += dim.width - wdh;
				y += (dim.height - hgh) / 2 | 0;
				break;
			case 'bottom_left':
			case 'overlap_before':
				y += dim.height - hgh;
				break;
			case 'bottom_center':
				x += (dim.width - wdh) / 2 | 0;
				y += dim.height - hgh;
				break;
			case 'bottom_right':
			case 'overlap_after':
				x += dim.width - wdh;
				y += dim.height - hgh;
				break;
			default: // overlap/top_left is assumed
			// nothing to do.
		}

		if (!opts || !opts.overflow) {
			var scX = jq.innerX(),
				scY = jq.innerY(),
				scMaxX = scX + jq.innerWidth(),
				scMaxY = scY + jq.innerHeight();

			if (x + wdh > scMaxX) x = scMaxX - wdh;
			if (x < scX) x = scX;
			if (y + hgh > scMaxY) y = scMaxY - hgh;
			if (y < scY) y = scY;
		}

		// Bug 3251564
		// dodge reference element (i.e. not to cover the reference textbox, etc)
		if (opts && opts.dodgeRef) {
			var dl = dim.left, dt = dim.top,
				dr = dl + dim.width, db = dt + dim.height;
			if (x + wdh > dl && x < dr && y + hgh > dt && y < db) {
				if (opts.overflow) {
					x = dr;
				} else {
					var scX = jq.innerX(),
						scMaxX = scX + jq.innerWidth(),
						spr = scMaxX - dr,
						spl = dl - scX;
					// no overflow: dodge to the larger space
					// try right side first
					if (spr >= wdh || spr >= spl)
						x = Math.min(dr, scMaxX - wdh);
					else
						x = Math.max(dl - wdh, scX);
				}
			}
		}

		var el = this.jq[0],
			ofs = this.toStyleOffset(x, y);
		el.style.left = jq.px(ofs[0]);
		el.style.top = jq.px(ofs[1]);
		return this;
	}

	/**
	 * Calculates the cumulative scroll offset of the first matched element in nested
	 * scrolling containers. It adds the cumulative `scrollLeft` and `scrollTop` of the
	 * element and all its ancestors.
	 *
	 * It is used for calculating the scroll offset of an element that is in more than one
	 * scroll container (e.g., a draggable in a scrolling container which is itself part
	 * of a scrolling document). All values are numbers, though they are in pixels.
	 * @returns the cumulative scroll offset `[left, top]`
	 * @see {@link cmOffset}
	 * @see {@link viewportOffset}
	 * @see {@link revisedOffset}
	 */
	scrollOffset(): zk.Offset {
		// Derived from Position.realOffset of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
		// eslint-disable-next-line zk/noNull
		var el: HTMLElement | null = this.jq[0],
			t = 0, l = 0;
		while (el) {
			t += el.scrollTop || 0;
			l += el.scrollLeft || 0;
			el = el.parentElement;
		}
		return [l, t];
	}
	/**
	 * Calculates the cumulative offset of the first matched element from the top-left
	 * corner of the document: it adds the cumulative `offsetLeft` and `offsetTop` of the
	 * element and its ancestors.
	 *
	 * It ignores the scroll offset. If you want the element's coordinate, use
	 * {@link revisedOffset} instead. All values are numbers, though they are in pixels.
	 * @returns the cumulative offset `[left, top]`
	 * @see {@link scrollOffset}
	 * @see {@link viewportOffset}
	 * @see {@link revisedOffset}
	 */
	cmOffset(): zk.Offset {
		//fix safari's bug: TR has no offsetXxx
		var el = this.jq[0];
		if (zk.webkit && el instanceof HTMLTableRowElement && el.cells.length)
			el = el.cells[0];

		//fix gecko and safari's bug: if not visible before, offset is wrong
		if (!(zk.gecko || zk.webkit)
			|| this.isVisible() || this.offsetWidth())
			return _cmOffset(el);

		el.style.display = '';
		var ofs = _cmOffset(el);
		el.style.display = 'none';
		return ofs;
	}
	/**
	 * A short cut for looking up the ZK widget of the first matched element.
	 * For example, `zk.Widget.$(jq('@listbox'))` can be written as `zk('@listbox').$()`.
	 * @param opts - the options passed to {@link zk.Widget.$}
	 * @returns the widget; it is not defined if the element does not belong to any widget
	 */
	$<T extends zk.Widget>(opts?: Partial<{exact: boolean; strict: boolean; child: boolean}>): T {
		const e = this.jq[0];
		if (e) {
			const target = e[zk.Widget._TARGET] as T;
			if (target) {
				let len = this.jq.length;
				while (--len) {
					delete this.jq[len][zk.Widget._TARGET];
				}
				return target;
			}
		}
		return zk.Widget.$(e, opts) as T;
	}
	/**
	 * Makes the position of the first matched element absolute.
	 * In addition to changing the style's position to `absolute`, it stores the location
	 * such that it can be restored later by {@link relativize}.
	 * @example
	 * Make the position absolute.
	 * ```ts
	 * zk('abc').absolutize();
	 * ```
	 * @returns this object
	 * @see {@link relativize}
	 */
	absolutize(): this {
		// Derived from Position.absolutize of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
		var el = this.jq[0];
		if (el.style.position == 'absolute') return this;

		var offsets = _posOffset(el),
			left = offsets[0], top = offsets[1],
			st = el.style;
		el['_$orgLeft'] = left - parseFloat(st.left || '0');
		el['_$orgTop'] = top - parseFloat(st.top || '0');
		st.position = 'absolute';
		st.top = jq.px(top);
		st.left = jq.px(left);
		return this;
	}
	/**
	 * Makes the position of the first matched element relative. In addition to changing
	 * the style's position to `relative`, it tries to restore the location it had before
	 * {@link absolutize} was called.
	 * @returns this object
	 * @see {@link absolutize}
	 */
	relativize(): this {
		// Derived from Position.relativize of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
		var el = this.jq[0];
		if (el.style.position == 'relative') return this;

		var st = el.style;
		st.position = 'relative';
		var top = parseFloat(st.top || '0') - (el['_$orgTop'] || 0),
			left = parseFloat(st.left || '0') - (el['_$orgLeft'] || 0);

		st.top = jq.px(top);
		st.left = jq.px(left);
		return this;
	}

	/**
	 * Gets the offset width of the first matched element: the larger of `el.offsetWidth`
	 * and the width of its bounding rectangle.
	 * @returns the offset width
	 */
	offsetWidth(): number {
		var n = this.jq[0],
			width;
		if (typeof n.getBoundingClientRect != 'undefined') {
			var rect = n.getBoundingClientRect();
			width = rect.width || rect.right - rect.left;
		}
		return Math.max(width as number, n.offsetWidth);
	}
	/**
	 * Gets the offset height of the first matched element. It is the same as
	 * `el.offsetHeight`, except for a `SPAN` whose `display` is not `block` in an HTML5
	 * document, whose height is calculated from the size of its content (see {@link textSize}).
	 * @returns the offset height
	 */
	offsetHeight(): number {
		var n = this.jq[0];
		// span will cause a special gap between top and bottom
		// when use HTML5 doctype
		if (isHTML5DocType()
			&& jq.nodeName(n, 'SPAN') && this.jq.css('display') != 'block') {
			var textHTML = /*safe*/ n.outerHTML;

			// replace uuid to speed up the calculation
			if (zk.Widget.$(n, {exact: 1 as unknown as boolean})) {
				textHTML = textHTML.replace(/id="[^"]*"/g, '');
			}
			return zk(document.body).textSize(/*safe*/ textHTML)[1];
		}
		return n.offsetHeight;
	}
	/**
	 * Gets the offset top of the first matched element. It is the same as `el.offsetTop`.
	 * @returns the offset top
	 */
	offsetTop(): number {
		return this.jq[0].offsetTop;
	}
	/**
	 * Gets the offset left of the first matched element. It is the same as
	 * `el.offsetLeft`.
	 * @returns the offset left
	 */
	offsetLeft(): number {
		return this.jq[0].offsetLeft;
	}
	/**
	 * Gets the offset width of the first matched element without rounding it to an
	 * integer. The width of the bounding rectangle is returned if it differs from
	 * `el.offsetWidth` by no more than one pixel; otherwise, `el.offsetWidth` is
	 * returned.
	 * @returns the offset width
	 * @since 8.5.1
	 */
	offsetWidthDoubleValue(): number {
		const n = this.jq[0],
			width = n.getBoundingClientRect().width,
			diff = Math.abs(n.offsetWidth - width);
		if (diff > 0 && diff <= 1) {
			return width; // double value
		}
		return n.offsetWidth; // return offsetWidth instead for ZK-5168
	}
	/**
	 * Gets the offset height of the first matched element without rounding it to an
	 * integer. The height of the bounding rectangle is returned if it differs from
	 * `el.offsetHeight` by no more than one pixel; otherwise, `el.offsetHeight` is
	 * returned.
	 * @returns the offset height
	 * @since 8.5.1
	 */
	offsetHeightDoubleValue(): number {
		const n = this.jq[0],
			height = n.getBoundingClientRect().height,
			diff = Math.abs(n.offsetHeight - height);
		if (diff > 0 && diff <= 1) {
			return height; // double value
		}
		return n.offsetHeight; // return offsetHeight instead for ZK-5168
	}
	/**
	 * Gets the client width of the first matched element without rounding it to an
	 * integer: {@link offsetWidthDoubleValue} minus the border width.
	 * @returns the client width
	 * @since 9.5.1
	 */
	clientWidthDoubleValue(): number {
		return this.offsetWidthDoubleValue() - this.borderWidth();
	}
	/**
	 * Gets the client height of the first matched element without rounding it to an
	 * integer: {@link offsetHeightDoubleValue} minus the border height.
	 * @returns the client height
	 * @since 9.5.1
	 */
	clientHeightDoubleValue(): number {
		return this.offsetHeightDoubleValue() - this.borderHeight();
	}
	/**
	 * Gets the top of the bounding rectangle of the first matched element, without
	 * rounding it to an integer. Note that, unlike {@link offsetTop}, it is relative to
	 * the viewport.
	 * @returns the top of the bounding rectangle
	 * @since 8.5.1
	 */
	offsetTopDoubleValue(): number {
		return this.jq[0].getBoundingClientRect().top;
	}
	/**
	 * Gets the left of the bounding rectangle of the first matched element, without
	 * rounding it to an integer. Note that, unlike {@link offsetLeft}, it is relative to
	 * the viewport.
	 * @returns the left of the bounding rectangle
	 * @since 8.5.1
	 */
	offsetLeftDoubleValue(): number {
		return this.jq[0].getBoundingClientRect().left;
	}

	/**
	 * Rounds up {@link clientWidthDoubleValue} to the closest integer.
	 * @returns the actual client width rounded up
	 * @since 9.6.3
	 */
	clientWidthCeil(): number {
		return Math.ceil(this.clientWidthDoubleValue());
	}
	/**
	 * Rounds up {@link clientHeightDoubleValue} to the closest integer.
	 * @returns the actual client height rounded up
	 * @since 9.6.3
	 */
	clientHeightCeil(): number {
		return Math.ceil(this.clientHeightDoubleValue());
	}
	/**
	 * Rounds up {@link offsetWidthDoubleValue} to the closest integer.
	 * @returns the actual offset width rounded up
	 * @since 9.6.3
	 */
	offsetWidthCeil(): number {
		return Math.ceil(this.offsetWidthDoubleValue());
	}
	/**
	 * Rounds up {@link offsetHeightDoubleValue} to the closest integer.
	 * @returns the actual offset height rounded up
	 * @since 9.6.3
	 */
	offsetHeightCeil(): number {
		return Math.ceil(this.offsetHeightDoubleValue());
	}
	/**
	 * Rounds up {@link offsetTopDoubleValue} to the closest integer.
	 * @returns the actual offset top rounded up
	 * @since 9.6.3
	 */
	offsetTopCeil(): number {
		return Math.ceil(this.offsetTopDoubleValue());
	}
	/**
	 * Rounds up {@link offsetLeftDoubleValue} to the closest integer.
	 * @returns the actual offset left rounded up
	 * @since 9.6.3
	 */
	offsetLeftCeil(): number {
		return Math.ceil(this.offsetLeftDoubleValue());
	}

	/**
	 * Gets the X/Y coordinates of the first matched element relative to the viewport:
	 * the cumulative offset of the element minus the scroll offsets of its ancestors.
	 * @returns the offset `[left, top]`
	 * @see {@link cmOffset}
	 * @see {@link scrollOffset}
	 */
	viewportOffset(): zk.Offset {
		// Derived from Position.page of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
		// eslint-disable-next-line zk/noNull
		var t = 0, l = 0, el: HTMLElement | null = this.jq[0], p = el;
		while (p) {
			t += p.offsetTop || 0;
			l += p.offsetLeft || 0;

			// Safari fix
			if (p.offsetParent == document.body)
				if (jq(p).css('position') == 'absolute') break;
			p = p.offsetParent as HTMLElement;
		}

		while (el && (el = el.parentElement)) {
			// Opera 12.15 fix this
			// if (!zk.opera || jq.nodeName(el, 'body')) {
			t -= el.scrollTop || 0;
			l -= el.scrollLeft || 0;
			//}
		}
		return [l, t];
	}
	/**
	 * Gets the size of the text if it is placed inside the first matched element:
	 * the text is rendered with the text-related styles of the element, and the result
	 * is cached.
	 * @param text - the content (HTML, which is sanitized). If omitted, the inner HTML of
	 * the first matched element is used.
	 * @returns the width and height `[width, height]`
	 * @deprecated Use {@link textWidth} instead for better performance.
	 */
	textSize(text?: string): zk.Offset {
		const jq = this.jq;
		/*safe*/ text = /*safe*/ text || jq[0].innerHTML;
		if (!_txtSizDiv) {
			_txtSizDiv = document.createElement('div');
			_txtSizDiv.style.cssText = _defaultStyle;
			document.body.appendChild(_txtSizDiv);

			for (var ss = _txtStyles, j = ss.length; j--;)
				_txtStylesCamel[j] = ss[j].$camel();
		}
		var newStyle = '';
		for (var ss = _txtStylesCamel, j = ss.length; j--;) {
			var nm = ss[j];
			newStyle += _txtStyles[j] + ':' + jq.css(nm) + ';';
		}

		var result: undefined | zk.Offset,
			key = newStyle + text;
		if (!(result = _cache[key])) {
			// ZK-2181: remove name attritube to prevent the radio has wrong status
			// eslint-disable-next-line @microsoft/sdl/no-inner-html
			_txtSizDiv.innerHTML = DOMPurify.sanitize(text.replace(/name="[^"]*"/g, ''));
			_txtSizDiv.style.cssText = _defaultStyle + newStyle;
			_txtSizDiv.style.display = '';
			result = _cache[key] = [_txtSizDiv.offsetWidth, _txtSizDiv.offsetHeight];
			_txtSizDiv.style.display = 'none';
			_txtSizDiv.innerHTML = '';
		}
		return result;
	}

	/**
	 * Gets the width of the text if it is placed inside the first matched element,
	 * measured with the font styles of the element on a canvas.
	 * @param text - the content text. The text of the first matched element if omitted
	 * @returns the width of the text
	 * @see https://stackoverflow.com/a/21015393
	 * @since 9.0.1
	 */
	textWidth(text?: string): number {
		var $obj = this.jq;
		text = text || $obj[0].textContent || '';
		var canvas: HTMLCanvasElement = this.textWidth['canvas'] as undefined | HTMLCanvasElement ?? (this.textWidth['canvas'] = document.createElement('canvas')),
			context = canvas.getContext('2d')!,
			fontStyles = $obj.css(_txtFontStyles),
			newFont = '';
		jq.each(fontStyles, function (prop, val) {
			newFont += val + ' ';
		});
		context.font = newFont;
		return context.measureText(text).width;
	}
	/**
	 * Gets the dimension of the first matched element. If it is hidden (`display: none`),
	 * it is shown temporarily to measure it.
	 * @param revised - if true, {@link revisedOffset} is used to calculate the left and
	 * top (i.e., the offset is calibrated). Otherwise, they are the `offsetLeft` and
	 * `offsetTop` of the element.
	 * @returns the dimension
	 */
	dimension(revised?: boolean): Dimension {
		var display = this.jq.css('display');
		if (display != 'none' && display != null) // Safari bug
			return _addOfsToDim(this,
				{width: this.offsetWidth(), height: this.offsetHeight()}, revised);

		// All *Width and *Height properties give 0 on elements with display none,
		// so enable the element temporarily
		var st = this.jq[0].style,
			backup = {};
		zk.copy(st, {
			visibility: 'hidden',
			position: 'absolute',
			display: 'block'
		}, backup);
		try {
			return _addOfsToDim(this,
				{width: this.offsetWidth(), height: this.offsetHeight()}, revised);
		} finally {
			zk.copy(st, backup);
		}
	}

	/**
	 * Forces the browser to redo (re-apply) the CSS of all matched elements.
	 *
	 * Notice that calling this method might introduce some performance penalty.
	 * @param timeout - the number of milliseconds to wait before really re-applying CSS.
	 * -1 means re-applying CSS right now; 100 is assumed if not specified or any other
	 * negative value.
	 * @param opts - the options. If `fixFontIcon` is true, nothing is done.
	 * @returns this object
	 */
	redoCSS(timeout?: number, opts?: Partial<RedoCSSOptions>): this {
		if (opts?.fixFontIcon) {
			return this;
		}
		if (timeout == -1) { //timeout -1 means immediately
			for (var j = this.jq.length; j--;)
				zjq._fixCSS(this.jq[j]);
		} else {
			for (var j = this.jq.length; j--;)
				_rdcss.push(this.jq[j]);
			setTimeout(_redoCSS0, Number(timeout) >= 0 ? timeout : 100);
		}
		return this;
	}
	/**
	 * Forces the browser to reload the resource specified in the `src` attribute of all
	 * matched elements.
	 * @returns this object
	 */
	redoSrc(): this {
		for (let j = this.jq.length; j--;) {
			let el = this.jq[j],
				src: string | undefined;
			src = el['src'] as string | undefined;
			el['src'] = zjq.src0;
			el['src'] = src;
		}
		return this;
	}

	/**
	 * Gets the virtual parent of the first matched element.
	 * Refer to {@link makeVParent} for more information.
	 * @param real - whether to return DOM element's parentNode if there is no virtual
	 * parent. In other words, `zk(n).vparentNode(true)` is the same as
	 * `zk(n).vparentNode()||n.parentNode`.
	 * @returns the virtual parent, or `undefined` if none (and `real` is not true)
	 */
	vparentNode(real?: boolean): HTMLElement | undefined {
		var el = this.jq[0];
		if (el) {
			let v = el['z_vp'] as undefined | string; //might be empty
			if (v) return jq('#' + v)[0];
			v = el['z_vpagt'] as undefined | string;
			let agt: HTMLElement | undefined;
			if (v && (agt = jq('#' + v)[0]))
				return agt.parentNode as HTMLElement | undefined;
			if (real)
				return el.parentNode as HTMLElement | undefined;
		}
		return undefined;
	}
	/**
	 * Creates a virtual parent for the first matched element. Creating a virtual parent
	 * makes the element able to appear above any other element (such as a menu popup).
	 * By default, the Z order of an element is decided by its parent and ancestors (if
	 * any of them has the relative or absolute position). If you want to resolve this
	 * limitation, create a virtual parent for it with this method.
	 *
	 * To undo it, use {@link undoVParent}.
	 *
	 * Notice that, due to browser's limitation, creating a virtual parent is still not
	 * enough to make an element appear on top of all others in all conditions. For
	 * example, an `IFRAME` element (a stackup, see {@link jq.newStackup}) might be
	 * required.
	 *
	 * What really happens: the element is moved to the topmost level in the DOM tree
	 * (i.e., as the child of `document.body`) and a hidden placeholder is left behind.
	 * The original parent becomes the virtual parent, which can be retrieved by
	 * {@link vparentNode}. Nothing is done if the element has a virtual parent already,
	 * has no parent, or is a child of `document.body`.
	 *
	 * When to use: when you implement a widget that appears above others, such as an
	 * overlapped window, a menu popup and a dropdown list, call this method in
	 * {@link zk.Widget.bind_} and restore it by calling {@link undoVParent} in
	 * {@link zk.Widget.unbind_}.
	 * @returns this object
	 */
	makeVParent(): this {
		var el = this.jq[0],
			p = el.parentElement;
		if (el['z_vp'] || el['z_vpagt'] || p == document.body || p == null)
			return this; //called twice or not necessary

		var sib = el.nextSibling,
			agt = document.createElement('span');
		agt.id = el['z_vpagt'] = '_z_vpagt' + _vpId++;
		agt.style.display = 'none';

		// Bug 3049181 and 3092040
		zjq._fixedVParent(el, true);

		if (sib) p.insertBefore(agt, sib);
		else p.appendChild(agt);

		el['z_vp'] = p.id; //might be empty
		var st = el.style;
		if (!st.top) st.top = '0';
		//B3178359: if no top and parent is relative+absolute, the following
		//line causes browser crazy
		//Strange: all browsers have the same behavior
		_blurInside(el);
		document.body.appendChild(el);
		return this;
	}
	/**
	 * Undoes the creation of the virtual parent of the first matched element: the element
	 * is moved back to the place of the virtual parent. Nothing is done if it has none.
	 * Refer to {@link makeVParent} for more information.
	 * @returns this object
	 */
	undoVParent(): this {
		if (this.hasVParent()) {
			var el = this.jq[0],
				p = el['z_vp'] as undefined | string,
				agt = el['z_vpagt'] as string,
				$agt = jq('#' + agt);
			el['z_vp'] = el['z_vpagt'] = undefined;
			const agtNode = $agt[0],
				parent = (p ? jq('#' + p)[0] : agtNode ? agtNode.parentNode : undefined) as undefined | HTMLElement;
			if (parent) {

				// Bug 3049181
				zjq._fixedVParent(el);

				_blurInside(el);

				if (agtNode) {
					parent.insertBefore(el, agtNode);
					$agt.remove();
				} else
					parent.appendChild(el);
			}
		}
		return this;
	}
	/**
	 * Tests whether the first matched element has a virtual parent.
	 * @returns whether the element has a virtual parent
	 * @since 7.0.3
	 */
	hasVParent(): boolean {
		//Fix Bug ZK-2434, consider virtual element
		var el = this.jq[0];
		return !!(el && (el['z_vp'] || el['z_vpagt']));
	}

	/**
	 * Fixes DOM elements when a widget's `unbind_` is called and it will hide the DOM
	 * element (`display: none` or `visibility: hidden`). The default implementation does
	 * nothing; in Firefox and Safari, it resets the `src` attribute of the iframes inside
	 * the element (Bug 3076384).
	 * @returns undefined by default; the jQuery object of the matched elements if
	 * the iframes are reset
	 */
	beforeHideOnUnbind(): unknown { return; }

	/**
	 * Sets the focus to the first matched element.
	 * It is the same as `jq(n).focus()` and `n.focus()`, except
	 * - it doesn't throw any exception (rather, returns false).
	 * - it can set the focus later (by use of timeout).
	 * - it maintains {@link zk.currentFocus}.
	 * - it sets the focus after the animation, if any.
	 *
	 * In general, it is suggested to use `zk(n).focus()`, unless `n` does not belong
	 * to any widget.
	 * @param timeout - the number of milliseconds to delay before setting the focus.
	 * If omitted or negative, the focus is set immediately.
	 * @returns whether the focus is allowed to set to the element. Only `BUTTON`,
	 * `INPUT`, `TEXTAREA`, `A`, `SELECT`, `IFRAME` and an element with the `tabindex`
	 * attribute are allowed.
	 * @see {@link select}
	 */
	focus(timeout?: number): boolean {
		var n = this.jq[0];
		if (!n || !n.focus) return false;
		//ie: INPUT's focus not function

		if (!jq.nodeName(n, 'button', 'input', 'textarea', 'a', 'select', 'iframe') && n.getAttribute('tabindex') == null)
			return false;

		if (Number(timeout) >= 0) setTimeout(function () {_focus(n);}, timeout);
		else _focus(n);
		return true;
	}
	/**
	 * Selects the first matched element. It is the same as `DOMElement.select`, except it
	 * doesn't throw an exception (rather, returns false), and can delay the execution for
	 * the specified number of milliseconds.
	 * @param timeout - the number of milliseconds to delay before selecting.
	 * If omitted or negative, it is selected immediately.
	 * @returns whether the element supports the `select` method. In other words, it
	 * returns false if the object doesn't have the `select` method.
	 * @see {@link getSelectionRange}
	 * @see {@link setSelectionRange}
	 * @see {@link focus}
	 */
	select(timeout?: number): boolean {
		var n = this.jq[0];
		if (!n || typeof n['select'] != 'function') return false;

		if (Number(timeout) >= 0) setTimeout(function () {_select(n as HTMLInputElement);}, timeout);
		else _select(n as HTMLInputElement);
		return true;
	}

	/**
	 * Gets the selection range of the first matched input-type element.
	 * @returns the selection range as a two-element array `[start, end]`, where `start`
	 * is the starting index and `end` is the ending index (excluding). `[0, 0]` is
	 * returned if an exception occurs.
	 * @see {@link setSelectionRange}
	 * @see {@link select}
	 */
	getSelectionRange(): zk.Offset {
		const inp = this.jq[0] as HTMLInputElement;
		try {
			return [inp.selectionStart || 0, inp.selectionEnd || 0];
		} catch (e) {
			return [0, 0];
		}
	}
	/**
	 * Sets the selection range of the first matched input-type element.
	 * The indexes are limited to the range of the value.
	 * @param start - the starting index of the selection range. 0 if negative or omitted.
	 * @param end - the ending index of the selection range (excluding). In other words,
	 * the text between `start` and `end - 1` is selected. The length of the value if
	 * omitted or larger than it.
	 * @returns this object
	 * @see {@link getSelectionRange}
	 */
	// eslint-disable-next-line zk/javaStyleSetterSignature
	setSelectionRange(start: number, end?: number): this {
		var inp = this.jq[0] as HTMLInputElement,
			len = inp.value ? inp.value.length : 0; //ZK-2805
		if (start == null || start < 0) start = 0;
		if (start > len) start = len;
		if (end == null || end > len) end = len;
		if (end < 0) end = 0;

		if (inp.setSelectionRange) {
			inp.setSelectionRange(start, end);
		}
		return this;
	}

	/**
	 * Submits the matched form elements.
	 * @returns this object
	 * @since 5.0.4
	 */
	submit(): this {
		this.jq.each(_submit);
		return this;
	}

	/**
	 * Disallows the user to select a portion of the content of the matched elements
	 * (`user-select: none`). You usually invoke this method to disable the selection for
	 * button-like widgets. By default, all elements can be selected.
	 *
	 * If you disable the selection in {@link zk.Widget.bind_}, you shall enable it back
	 * in {@link zk.Widget.unbind_}.
	 * @returns this object
	 * @see {@link enableSelection}
	 */
	disableSelection(): this {
		this.jq.each(_dissel);
		return this;
	}
	/**
	 * Allows the user to select a portion of the content of the matched elements. You
	 * usually invoke this method to undo {@link disableSelection}.
	 * @returns this object
	 */
	enableSelection(): this {
		this.jq.each(_ensel);
		return this;
	}

	/**
	 * Sets the CSS style with a map of style names and values.
	 * @example
	 * Set the styles.
	 * ```ts
	 * jq(el).css({width:'100px', paddingTop: '1px', 'border-left': '2px'});
	 * jq(el).css(jq.parseStyle(jq.filterTextStyle('width:100px;font-size:10pt')));
	 * ```
	 * To parse a style (e.g., `width:10px;padding:2px`) to a map of style names and
	 * values, use {@link jq.parseStyle}.
	 * @param styles - the map of style names and values
	 * @returns this object
	 * @deprecated As of release 5.0.2, use `jq.css(map)` instead
	 */
	setStyles(styles: JQuery.PlainObject<string | number | ((this: HTMLElement, index: number, value: string) => string | number | undefined)>): this {
		this.jq.css(styles);
		return this;
	}
	/**
	 * Clears the CSS styles of the first matched element (excluding the inherited
	 * styles), by removing its `style` attribute.
	 * @returns this object
	 * @since 5.0.2
	 */
	clearStyles(): this {
		var n = this.jq[0];
		if (n && n.hasAttribute('style'))
			n.removeAttribute('style');
		return this;
	}
	/**
	 * Detaches all child nodes of the first matched element and returns them as an array.
	 * @returns an array of the detached nodes, or `undefined` if no element is matched
	 * @since 5.0.10
	 */
	detachChildren(): HTMLElement[] | undefined {
		var embed = this.jq[0];
		if (embed) {
			var val: HTMLElement[] = [], n;
			while (n = embed.firstChild) {
				val.push(n as HTMLElement);
				embed.removeChild(n);
			}
			return val;
		}
		return undefined;
	}

	/**
	 * Tests whether all matched elements are input elements: a `textarea` or an `input`
	 * of the type `text`, `password`, `number`, `tel`, `url` or `email`.
	 * @returns true if all matched elements are inputs (false if nothing is matched)
	 * @since 5.0.8
	 */
	isInput(): boolean {
		var $jq = this.jq,
			len = $jq.length,
			types = ['text', 'password', 'number', 'tel', 'url', 'email'];
		for (var j = len, tag, n: undefined | HTMLElement & {type?}; j--;)
			if ((tag = jq.nodeName(n = $jq[j])) != 'textarea'
				&& (tag != 'input' || (jq.inArray(n.type, types) == -1)))
				return false;
		return len > 0; //false if nothing selected
	}

	/**
	 * Gets the minimal width to hold the given cell. It is called by
	 * {@link zk.Widget.getChildMinSize_}.
	 * @param el - the element, or the widget (its main node is used)
	 * @returns the offset width of the element
	 */
	static minWidth(el: Element | zk.Widget): number {
		return zk(el).offsetWidth();
	}
	/**
	 * Fixes the focus issue of an input (such as losing the caret): if the element is
	 * an input, its selection range is set again.
	 * @param el - the element to fix
	 */
	static fixInput(el: Element): void { //ZK-3237: including domie.js for IE 11 will have many side effects
		try {
			var $n = zk(el), pos: zk.Offset;
			if ($n.isInput()) {
				pos = $n.getSelectionRange();
				$n.setSelectionRange(pos[0], pos[1]);
			}
		} catch (e) {
			zk.debugLog((e as Error).message ?? e);
		}
	}
	/** @internal */
	static _fixCSS(el: HTMLElement): void { //overriden in domie.js , domsafari.js , domopera.js
		el.className += ' ';
		if (el.offsetHeight) {
			// just make the browser reflow
		}
		el.className = el.className.trim();
	}
	/** @internal */
	static _cleanVisi(n: HTMLElement): void { //overriden in domopera.js
		n.style.visibility = 'inherit';
	}
	/** @internal */
	static _fixClick(el: Event | JQuery.ClickEvent): void {//overridden in domie.js
		// empty for overriding
	}
	/** @internal */
	static _fixedVParent(el: Element, option?: boolean): void {
		// empty for overriding
	}
	/** @internal */
	static _fixIframe(el: Element): void {
		// empty for overriding
	}

	/**
	 * The source URI used for an iframe that shows nothing (to avoid HTTPS's displaying
	 * nonsecure issue).
	 * @defaultValue `''`
	 */
	static src0 = ''; //an empty src; overriden in domie.js
	/**
	 * The map from a ZK mouse event name to the DOM event name(s) it stands for. A name
	 * in it can be used with `jq(el).on(...)`, such as `zmousedown`; the touch module
	 * extends it with the touch events.
	 */
	static eventTypes: Record<string, string | undefined> = {
		zmousedown: 'mousedown',
		zmouseup: 'mouseup',
		zmousemove: 'mousemove',
		zdblclick: 'dblclick',
		zcontextmenu: 'contextmenu'
	};

	// used in domsafari.ts
	/** @internal */
	declare static _sfKeys: Record<number, number>;
	/** @internal */
	declare static _evt: Record<'fix' | string, Function>; // eslint-disable-line @typescript-eslint/no-restricted-types
}
jq.fn.zon = jq.fn.on;
jq.fn.zoff = jq.fn.off;
/**
 * Resets the `src` of the iframes inside the matched elements to {@link JQZK.src0}, so the browser
 * does not keep them alive (Bug 3076384). Installed as {@link JQZK.beforeHideOnUnbind} by
 * domgecko.ts and domsafari.ts.
 * @returns the jQuery object of the matched elements
 * @internal
 */
export function _resetIframes(this: JQZK): unknown {
	return this.jq.each(function () {
		for (var ns = this.getElementsByTagName('iframe'), j = ns.length; j--;)
			ns[j].src = zjq.src0;
	});
}
zk._resetIframes = _resetIframes;
/**
 * The members of `jq.fn` that ZK overrides, in dom.ts and domtouch.ts, typed as the overrides
 * take them: one override serves several of jQuery's overloads, so it cannot match their
 * signatures. Passing `jq.fn` as this type checks that it still declares a matching overload.
 * `init` is optional because jQuery's typings do not declare it.
 * @internal
 */
export interface JQOverrides {
	init?(this: JQuery, sel: string | zk.Widget | HTMLElement, ctx: unknown, ...rest: unknown[]): JQuery;
	replaceWith(this: JQuery, w: unknown, desktop: zk.Desktop, skipper: zk.Skipper): JQuery;
	on(this: JQuery, type: string, selector: string | undefined, data: unknown, fn: CallableFunction, ...rest: unknown[]): JQuery;
	off(this: JQuery, type: string, selector: string | undefined, fn: CallableFunction, ...rest: unknown[]): JQuery;
	bind(this: JQuery, types: string, data: unknown, fn: CallableFunction): JQuery;
	unbind(this: JQuery, types: string, fn: CallableFunction): JQuery;
}
/**
 * @class jq
 * @import jq.Event
 * @import zk.Widget
 * @import zk.Desktop
 * @import zk.Skipper
 * @import zk.eff.Shadow
 * Represents the object returned by the `jq` function.
 * For example, `jq('#id')`.
 *
 * ZK Client Engine is based on [jQuery](https://jquery.com/). It inherits all
 * functionality provided by jQuery (refer to the jQuery documentation for the complete
 * reference). However, we use the global function called `jq` to represent jQuery.
 * Furthermore, for documentation purpose, we use {@link JQZK.jq} to represent the
 * object returned by the `jq` function.
 *
 * Notice that there is no package called `_`. Rather, it represents the global
 * namespace of JavaScript. In other words, it is the namespace of the `window`
 * object in a browser.
 *
 * ## Difference and Enhancement to jQuery
 *
 * ### Refer jQuery as `jq`
 * The jQuery class is referenced as `jq`, and it is suggested to use `jq` instead of
 * `$` or `jQuery` when developing a widget, since the latter might be taken over
 * by an application (say, overridden by another client framework). Here is an
 * example:
 * ```ts
 * jq(document.body).append('<div></div>');
 * ```
 *
 * ### Dual Objects
 * To extend jQuery's functionality, each time `jq(...)` or `zk(...)` is called, an
 * instance of the jQuery object and an instance of {@link JQZK} are created. The former
 * provides the standard jQuery API plus some minimal enhancement as described below.
 * The latter is ZK's additional APIs.
 *
 * You can retrieve one from the other with `zk` (a property of the jQuery object) and
 * {@link JQZK.jq}.
 * ```ts
 * jq('#abc').zk; //the same as zk('#abc')
 * zk('#abc').jq; //the same as jq('#abc');
 * ```
 *
 * ### Extra Selectors
 * #### `@tagName`
 * `jq` is extended to support the selection by use of a ZK widget's tagName. For
 * example,
 * ```ts
 * jq('@window');
 * ```
 *
 * Notice that it looks for the ZK widget tree to see if any widget whose className
 * ends with `window`.
 *
 * If you want to search the widget in the nested tag, you can specify the selector
 * after `@`. For example, the following searches the space owner named x, then y, and
 * finally z
 * ```ts
 * jq('@x @y @z');
 * ```
 * or search the element from the given attribute of the widget, you can specify the
 * selector as follows. For example,
 * ```ts
 * jq('@window[border="normal"]')
 * ```
 *
 * #### `$id`
 * `jq` is extended to support the selection by use of a widget's ID
 * ({@link zk.Widget.id}), and then DOM element's ID. For example,
 * ```ts
 * jq('$xx');
 * ```
 *
 * Notice that it looks for any bound widget whose ID is `xx`, and selects the
 * associated DOM element if found.
 *
 * If you want to search the widget in the inner ID space, you can specify the selector
 * after `$`. For example, the following searches the space owner named x, then y, and
 * finally z
 * ```ts
 * jq('$x $y $z');
 * ```
 * or advanced search combined with CSS3 and `@`, you can specify like this.
 * ```ts
 * jq('@window[border="normal"] > $x + div$y > @button:first');
 * ```
 *
 * #### A widget
 * `jq` is extended to support {@link zk.Widget}. If the selector is a widget, `jq`
 * selects the associated DOM element of the widget.
 * ```ts
 * jq(widget).after('<div></div>'); //assume widget is an instance of zk.Widget
 * ```
 *
 * In other words, it is the same as
 * ```ts
 * jq(widget.$n()).after('<div></div>');
 * ```
 *
 * ### Extra Contexts
 * #### The `zk` context
 * ```ts
 * jq('foo', zk);
 * ```
 * With the `zk` context, the selector without any prefix is assumed to be the
 * identifier of an ID. In other words, you don't need to prefix it with `#`.
 * Thus, the above example is the same as
 * ```ts
 * jq('#foo')
 * ```
 *
 * Of course, if the selector is not a string or is prefixed with a non-alphanumeric
 * letter, the `zk` context is ignored.
 *
 * ### Extra Global Functions
 * #### The `zk` function
 * ```ts
 * zk(selector);
 * ```
 * It is the same as `jq(selector, zk).zk`. In other words, it assumes the `zk`
 * context and returns an instance of {@link JQZK} rather than the jQuery object.
 *
 * ### Other Extension
 * - {@link JQZK}: additional utilities to the jQuery object.
 * - `jq.Event`: the event object passed to the event listener.
 *
 * ### Not override previous copy if any
 * Unlike the original jQuery behavior, ZK's jQuery doesn't override the previous copy,
 * if any, so ZK can be more compatible with other frameworks that might use jQuery.
 * For example, if you manually include a copy of jQuery before loading ZK Client
 * Engine, `jQuery` will refer to the copy of jQuery you included explicitly. To refer
 * to ZK's copy, always use `jq`.
 *
 * @author tomyeh
 */
var _jq /** original jQuery */ = zk.augment<JQOverrides, JQOverrides>(jq.fn, {
	init(sel: string | zk.Widget | HTMLElement, ctx, ...rest: unknown[]): JQuery {
		if (ctx === zk) {
			if (typeof sel == 'string'
			&& zUtl.isChar(sel.charAt(0), {digit: 1, upper: 1, lower: 1, '_': 1})) {
				var el = document.getElementById(sel);
				if (!el || el.id == sel) {
					var ret = jq(el || []);
					ret['context'] = document;
					ret['selector'] = '#' + sel;
					ret.zk = new zjq(ret);
					return ret;
				}
				sel = '#' + sel;
			}
			ctx = undefined;
		}
		if (zk.Widget && sel instanceof zk.Widget)
			sel = sel.$n() || '#' + sel.uuid;
		if (sel == '#') sel = ''; //ZK-4565, '#' is not allowed in jquery 3.5.0
		const ret1 = (_jq['init'] as CallableFunction).bind(this)(sel, ctx, ...rest) as JQuery;
		ret1.zk = new zjq(ret1);
		return ret1;
	},
	/**
	 * Replaces the matched elements with the specified HTML, DOM or {@link zk.Widget}.
	 * It extends jQuery's `replaceWith` to allow replacing with a widget; for
	 * anything else, jQuery's version is called.
	 * @param w - a widget (or the content that jQuery's `replaceWith` accepts)
	 * @param desktop - the desktop. It is optional.
	 * @param skipper - the skipper. It is optional.
	 * @returns the jq object of the matched elements
	 */
	replaceWith(w: zk.Widget | unknown, desktop: zk.Desktop, skipper: zk.Skipper): JQuery {
		if (!(w instanceof zk.Widget))
			return (_jq['replaceWith'] as CallableFunction).bind(this)(w, desktop, skipper) as JQuery;

		var n = this[0];
		if (n) w.replaceHTML(n, desktop, skipper);
		return this;
	},
	on(type: string, selector: string | undefined, data, fn: CallableFunction, ...rest: unknown[]): JQuery {
		type = zjq.eventTypes[type] ?? type;
		return this.zon(type, selector, data, fn, ...rest);
	},
	off(type: string, selector: string | undefined, fn: CallableFunction, ...rest: unknown[]): JQuery {
		type = zjq.eventTypes[type] || type;
		return this.zoff(type, selector, fn, ...rest);
	},
	bind(types: string, data: unknown, fn: CallableFunction): JQuery {
		return this.on(types, undefined, data, fn);
	},
	unbind: function (types: string, fn: CallableFunction): JQuery {
		return this.off(types, undefined, fn);
	}
});
(jq.fn['init'] as NewableFunction).prototype = jq.fn;

jq.each(['remove', 'empty', 'show', 'hide'], function (i, nm) {
	_jq[nm] = jq.fn[nm] as CallableFunction;
	jq.fn[nm] = function (): JQuery {
		return !this.selector && this[0] === document as unknown as HTMLElement ? this :
			(_jq[nm] as CallableFunction).bind(this)(...arguments as unknown as []) as JQuery;
	};
});
jq.each(['before', 'after', 'append', 'prepend'], function (i, nm) {
	_jq[nm] = jq.fn[nm] as CallableFunction;
	jq.fn[nm] = function (w: zk.Widget | unknown, desktop: zk.Desktop): JQuery {
		if (!(w instanceof zk.Widget))
			return (_jq[nm] as CallableFunction).bind(this)(...(arguments as unknown as [])) as JQuery;

		if (!this.length) return this;
		if (!zk.Desktop._ndt) zk.stateless();

		var ret = (_jq[nm] as CallableFunction).bind(this)(/*safe*/ w.redrawHTML_()) as JQuery;
		if (!w.z_rod) {
			w.bind(desktop);
			zUtl.fireSized(w as zk.Widget);
		}
		return ret;
	};
});

Object.assign(jq, {
	/**
	 * Gets the node name of an element, or tests it against tag names.
	 * @param el - the element
	 * @param tags - the tag names to compare with (case-insensitive)
	 * @returns the node name in lower case if no tag is specified; otherwise, whether
	 * the node name is one of the specified tags
	 */
	nodeName(el?: Element, ...tags: string[]): boolean | string {
		var tag = el && el.nodeName ? el.nodeName.toLowerCase() : '',
			j = arguments.length;
		if (j <= 1)
			return tag;
		while (--j)
			if (tag == (arguments[j] as string).toLowerCase())
				return true;
		return false;// don't remove this line, texts are highlighted when SHIFT-click listitems (because of IE's onselect depends on it)
	},

	/**
	 * Converts an integer to a string ending with `px`.
	 *
	 * It is usually used for generating left or top.
	 * @param v - the number of pixels. 0 is assumed if it is not defined.
	 * @returns the string, such as `10px`
	 * @see {@link px0}
	 */
	px(v: number): string {
		return (v ?? 0) + 'px';
	},
	/**
	 * Converts an integer to a string ending with `px`.
	 *
	 * Unlike {@link px}, this method assumes 0 if `v` is negative.
	 * It is usually used for generating width or height.
	 * @param v - the number of pixels. 0 is assumed if negative or not defined.
	 * @returns the string, such as `10px`
	 * @see {@link px}
	 */
	px0(v?: number): string {
		return Math.max(v ?? 0, 0) + 'px';
	},

	/**
	 * Gets the DOM elements by `name` attribute. It invokes `document.getElementsByName`.
	 * @example
	 * Retrieve the elements named `_u_12-cave`.
	 * ```ts
	 * jq.$$('_u_12', 'cave');
	 * ```
	 * @param id - the identifier
	 * @param subId - [Optional] the identifier of the sub-element.
	 * @returns the elements that match
	 */
	$$(id: string, subId?: string): NodeListOf<HTMLElement> {
		return document.getElementsByName(id + (subId ? '-' + subId : ''));
	},

	/**
	 * Tests if one element (`p`) is an ancestor of another (`c`). The virtual parent
	 * (see {@link JQZK.makeVParent}) is considered the parent.
	 *
	 * Notice that, if you want to test widgets, please use {@link zUtl.isAncestor}
	 * instead.
	 * @param p - the parent element to test. If omitted, true is returned.
	 * @param c - the child element to test
	 * @returns true if `p` is `c` or an ancestor of `c`
	 * @see {@link zUtl.isAncestor}
	 */
	isAncestor(p?: HTMLElement, c?: HTMLElement): boolean {
		if (!p) return true;
		for (; c; c = zk(c).vparentNode(true))
			if (p == c)
				return true;
		return false;
	},
	/**
	 * Gets the X coordinate of the visible part of the browser window, i.e., the
	 * horizontal scroll position.
	 * @returns the X coordinate
	 */
	innerX(): number {
		return Math.round(window.pageXOffset
			|| DocRoot().scrollLeft || 0); //ZK-2633: browser might return decimal number
	},
	/**
	 * Gets the Y coordinate of the visible part of the browser window, i.e., the vertical
	 * scroll position.
	 * @returns the Y coordinate
	 */
	innerY(): number {
		return Math.round(window.pageYOffset
			|| DocRoot().scrollTop || 0); //ZK-2633: browser might return decimal number
	},
	/**
	 * Gets the width of the viewport (visible part) of the browser window.
	 * It is the same as `jq(window).width()`.
	 * @returns the width
	 */
	innerWidth(): number {
		return jq(window).width()!;
	},
	/**
	 * Gets the height of the viewport (visible part) of the browser window.
	 * It is the same as `jq(window).height()`.
	 * @returns the height
	 */
	innerHeight(): number {
		return jq(window).height()!;
	},

	/**
	 * A map from an area (`l`, `r`, `t` or `b`, for left, right, top and bottom) to the
	 * name of the margin style, such as `margin-left` for `l`.
	 * It is usually used with {@link JQZK.sumStyles} to calculate the numbers specified
	 * in these styles.
	 * @see {@link borders}
	 * @see {@link paddings}
	 */
	margins: {l: 'margin-left', r: 'margin-right', t: 'margin-top', b: 'margin-bottom'},
	/**
	 * A map from an area (`l`, `r`, `t` or `b`, for left, right, top and bottom) to the
	 * name of the border width style, such as `border-left-width` for `l`.
	 * It is usually used with {@link JQZK.sumStyles} to calculate the numbers specified
	 * in these styles.
	 * @see {@link margins}
	 * @see {@link paddings}
	 */
	borders: {l: 'border-left-width', r: 'border-right-width', t: 'border-top-width', b: 'border-bottom-width'},
	/**
	 * A map from an area (`l`, `r`, `t` or `b`, for left, right, top and bottom) to the
	 * name of the padding style, such as `padding-left` for `l`.
	 * It is usually used with {@link JQZK.sumStyles} to calculate the numbers specified
	 * in these styles.
	 * @see {@link margins}
	 * @see {@link borders}
	 */
	paddings: {l: 'padding-left', r: 'padding-right', t: 'padding-top', b: 'padding-bottom'},

	/**
	 * Gets the width of the (native) scrollbar. It is measured once and cached, and is
	 * measured again when the device pixel ratio (the zoom) changes.
	 * @returns the width in pixels; 16 if the measured width is less than 2 (such as a
	 * floating scrollbar, which takes no space)
	 */
	scrollbarWidth(): number {
		var devicePixelRatio = zUtl.getDevicePixelRatio(),
			body = document.body;
		if (this['_lastDevicePixelRatio'] != devicePixelRatio) {
			this['_lastDevicePixelRatio'] = devicePixelRatio;
			if (_sbwDiv) {
				body.removeChild(_sbwDiv);
				_sbwDiv = undefined;
			}
		}
		if (!_sbwDiv) {
			_sbwDiv = document.createElement('div');
			const outerDivStyleString = 'top:-1000px;left:-1000px;position:absolute;visibility:hidden;border:none;width:50px;height:50px;overflow:scroll;';
			// `!!` is to prevent the TS error "This condition will always return true" without resorting to `@ts-ignore` or `@ts-expect-error`.
			// eslint-disable-next-line no-extra-boolean-cast
			if (!!HTMLElement.prototype.attachShadow) {
				// Shadow DOM is supported. The purpose of using a shadow DOM is explained in the comment preceding `shadow.appendChild(style)`.

				// `mode` must be `'open'` so that its children can be access externally via `_sbwDiv.shadowRoot`
				const shadow = _sbwDiv.attachShadow({mode: 'open'});
				// Append `div` before `style`: the width below is measured from firstChild
				shadow.appendChild(document.createElement('div'));
				const style = document.createElement('style');
				style.textContent =
					':host{' + outerDivStyleString + '}' +
					':host::-webkit-scrollbar{background-color:gold;}'; // This line is the key. The body of `::-webkit-scrollbar` must not be empty.
				// By concretely styling `::-webkit-scrollbar`, the scrollbar will be forced into displaying itself
				// "obtrusively" as opposed to "floating" for browsers based on WebKit (e.g., Chrome, Safari, and Edge)
				// on macOS and Win11, so that we can compute the scrollbar width through DOM API.

				// Use shadow DOM to create a scoped `style`. This is to prevent name conflicts and tricky rule
				// precedence in global CSS, as CSS rules won't leak in to nor leak out of shadow DOM. Also, controlling
				// the CSS rule here directly with JS avoids the need to duplicate CSS rules for all ZK themes which
				// people often (understandably) forget to do as demonstrated in ZK-5170.
				shadow.appendChild(style);
			} else {
				// Among all browsers we currently support, only IE doesn't support shadow DOM. For IE, `::-webkit-scrollbar`
				// won't take effect either. Furthermore, IE can't run on macOS nor Win11 where the "floating" scrollbar
				// plagues. Hence, we don't have to do anything fancy.
				_sbwDiv.style.cssText = outerDivStyleString;
				_sbwDiv.appendChild(document.createElement('div'));
			}
			body.appendChild(_sbwDiv);
		}
		if (!_sbwDiv._value) {
			const innerDiv = (_sbwDiv.shadowRoot || _sbwDiv).firstChild as HTMLElement;
			let width = _sbwDiv.getBoundingClientRect().width - innerDiv.getBoundingClientRect().width;
			if (width < 2) {
				// `width` will result in 0 for Firefox on macOS and Win11 with "floating" scrollbars. In this case, we
				// return a scrollbar width of a sensible default value. We use the condition `width < 2` instead of
				// `width === 0` to account for possible floating point imprecision.
				width = 16; // Many browsers have a default scrollbar width of 16 or 17 pixels.
			}
			_sbwDiv._value = width;
		}
		return _sbwDiv._value;
	},
	/**
	 * Tests if two rectangles are overlapped.
	 * @param ofs1 - the offset `[left, top]` of the first rectangle
	 * @param dim1 - the size `[width, height]` of the first rectangle
	 * @param ofs2 - the offset `[left, top]` of the second rectangle
	 * @param dim2 - the size `[width, height]` of the second rectangle
	 * @param tolerant - the tolerance in pixels: if specified, rectangles that overlap by
	 * no more than it at an edge are not taken as overlapped. A rectangle inside the other
	 * one can still be overlapped even if it is smaller than the tolerance.
	 * @returns true if they are overlapped
	 */
	isOverlapped(ofs1: zk.Offset, dim1: zk.Offset, ofs2: zk.Offset, dim2: zk.Offset, tolerant?: number): boolean {
		var o1x1 = ofs1[0], o1x2 = dim1[0] + o1x1,
			o1y1 = ofs1[1], o1y2 = dim1[1] + o1y1,
			o2x1 = ofs2[0], o2x2 = dim2[0] + o2x1,
			o2y1 = ofs2[1], o2y2 = dim2[1] + o2y1;
		if (tolerant) {
			return o2x1 <= o1x2 && o2x2 >= o1x1 && o2y1 <= o1y2 && o2y2 >= o1y1
				&& o1x2 - o2x1 > tolerant && o2x2 - o1x1 > tolerant
				&& o1y2 - o2y1 > tolerant && o2y2 - o1y1 > tolerant;
		} else
			return o2x1 <= o1x2 && o2x2 >= o1x1 && o2y1 <= o1y2 && o2y2 >= o1y1;
	},

	/**
	 * Clears the current selection in the browser window.
	 *
	 * Notice: {@link JQZK.setSelectionRange} is used for the input-type elements, while
	 * this method is applied to the whole browser window.
	 * @returns whether it is cleared successfully
	 * @see {@link JQZK.setSelectionRange}
	 * @see {@link JQZK.enableSelection}
	 * @see {@link JQZK.disableSelection}
	 */
	clearSelection(): boolean {
		try {
			const sel = window.getSelection();
			// eslint-disable-next-line zk/noNull
			if (zk.webkit) sel?.collapse(null);
			else sel?.removeAllRanges();

			return true;
		} catch (e) {
			return false;
		}
	},
	/**
	 * Filters out the styles that are not related to text. Only these styles, and those
	 * specified in `plus`, are kept: `font-family`, `font-size`, `font-weight`,
	 * `font-style`, `letter-spacing`, `word-spacing`, `line-height`, `white-space`,
	 * `text-align`, `text-decoration`, `text-indent`, `text-shadow`, `text-transform`,
	 * `text-overflow`, `direction`, `color`, `background-color` and `background`.
	 * The names must be lowercase and hyphenated; the `font` shorthand is dropped.
	 * @param style - the style, either a CSS string (such as `width:10px;color:red`) or a
	 * map of style names and values
	 * @param plus - the names of additional styles to keep
	 * @returns the filtered style, in the same form as `style` (a string ends with `;`)
	 */
	filterTextStyle(style: Record<string, string> | string, plus?: string[]): Record<string, string> | string {
		if (typeof style == 'string') {
			let ts = '';
			if (style)
				for (var j = 0, k = 0; k >= 0; j = k + 1) {
					k = style.indexOf(';', j);
					var s = k >= 0 ? style.substring(j, k) : style.substring(j),
						l = s.indexOf(':'),
						nm = l < 0 ? s.trim() : s.substring(0, l).trim();
					if (nm && (_txtStyles.$contains(nm)
					|| _txtStyles2.$contains(nm)
					|| (plus && plus.$contains(nm))))
						ts += s + ';';
				}
			return ts;
		}

		const ts: Record<string, string> = {};
		for (var nm in style)
			if (_txtStyles.$contains(nm) || _txtStyles2.$contains(nm)
			|| (plus && plus.$contains(nm)))
				ts[nm] = style[nm];
		return ts;
	},

	/**
	 * Parses a string-type CSS style into a map of names and values of styles.
	 * It is usually used with `jq.css(map)` to update the CSS style of an element.
	 * @param style - the style to parse
	 * @returns a map of styles (name, value)
	 */
	parseStyle(style: string): Record<string, string> {
		var map = {};
		if (style) {
			var dummy = document.createElement('div');
			dummy.setAttribute('style', style);
			var dummyStyle = dummy.style;
			for (let i = 0, length = dummyStyle.length; i < length; i++) {
				var nm = dummyStyle[i];
				map[nm] = dummyStyle.getPropertyValue(nm);
			}
		}
		return map;
	},

	/**
	 * Creates an `IFRAME` element with the specified ID, src and style, and appends it to
	 * `document.body`. The ID is also used as its name.
	 * @param id - ID (required)
	 * @param src - the source URL. If omitted, {@link JQZK.src0} (an empty one) is
	 * assumed.
	 * @param style - the CSS style. `display:none` if omitted.
	 * @returns the iframe element
	 */
	newFrame(id: string, src?: string, style?: string): HTMLIFrameElement {
		if (!src) src = zjq.src0;
			//IE: prevent secure/nonsecure warning with HTTPS

		var html = '<iframe id="' + zUtl.encodeXMLAttribute(id) + '" name="' + zUtl.encodeXMLAttribute(id)
			+ '" src="' + zUtl.encodeXMLAttribute(src) + '"';
		if (style == null) style = 'display:none';
		html += ' style="' + zUtl.encodeXMLAttribute(style) + '"></iframe>';
		// DOMPurify drops an iframe unless the tag is allowed; it still checks the src
		jq(document.body).append(DOMPurify.sanitize(html, {ADD_TAGS: ['iframe']}));
		return zk(id).jq[0] as HTMLIFrameElement;
	},
	/**
	 * Creates a stackup (actually, an `IFRAME`) that makes an element (with
	 * `position:absolute`) shown above others. It is used to solve the layer issues of
	 * the browser, such as a PDF iframe above any other DOM element.
	 *
	 * Notice that you usually have to call {@link JQZK.makeVParent} before calling this,
	 * since a DIV with the relative or absolute position will crop the child element. In
	 * other words, you have to make the element the top-level element before creating a
	 * stackup for it.
	 *
	 * To remove the stackup, call `remove` of jQuery.
	 * If you want to create a shadow, you don't need to access this method since
	 * {@link zk.eff.Shadow} has an option to create and maintain the stackup
	 * automatically.
	 * @param el - the element to retrieve the dimensions. If omitted, the stackup is not
	 * appended to the DOM tree.
	 * @param id - ID of the stackup (iframe). If omitted and `el` is specified, it is
	 * `el.id + '-ifrstk'`. If both `el` and `id` are omitted, `z_ifrstk` is assumed.
	 * @param anchor - where to insert the DOM element before (i.e., `anchor` will become
	 * the next sibling of the stackup, so `anchor` will be on top of the stackup if the
	 * z-index is the same). If omitted, `el` is assumed.
	 * @returns the stackup (the iframe)
	 */
	newStackup(el: HTMLElement | undefined, id: string, anchor?: Node): HTMLIFrameElement {
		el = jq(el || [], zk)[0];
		var ifr = document.createElement('iframe');
		ifr.id = id ?? (el ? el.id + '-ifrstk' : 'z_ifrstk');
		ifr.style.cssText = 'position:absolute;overflow:hidden;opacity:0;width:0;height:0;border:none;filter:alpha(opacity=0)';
		ifr.setAttribute('aria-hidden', 'true');
		ifr.tabIndex = -1;
		ifr.src = zjq.src0;
		if (el) {
			ifr.style.width = el.offsetWidth + 'px';
			ifr.style.height = el.offsetHeight + 'px';
			ifr.style.top = el.style.top;
			ifr.style.left = el.style.left;
			ifr.style.zIndex = el.style.zIndex;
			el.parentNode!.insertBefore(ifr, anchor || el);
		}
		return ifr;
	},
	/**
	 * Creates a hidden input element.
	 * @param nm - the name of the hidden input.
	 * @param val - the value of the hidden input.
	 * @param parent - the parent node to append to. Ignored if not specified.
	 * @returns the input element
	 */
	newHidden(nm: string, val: string, parent?: Node): HTMLInputElement {
		var inp = document.createElement('input');
		inp.type = 'hidden';
		inp.name = nm;
		inp.value = val;
		if (parent) parent.appendChild(inp);
		return inp;
	},

	/**
	 * Gets the head element of this document (the document element if there is none).
	 * @returns the head element
	 * @since 5.0.1
	 */
	head(): HTMLElement | undefined {
		return document.getElementsByTagName('head')[0] || document.documentElement;
	},

	/**
	 * It is the same as `window.confirm`, except it sets {@link zk.alerting} so widgets
	 * know to ignore `onblur` (since the focus will be back later).
	 *
	 * It is strongly suggested to use this method instead of `window.confirm`.
	 * @param msg - the message to show
	 * @returns whether the Yes button is pressed
	 */
	confirm(msg: string): boolean {
		zk.alerting = true;
		try {
			return confirm(msg); // eslint-disable-line no-alert
		} finally {
			try {
				zk.alerting = false;
			} catch (e) {
				zk.debugLog((e as Error).message ?? e);
			} //doc might be unloaded
		}
	},
	/**
	 * Shows up a message.
	 *
	 * If `opts.mode` is `os`, this method is the same as `window.alert`, except it sets
	 * {@link zk.alerting}, so widgets (particularly input widgets) know to ignore
	 * `onblur` (since the focus will be back later). It is strongly suggested to use this
	 * method instead of `window.alert`.
	 *
	 * If `opts` is omitted or `opts.mode` is not `os`, it is similar to
	 * `org.zkoss.zul.Messagebox.show()` at the server. This version of the method always
	 * uses `window.alert` and ignores `opts`; the `zul` module replaces it with the one
	 * that honors the options, which shows the message in a window. If a message window
	 * is already shown, the message is appended to it.
	 * @example
	 * Show messages.
	 * ```ts
	 * jq.alert('Hi');
	 * jq.alert('This is a popup message box', {mode:'popup', icon: 'ERROR'});
	 * jq.alert('With listener', {
	 *   button : {
	 *     YES: function () {jq.alert('Yes clicked')},
	 *     NO: function () {jq.alert('No clicked')}
	 *   }
	 * });
	 * ```
	 * @param msg - the message to show
	 * @param opts - the options, in the `zul` version:
	 *
	 * - `icon`: the icon to display: `QUESTION`, `EXCLAMATION`, `INFORMATION`, `ERROR`
	 * or `NONE`. Default: `INFORMATION`.
	 * - `mode`: the window mode to use: `os`, `overlapped`, `popup` or `modal`.
	 * Default: `modal`.
	 * - `title`: the title of the message box. Default: `zk.appName` (`ZK`).
	 * - `desktop`: the {@link zk.Desktop} the message box belongs to. Default: the
	 * current desktop. You rarely need to specify it.
	 * - `button`: a map from a button name to the function to execute when the button
	 * is clicked. Default: only `OK` if omitted or empty.
	 *
	 * The label of a button is `msgzul[name.toUpperCase()]||name`. Localized labels
	 * include OK, Cancel, Yes, No, Retry, Abort, Ignore and Reload; you can add your
	 * own labels by putting them to `msgzul`. A button whose name is one of these
	 * (case-insensitive) carries the CSS class `z-messagebox-button-` plus the name in
	 * lower case, e.g. `z-messagebox-button-cancel`; a button with any other name
	 * carries no such class.
	 */
	alert(msg: string, opts?: zk.AlertOptions): void {
		zk.alerting = true;
		try {
			alert(msg); // eslint-disable-line no-alert
		} finally {
			try {
				zk.alerting = false;
			} catch (e) {
				zk.debugLog((e as Error).message ?? e);
			} //doc might be unloaded
		}
	},
	/**
	 * Registers an object for the `zsync` invocation.
	 * @example
	 * Register an object.
	 * ```ts
	 * jq.onzsync(obj1);
	 * ```
	 * @param obj - the object to register
	 * @see {@link zsync}
	 * @see {@link unzsync}
	 * @since 5.0.1
	 */
	onzsync(obj: ZSyncObject): void {
		_zsyncs.unshift(obj);
	},
	/**
	 * Unregisters an object for the `zsync` invocation.
	 * @example
	 * Unregister an object.
	 * ```ts
	 * jq.unzsync(obj1);
	 * ```
	 * @param obj - the object to unregister
	 * @see {@link zsync}
	 * @see {@link onzsync}
	 * @since 5.0.1
	 */
	unzsync(obj: ZSyncObject): void {
		_zsyncs.$remove(obj);
	},
	/**
	 * Invokes the `zsync` method of the registered objects, 50 milliseconds later (the
	 * call is skipped if another `zsync` is requested in the meantime).
	 *
	 * `zsync` is called automatically when {@link zWatch} fires `onSize`, `onShow` or
	 * `onHide`. It is useful if you have a DOM element whose position is absolute. Then,
	 * if you register the widget, the widget's `zsync` method will be called when some
	 * widget becomes visible, is added and so on.
	 *
	 * For example, {@link zul.wnd.Window} uses a DIV to simulate the shadow in Firefox,
	 * then it can register itself in {@link zk.Widget.bind_} and then synchronize the
	 * position and size of the shadow (DIV) in `zsync` as follows.
	 * @example
	 * Register in `bind_`, and unregister in `unbind_`.
	 * ```ts
	 * bind_() {
	 *   if (zk.ff) jq.onzsync(this); //register
	 *   // ...
	 * },
	 * unbind_() {
	 *   if (zk.ff) jq.unzsync(this); //unregister
	 *   // ...
	 * },
	 * zsync() {
	 *   this._syncShadow(); //synchronize shadow
	 *   // ...
	 * }
	 * ```
	 * Notice that it is better not to use the absolute position for any child element, so
	 * the browser will maintain the position for you. After all, it runs faster and
	 * `zsync` won't be called if some 3rd-party library is used to create DOM element
	 * directly (without ZK).
	 * @param org - the object that causes the synchronization, which is passed to `zsync`
	 * @see {@link onzsync}
	 * @see {@link unzsync}
	 */
	zsync(org: zk.Object): void {
		++_pendzsync;
		setTimeout(function () {_zsync(org);}, 50);
	},

	/**
	 * Moves the focus out of any element.
	 *
	 * Notice that you cannot simply use `jq(window).focus()` or `zk(window).focus()`,
	 * since it has no effect for browsers other than IE.
	 * @since 5.0.1
	 */
	focusOut(): void {
		var a = jq('#z_focusOut')[0];
		if (!a) {
			// for Chrome and Safari, we can't set "display:none;"
			jq(document.body).append(/*safe*/ '<a href="javascript:;" style="position:absolute;'
					+ 'left:' + jq.px(zk.clickPointer[0]) + ';top:' + jq.px(zk.clickPointer[1])
					+ ';" id="z_focusOut"/>');
			a = jq('#z_focusOut')[0];
		}
		a.focus();
		setTimeout(function () {jq(a).remove();}, 500);
	},

	/** @internal */
	_syncScroll: <Record<string, zk.Widget>> {},
	/**
	 * Registers a widget for the `doSyncScroll` invocation (it is registered only once).
	 * @example
	 * Register a widget.
	 * ```ts
	 * jq.onSyncScroll(wgt);
	 * ```
	 * @param wgt - the widget to register
	 * @see {@link doSyncScroll}
	 * @see {@link unSyncScroll}
	 * @since 6.5.0
	 */
	onSyncScroll(wgt: zk.Widget): void {
		var sync = this._syncScroll;
		if (!sync[wgt.uuid])
			sync[wgt.uuid] = wgt;
	},
	/**
	 * Invokes the `doResizeScroll_` method of the registered widgets, and then clears the
	 * registration.
	 *
	 * It is called automatically when {@link zWatch} fires `onResponse`. It is useful
	 * if you have a widget that uses `zul.Scrollbar`. Then, if you register the widget,
	 * its `doResizeScroll_` method will be called after a response that makes the widget
	 * add/remove/hide/show its child widget.
	 * @see {@link onSyncScroll}
	 * @see {@link unSyncScroll}
	 * @since 6.5.0
	 */
	doSyncScroll(): void {
		var sync = this._syncScroll;
		for (var id in sync) {
			sync[id].doResizeScroll_();
		}
		this._syncScroll = {};
	},
	/**
	 * Unregisters a widget for the `doSyncScroll` invocation.
	 * @example
	 * Unregister a widget.
	 * ```ts
	 * jq.unSyncScroll(wgt);
	 * ```
	 * @param wgt - the widget to unregister
	 * @see {@link doSyncScroll}
	 * @see {@link onSyncScroll}
	 * @since 6.5.0
	 */
	unSyncScroll(wgt: zk.Widget): void {
		delete this._syncScroll[wgt.uuid];
	}
});

/** @class jq.Event
 * A DOM event.
 */
/**
 * The meta information of a DOM event.
 */
export interface EventMetaData {
	/** Whether the Alt key is pressed. It is absent if not. */
	altKey?: boolean;
	/** Whether the Ctrl key is pressed. It is absent if not. */
	ctrlKey?: boolean;
	/** Whether the Shift key is pressed. It is absent if not. */
	shiftKey?: boolean;
	/** Whether the Meta key is pressed. It is absent if not. */
	metaKey?: boolean;
	/** The mouse button or the key code of the event (0 if unknown). */
	which: number;
}
/**
 * The mouse information of a DOM event, plus the meta information.
 */
export interface EventMouseData extends EventMetaData {
	/** The X coordinate relative to the document. */
	pageX: number | undefined;
	/** The Y coordinate relative to the document. */
	pageY: number | undefined;
}
/**
 * The key information of a DOM event, plus the meta information.
 */
export interface EventKeyData extends EventMetaData {
	/** The key code of the event. */
	keyCode: string | number | undefined;
	/** The character code of the event. */
	charCode: number | undefined;
	/** The value of `KeyboardEvent.key`, normalized to the standard key names. */
	key: string | undefined;
}
function _metaDataOf(src: Partial<EventMetaData>): EventMetaData {
	var inf: EventMetaData = {
		which: src.which || 0
	};
	if (src.altKey) inf.altKey = true;
	if (src.ctrlKey) inf.ctrlKey = true;
	if (src.shiftKey) inf.shiftKey = true;
	if (src.metaKey) inf.metaKey = true;
	return inf;
}
/** @internal */
export const _JQEvent = {
	/**
	 * Stops the event propagation and prevents the default action of the event.
	 */
	stop(this: JQuery.Event): void {
		this.preventDefault();
		this.stopPropagation();
	},
	/**
	 * Gets the mouse information of a DOM event.
	 * @returns the mouse information. The properties of the returned object include
	 * `pageX`, `pageY` and the meta information ({@link metaData}).
	 * @see {@link zk.Event.data}
	 */
	mouseData(this: JQuery.MouseEventBase): EventMouseData {
		return zk.copy({
			pageX: this.pageX, pageY: this.pageY
		}, this.metaData());
	},
	/**
	 * Gets the key information of a DOM event.
	 * @returns the key information. The properties of the returned object include
	 * `keyCode`, `charCode`, `key` and the meta information ({@link metaData}).
	 * @see {@link zk.Event.data}
	 */
	keyData(this: JQuery.KeyboardEventBase): EventKeyData {
		return zk.copy({
			keyCode: this.keyCode,
			charCode: this.charCode,
			key: this._keyDataKey()
			}, this.metaData());
	},
	/** @internal */
	_keyDataKey(this: JQuery.KeyboardEventBase): string {
		// Ref: https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent/key/Key_Values
		var key = this.originalEvent!.key;
		switch (key) {
			case 'Scroll': return 'ScrollLock';
			case 'Spacebar': return ' ';
			case 'Left': return 'ArrowLeft';
			case 'Right': return 'ArrowRight';
			case 'Up': return 'ArrowUp';
			case 'Down': return 'ArrowDown';
			case 'Del': return 'Delete';
			case 'Crsel': return 'CrSel';
			case 'Exsel': return 'ExSel';
			case 'Esc': return 'Escape';
			case 'App': return 'ContextMenu';
			case 'Nonconvert': return 'NonConvert';
			case 'MediaNextTrack': return 'MediaTrackNext';
			case 'MediaPreviousTrack': return 'MediaTrackPrevious';
			case 'FastFwd': return 'MediaFastForward';
			case 'VolumeUp': return 'AudioVolumeUp';
			case 'VolumeDown': return 'AudioVolumeDown';
			case 'VolumeMute': return 'AudioVolumeMute';
			case 'Live': return 'TV';
			case 'Zoom': return 'ZoomToggle';
			case 'SelectMedia':
			case 'MediaSelect':
				return 'LaunchMediaPlayer';
			case 'Decimal': return '.';
			case 'Multiply': return '*';
			case 'Add': return '+';
			case 'Divide': return '/';
			case 'Subtract': return '-';
			default: return key;
		}
	},
	/**
	 * Gets the meta information of a DOM event.
	 * @returns the meta information. The properties of the returned object include
	 * `which` and, if pressed, `altKey`, `ctrlKey`, `shiftKey` and `metaKey`.
	 * @see {@link zk.Event.data}
	 */
	metaData(this: JQuery.Event): EventMetaData {
		return _metaDataOf(this);
	}
};
zk.copy(jq.Event.prototype, _JQEvent);

/** @internal */
export const _JQEventStatic = {
	/**
	 * Fires a DOM event at an element. The event does not bubble and is not cancelable.
	 * @param el - the target element
	 * @param evtnm - the name of the event
	 */
	fire(el: HTMLElement, evtnm: string): void {
		var evt = document.createEvent('HTMLEvents');
		evt.initEvent(evtnm, false, false);
		el.dispatchEvent(evt);
	},
	/**
	 * Stops the event propagation of the specified event.
	 * It is usually used as the event listener, such as
	 * @example
	 * Stop the event of `mousemove`.
	 * ```ts
	 * jq(el).mousemove(jq.Event.stop)
	 * ```
	 * @param evt - the event.
	 */
	stop(evt: JQuery.Event): void {
		evt.stop();
	},
	/**
	 * Filters a map of data and keeps only the meta data: `which`, and `altKey`,
	 * `ctrlKey`, `shiftKey` and `metaKey` if they are true.
	 * @example
	 * The following returns `{which: 0, ctrlKey: true}`.
	 * ```ts
	 * jq.Event.filterMetaData({which: 0, some: 1, ctrlKey: true});
	 * ```
	 * @param data - a map of data. It is usually the value returned by {@link mouseData}
	 * or {@link metaData}.
	 * @returns the meta data
	 */
	filterMetaData(data: EventMetaData): EventMetaData {
		return _metaDataOf(data);
	},
	/**
	 * Converts a DOM event to a ZK event ({@link zk.Event}). The name of the ZK event
	 * is `on` plus the capitalized name of the DOM event; for example, `mousedown`
	 * becomes `onMouseDown` and `dblclick` becomes `onDoubleClick`. The data of a mouse
	 * event (or a click) is {@link mouseData}, and that of a key event is
	 * {@link keyData}.
	 * @param evt - the DOM event
	 * @param wgt - the target widget. It is used only if the widget cannot be resolved
	 * from the event (`zk.Widget.$(evt)`)
	 * @returns the ZK event
	 */
	zk(evt: JQuery.TriggeredEvent, wgt?: zk.Widget): zk.Event {
		var type = evt.type,
			target = zk.Widget.$(evt) ?? wgt,
			data;

		if (type.startsWith('mouse')) {
			if (type.length > 5)
				type = 'Mouse' + type.charAt(5).toUpperCase() + type.substring(6);
			data = (evt as JQuery.MouseEventBase).mouseData();
		} else if (type.startsWith('key')) {
			if (type.length > 3)
				type = 'Key' + type.charAt(3).toUpperCase() + type.substring(4);
			data = (evt as JQuery.KeyboardEventBase).keyData();
		} else if (type == 'dblclick') {
			data = (evt as JQuery.MouseEventBase).mouseData();
			type = 'DoubleClick';
		} else {
			if (type == 'click')
				data = (evt as JQuery.MouseEventBase).mouseData();
			type = type.charAt(0).toUpperCase() + type.substring(1);
		}
		return new zk.Event(target, 'on' + type, data, {}, evt);
	}
};
Object.assign(jq.Event, _JQEventStatic);
/**
 * The pending functions of {@link delayFunction}. The key is the UUID of a widget and
 * the value is the array of the functions waiting for it.
 */
// eslint-disable-next-line @typescript-eslint/no-restricted-types
export var delayQue: Record<string, Function[]> = {};
zk.delayQue = delayQue; //key is uuid, value is array of pending functions
/**
 * Executes a function related to the specified widget after a while, and
 * ensures the execution order: the functions of a widget run one by one in the order
 * they were added.
 * @param uuid - the UUID of the widget
 * @param func - the function to be executed
 * @param opts - the options. Allowed options:
 *
 * - `timeout`: the number of milliseconds to wait before executing the function.
 * Default: 50. It is ignored if other functions are already waiting for the widget.
 * - `urgent`: whether to execute the function as soon as possible, i.e., before the
 * functions that are already waiting.
 */
export function delayFunction(uuid: string, func: () => void, opts?: Partial<{ timeout: number; urgent: boolean }>): void {
	if (uuid && typeof func == 'function') {
		if (!opts)
			opts = {};
		var timeout = opts.timeout,
			urgent = opts.urgent,
			idQue = zk.delayQue[uuid];
		if (!idQue || !idQue.length) {
			zk.delayQue[uuid] = idQue = [func];
			setTimeout(function () {
				var pendFunc = idQue.shift();
				while (pendFunc) {
					pendFunc();
					pendFunc = idQue.shift();
				}
				// a function may have started a new queue for the same widget: that one stays
				if (zk.delayQue[uuid] == idQue)
					// eslint-disable-next-line @typescript-eslint/no-dynamic-delete
					delete zk.delayQue[uuid];
			}, Number(timeout) >= 0 ? timeout : 50);
		} else {
			if (urgent)
				idQue.splice(0, 0, func);
			else
				idQue.push(func);
		}
	}
}
zk.delayFunction = delayFunction;
zk.JQZK = JQZK;