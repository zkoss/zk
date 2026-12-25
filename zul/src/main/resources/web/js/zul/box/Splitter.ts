/* Splitter.ts

Purpose:

Description:

History:
	Sun Nov  9 17:15:35     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

export type Fl = [HTMLElement, string];
export interface SplitterDraggable extends zk.Draggable {
	run?: SplitterDraggable.Run;
}
declare namespace SplitterDraggable {
	export interface Run {
		prev?: HTMLTableRowElement;
		next?: HTMLTableRowElement;
		prevwgt?: zk.Widget;
		nextwgt?: zk.Widget;
		z_offset?: zk.Offset;
		z_point?: [number, number];
	}
}

function _setOpen(wgt: Splitter, open: boolean, opts?: {sendOnOpen?: boolean}): void {
	var colps = wgt.getCollapse();
	if (!colps || 'none' == colps) return;

	var nd = wgt.$n_('chdex'),
		vert = wgt.isVertical(),
		before = colps == 'before',
		sib = before ? Splitter._prev(nd) : Splitter._next(nd),
		sibwgt = zk.Widget.$<Splitter>(sib)!,
		fd = vert ? 'height' as const : 'width' as const,
		diff = 0;
	if (sib) {
		if (!open)
			zWatch.fireDown('onHide', sibwgt);

		sibwgt.setDomVisible_(sib, open);
		sibwgt.parent._fixChildDomVisible(sibwgt, open);

		var c = vert && sib.cells.length ? sib.cells[0] : sib;
		diff = zk.parseInt(c.style[fd]);
		if (!before && sibwgt && !sibwgt.nextSibling) {
			var sp = wgt.$n('chdex2');
			if (sp) {
				sp.style.display = open ? '' : 'none';
				diff += zk.parseInt(sp.style[fd]);
			}
		}
	}

	var sib2 = before ? Splitter._next(nd) : Splitter._prev(nd);
	if (sib2) {
		var c = vert && sib2.cells.length ? sib2.cells[0] : sib2,
			sz = c.style[fd];
		//ZK-1879: set width only if it has width originally
		if (sz && sz.includes('px')) {
			diff = zk.parseInt(c.style[fd]) + (open ? -diff : diff);
			if (diff < 0) diff = 0;
			c.style[fd] = diff + 'px';
		}
	}
	if (sib && open)
		zUtl.fireShown(sibwgt);
	if (sib2)
		zUtl.fireSized(zk.Widget.$(sib2)!, -1); //no beforeSize

	wgt._fixNSDomClass();
	wgt._fixbtn();
	wgt._fixszAll();

	if (!opts || opts.sendOnOpen)
		wgt.fire('onOpen', {open: open});
		//if fromServer, opts is true
}
/**
 * An element which should appear before or after an element inside a box
 * ({@link Box}, such as `vbox` and `hbox`).
 *
 * When the splitter is dragged, the sibling elements of the splitter are
 * resized. If {@link getCollapse} is not `none`, a grippy is placed
 * inside the splitter, and one sibling element of the splitter is collapsed
 * when the grippy is clicked.
 *
 * The default {@link getZclass} is `z-splitter`.
 *
 * Events: `onOpen`, sent to the server when the user opens or collapses the splitter.
 * @deprecated As of release 10.3.0, use `zkmax.layout.Splitlayout` instead.
 */
@zk.WrapClass('zul.box.Splitter')
export class Splitter extends zul.Widget {
	override parent!: zul.box.Box;
	/** @internal */
	_collapse = 'none';
	/** @internal */
	_open = true;
	/** @internal */
	_drag0?: zk.Draggable;
	/** @internal */
	_shallClose?: boolean;

	/**
	 * Opens or collapses the splitter.
	 * Meaningful only if {@link getCollapse} is not `"none"`. The sibling widget is
	 * shown or hidden at once if the splitter is bound to the desktop.
	 * @param open - `true` to open the splitter, `false` to collapse it
	 * @param opts - the `onOpen` event is sent to the server unless `opts` is given
	 * without `sendOnOpen` (the update from the server passes `true`); set `force`
	 * to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isOpen
	 */
	setOpen(open: boolean, opts?: Record<string, boolean>): this {
		const o = this._open;
		this._open = open;

		if (o !== open || opts?.force) {
			if (this.desktop)
				_setOpen(this, open, opts);
		}

		return this;
	}

	/**
	 * Returns whether it is open (i.e., not collapsed).
	 * Meaningful only if {@link getCollapse} is not `"none"`.
	 * @returns `true` if the splitter is open
	 * @defaultValue `true`
	 */
	isOpen(): boolean {
		return this._open;
	}

	/**
	 * Returns if the orientation of this splitter is vertical, i.e., the same as its
	 * parent box. It is `true` if this splitter has no parent.
	 * @returns `true` if the orientation is vertical
	 */
	isVertical(): boolean {
		var p = this.parent;
		return !p || p.isVertical();
	}

	/**
	 * Returns the orientation of the splitter.
	 * It is the same as the parent's orientation ({@link Box.getOrient}), or
	 * `"vertical"` if this splitter has no parent.
	 * @returns `"horizontal"` or `"vertical"`
	 */
	getOrient(): string {
		var p = this.parent;
		return p ? p.getOrient() : 'vertical';
	}

	/**
	 * Returns which side of the splitter is collapsed when its grippy
	 * is clicked. If it is `"none"`, the splitter will not cause a collapse.
	 * If it is collapsed, {@link isOpen} returns `false`.
	 *
	 * - `none`: no collapsing occurs.
	 * - `before`: when the grippy is clicked, the element immediately
	 *   before the splitter in the same parent is collapsed so that
	 *   its width or height is 0.
	 * - `after`: when the grippy is clicked, the element immediately
	 *   after the splitter in the same parent is collapsed so that
	 *   its width or height is 0.
	 *
	 * You don't have to put a so-called grippy component as a child of the
	 * splitter. Any value other than `"none"` and `"before"` collapses the element
	 * after the splitter; unlike the server, the client does not validate it.
	 * @returns `"none"`, `"before"` or `"after"`
	 * @defaultValue `"none"`
	 */
	getCollapse(): string {
		return this._collapse;
	}

	/**
	 * Sets which side of the splitter is collapsed when its grippy
	 * is clicked. When bound, the grippy button and the DOM are updated at once.
	 * The open or collapsed state is kept, without sending `onOpen`.
	 * @param collapse - one of `"none"`, `"before"` and `"after"`
	 * @returns this widget
	 * @see getCollapse
	 */
	setCollapse(collapse: string): this {
		if (this._collapse != collapse) {
			var bOpen = this._open;
			if (!bOpen)
				this.setOpen(true, {sendOnOpen: false}); //bug 1939263

			this._collapse = collapse;
			if (this.desktop) {
				this._fixbtn();
				this._fixsz();
			}

			if (!bOpen)
				this.setOpen(false, {sendOnOpen: false});
		}
		return this;
	}

	/**
	 * Adds the style class `z-splitter-vertical` or `z-splitter-horizontal`
	 * according to {@link getOrient}, unless the zclass is excluded.
	 * @protected
	 */
	override domClass_(no?: Partial<zk.DomClassOptions>): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			sc += ' ' + this.$s('vertical' == this.getOrient() ? 'vertical' : 'horizontal');
		}
		return sc;
	}

	override setZclass(zclass: string): this {
		super.setZclass(zclass);
		if (this.desktop)
			this._fixDomClass(true);
		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		var box = this.parent;
		if (box && !box._splitterKid) box._bindWatch();

		zWatch.listen({onSize: this, beforeSize: this});

		this._fixDomClass();
			//Bug 1921830: if spiltter is invalidated...

		var node = this.$n()!;

		if (!this.$weave) {
			var $btn = jq(this.$n('btn'));
			$btn.on('click', Splitter.onclick);
		}

		this._fixbtn();

		this._drag0 = new zk.Draggable(this, node, {
			constraint: this.getOrient(),
			ignoredrag: Splitter._ignoresizing,
			ghosting: Splitter._ghostsizing,
			overlay: true,
			zIndex: '12000',
			initSensitivity: 0,
			snap: Splitter._snap,
			endeffect: Splitter._endDrag});

		this._shallClose = !this._open;
			//3086452: we have to close it after onSize
			//3077716: next sibling is not bound yet
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onSize: this, beforeSize: this});

		const btn = this.$n('btn');
		if (btn) {
			jq(btn).off('click', Splitter.onclick);
		}

		this._drag0!.destroy();
		this._drag0 = undefined;
		super.unbind_(skipper, after, keepRod);
	}

	/* Fixed DOM class for the enclosing TR/TD tag. */
	/** @internal */
	_fixDomClass(inner?: boolean): void {
		var node = this.$n()!,
			p = node.parentNode;
		if (p) {
			var vert = this.isVertical();
			if (vert) p = p.parentNode; //TR
			if (p && (p as HTMLElement).id.endsWith('chdex')) {
				(p as HTMLElement).className = this.$s('outer');
			}
		}
		if (inner) this._fixbtn();
	}

	/** @internal */
	_fixNSDomClass(): void {
		jq(this.$n())[this._open ? 'removeClass' : 'addClass'](this.$s('nosplitter'));
	}

	/** @internal */
	_fixbtn(): void {
		var $btn = jq(this.$n('btn')),
			$icon = jq(this.$n('icon')),
			colps = this.getCollapse();
		if (!colps || 'none' == colps) {
			$btn.addClass(this.$s('button-disabled'));
			$icon.hide();
		} else {
			var before = colps == 'before';
			if (!this._open) before = !before;

			if (this.isVertical()) {
				jq(this.$n('icon')).removeClass(before ? 'z-icon-caret-down' : 'z-icon-caret-up')
					.addClass(before ? 'z-icon-caret-up' : 'z-icon-caret-down');
			} else {
				jq(this.$n('icon')).removeClass(before ? 'z-icon-caret-right' : 'z-icon-caret-left')
					.addClass(before ? 'z-icon-caret-left' : 'z-icon-caret-right');
			}
			$btn.removeClass(this.$s('button-disabled'));
			$icon.show();
		}
	}

	/** @internal */
	setBtnPos_(btnPos?: boolean): void {
		var btn = this.$n('btn')!,
			node = this.$n()!;
		if (btnPos)
			btn.style.marginLeft = ((node.offsetWidth - btn.offsetWidth) / 2) + 'px';
		else
			btn.style.marginTop = ((node.offsetHeight - btn.offsetHeight) / 2) + 'px';
	}

	/** @internal */
	_fixsz(): void {
		if (!this.isRealVisible()) return;

		var node = this.$n()!, pn = node.parentNode;
		if (pn) {
			// B85-ZK-3516: remove width of parent node
			(pn as HTMLElement).style.width = '';

			if (this.isVertical()) {
				node.style.width = '100%'; // Sandbox-Splitter: the width should be same as parent
				this.setBtnPos_(true);
			} else {
				node.style.height = (zk.webkit ? (pn.parentNode as HTMLElement).clientHeight : (pn as HTMLElement).clientHeight) + 'px';
					//Bug 1916332: TR's clientHeight is correct (not TD's) in Safari
				this.setBtnPos_();
			}
		}

		if (this._shallClose) { //set in bind_
			delete this._shallClose;
			_setOpen(this, false, {sendOnOpen: false});
		}
	}

	/**
	 * Fixes the size and the grippy position of the splitter, and collapses it if it
	 * was bound closed.
	 */
	override onSize(): void {
		this._fixsz();
	}

	/**
	 * Clears the size and the grippy position fixed by {@link onSize}, before this
	 * widget is resized.
	 */
	beforeSize(): void {
		this.$n()!.style[this.isVertical() ? 'width' : 'height'] = '';
		this.$n('btn')!.style[this.isVertical() ? 'margin-left' : 'margin-top'] = '';
	}

	/** @internal */
	_fixszAll(): void {
		//1. find the topmost box
		var box: zk.Widget | undefined;
		for (var p: undefined | zk.Widget = this; p = p.parent;)
			if (p instanceof zul.box.Box)
				box = p;

		if (box) Splitter._fixKidSplts(box);
		else this._fixsz();
	}

	/**
	 * The click listener of the grippy: it opens or collapses the splitter, unless
	 * {@link getCollapse} is `"none"`.
	 * @param evt - the click event of the grippy
	 */
	static onclick(evt: JQuery.Event): void {
		var wgt = zk.Widget.$<Splitter>(evt)!,
			colps = wgt.getCollapse();
		if (!colps || 'none' == colps) return;
		wgt.setOpen(!wgt._open);
	}

	//drag
	/** @internal */
	static _ignoresizing(draggable: SplitterDraggable, pointer: zk.Offset, evt: zk.Event): boolean {
		var wgt = draggable.control as Splitter;
		if (!wgt._open || wgt.$n('icon') == evt.domTarget) return true;

		var run: SplitterDraggable.Run = draggable.run = {},
			node = wgt.$n(),
			nd = wgt.$n('chdex')!;
		run.prev = Splitter._prev(nd);
		run.next = Splitter._next(nd);
		if (!run.prev || !run.next) return true; // splitter as first or last child
		run.prevwgt = wgt.previousSibling;
		run.nextwgt = wgt.nextSibling;
		run.z_offset = zk(node).cmOffset();
		return false;
	}

	/** @internal */
	static _ghostsizing(draggable: zk.Draggable, ofs: number[], evt: zk.Event): HTMLElement {
		var $node = zk(draggable.node!.parentNode);
		jq(document.body).append(/*safe*/
		'<div id="zk_ddghost" class="z-splitter-ghost" style="font-size:0;line-height:0;background:#AAA;position:absolute;top:'
			+ jq.px(ofs[1]) + ';left:' + jq.px(ofs[0]) + ';width:'
			+ jq.px($node.offsetWidth()) + ';height:' + jq.px($node.offsetHeight())
			+ ';"></div>');
		return jq('#zk_ddghost')[0];
	}

	/** @internal */
	static _endDrag(draggable: SplitterDraggable): void {
		var wgt = draggable.control as Splitter,
			vert = wgt.isVertical(),
			flInfo = Splitter._fixLayout(wgt),
			bfcolps = 'before' == wgt.getCollapse(),
			run = draggable.run!,
			diff: number,
			runNext: HTMLElement | undefined = run.next,
			runPrev: HTMLElement | undefined = run.prev;

		if (vert) {
			diff = run.z_point![1];

			//We adjust height of TD if vert
			if (run.next && run.next.cells.length) runNext = run.next.cells[0];
			if (run.prev && run.prev.cells.length) runPrev = run.prev.cells[0];
		} else {
			diff = run.z_point![0];
		}
		//B70-ZK-2514: make runNext always the same block with the dragging direction, ex. drag to up, up is runNext
		var runNextWgt = run.nextwgt, runPrevWgt = run.prevwgt;
		if (diff < 0) {
			// Swap `runNext` and `runPrev`. Unfortunately, ie11 doesn't support *destructuring assignment*.
			const tmp = runNext;
			runNext = runPrev;
			runPrev = tmp;

			diff = -diff;
			bfcolps = !bfcolps;
		}

		if (!diff) return;


		//B70-ZK-2514: assign fd to each block separately and count on clientFd in the end
		if (runNext && runPrev)
			Splitter._doDragEndResize(vert, [runNextWgt, runPrevWgt], runPrev, runNext, diff, bfcolps);

		Splitter._unfixLayout(flInfo);
			//Stange (not know the cause yet): we have to put it
			//befor _fixszAll and after onSize

		wgt._fixszAll();
			//fix all splitter's size because table might be with %
		draggable.run = undefined;//free memory
	}

	/** @internal */
	static _doDragEndResize(
		vert: boolean,
		wgts: [zk.Widget | undefined, zk.Widget | undefined], // loop requires exactly 2 elements
		runPrev: HTMLElement,
		runNext: HTMLElement,
		diff: number,
		bfcolps: boolean
	): void {
		var upperFdArr: string[] = [],
			hflexReset: boolean[] = [],
			vflexReset: boolean[] = [],
			fdArr = ['width', 'height'] as const;

		for (var i = 0; i < 2; i++) {
			upperFdArr[i] = fdArr[i].charAt(0).toUpperCase() + fdArr[i].slice(1);
		}
		var upperFd = vert ? upperFdArr[1] : upperFdArr[0],
			s = runNext['client' + upperFd] as number,
			s2 = runPrev['client' + upperFd] as number,
			totalFd = s + s2;

		//F70-ZK-112: clear flex once splitter is moved, that is, make splitter resizeable
		for (var i = 0, w: zk.Widget | undefined; i < 2; i++) {
			if (w = wgts[i]) {
				if (w.getHflex()) {
					w.setHflex('false');
					hflexReset[i] = true;
				}
				if (w.getVflex()) {
					w.setVflex('false');
					vflexReset[i] = true;
				}
				zWatch.fireDown('_preBeforeSizeReadOnly', w);
				zWatch.fireDown('beforeSize', w);
			}
		}

		s -= diff;
		if (s < 0) s = 0;
		var minusS = totalFd - s,
			fd = vert ? fdArr[1] : fdArr[0];
		runNext.style[fd] = s + 'px';
		runPrev.style[fd] = minusS + 'px';

		if (!bfcolps)
			runNext.style.overflow = 'hidden';
		else
			runPrev.style.overflow = 'hidden';

		for (var i = 0, w: zk.Widget | undefined; i < 2; i++) {
			w = wgts[i];
			if (w && hflexReset[i]) {
				// eslint-disable-next-line @typescript-eslint/no-unsafe-call
				w['set' + upperFdArr[0]]('100%');
			}
			if (w && vflexReset[i]) {
				// eslint-disable-next-line @typescript-eslint/no-unsafe-call
				w['set' + upperFdArr[1]]('100%');
			}
			if (w) {
				zUtl.fireSized(w, -1); //no beforeSize
			}
		}

		var nextClientFd = runNext['client' + upperFd] as number,
			prevClientFd = totalFd - nextClientFd;
		if (nextClientFd != s)
			runNext.style[fd] = nextClientFd + 'px';
		if (prevClientFd != minusS)
			runPrev.style[fd] = prevClientFd + 'px';
	}

	/** @internal */
	static _snap(draggable: SplitterDraggable, pos: zk.Offset): zk.Offset {
		var run = draggable.run as Required<SplitterDraggable.Run>,
			wgt = draggable.control as Splitter,
			x = pos[0], y = pos[1];
		if (wgt.isVertical()) {
			if (y <= run.z_offset[1] - run.prev.offsetHeight) {
				y = run.z_offset[1] - run.prev.offsetHeight;
			} else {
				var max = run.z_offset[1] + run.next.offsetHeight - wgt.$n()!.offsetHeight;
				if (y > max) y = max;
			}
		} else {
			if (x <= run.z_offset[0] - run.prev.offsetWidth) {
				x = run.z_offset[0] - run.prev.offsetWidth;
			} else {
				var max = run.z_offset[0] + run.next.offsetWidth - wgt.$n()!.offsetWidth;
				if (x > max) x = max;
			}
		}
		run.z_point = [x - run.z_offset[0], y - run.z_offset[1]];

		return [x, y];
	}

	/** @internal */
	static _next(n: HTMLElement): HTMLTableRowElement | undefined {
		return jq(n).next().next()[0] as HTMLTableRowElement | undefined;
	}

	/** @internal */
	static _prev(n: HTMLElement): HTMLTableRowElement | undefined {
		return jq(n).prev().prev()[0] as HTMLTableRowElement | undefined;
	}

	/** @internal */
	static _fixKidSplts(wgt?: zk.Widget): void {
		if (wgt && wgt.isVisible()) { //n might not be an element
			if (wgt instanceof Splitter)
				wgt._fixsz();

			for (wgt = wgt.firstChild; wgt; wgt = wgt.nextSibling)
				Splitter._fixKidSplts(wgt);
		}
	}

	/** @internal */
	static _fixLayout(wgt: zk.Widget): Fl | false | undefined {
		if (!zk.opera) {
			return false;
		}
		var box = wgt.parent!.$n()!;
		if (box.style.tableLayout != 'fixed') {
			var fl: Fl = [box, box.style.tableLayout];
			box.style.tableLayout = 'fixed';
			return fl;
		}
		return undefined;
	}

	/** @internal */
	static _unfixLayout(fl: Fl | false | undefined): false | undefined {
		if (!zk.opera) {
			return false;
		}
		if (fl) fl[0].style.tableLayout = fl[1];
		return undefined;
	}
}
