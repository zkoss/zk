/* Bandbox.ts

	Purpose:

	Description:

	History:
		Tue Mar 31 14:17:28     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A band box. A band box consists of an input box ({@link Textbox}) and
 * a popup window {@link Bandpopup}.
 * It is similar to {@link Combobox} except the popup window could have
 * any kind of children. For example, you could place a textbox in
 * the popup to let user search particular items.
 *
 * @remarks
 * The popup is the first child ({@link Bandpopup}). Without it, {@link open} opens
 * nothing, though it still sends `onOpen` if asked to. The widget sends `onOpen` to
 * the server when the user opens or closes the popup, if the server listens to it,
 * so the application can create the content of the popup on demand.
 *
 * @defaultValue {@link getZclass}: z-bandbox.
 */
@zk.WrapClass('zul.inp.Bandbox')
export class Bandbox extends zul.inp.ComboWidget {
	override firstChild!: zul.inp.Bandpopup | undefined;
	override lastChild!: zul.inp.Bandpopup | undefined;
	/** @internal */
	override _iconSclass = 'z-icon-search';

	/**
	 * Returns the size of the popup: the min-flex size of the {@link Bandpopup}
	 * (plus the padding and border of the popup) when it has `hflex`/`vflex`
	 * `min`, otherwise its width and height.
	 * @param pp - the DOM element of the popup.
	 * @returns `[width, height]`; `'auto'` for a side that is not specified.
	 */
	override getPopupSize_(pp: HTMLElement): zul.inp.PopupSize {
		var bp = this.firstChild, //bandpopup
			w, h;
		if (bp) {
			w = bp._hflex == 'min' && bp._hflexsz ? jq.px0(bp._hflexsz + zk(pp).padBorderWidth()) : bp.getWidth();
			h = bp._vflex == 'min' && bp._vflexsz ? jq.px0(bp._vflexsz + zk(pp).padBorderHeight()) : bp.getHeight();
		}
		return [w || 'auto', h || 'auto'];
	}

	/**
	 * Returns the DOM element that holds the children: the popup, or the root
	 * element if the popup is not rendered.
	 * @returns the DOM element for the children.
	 */
	override getCaveNode(): HTMLElement | undefined {
		return this.$n('pp') ?? this.$n();
	}

	/**
	 * Renders the popup, a `dialog` that holds the {@link Bandpopup} (and its siblings
	 * rendered after it) and is labelled by it.
	 * @param out - an array of HTML fragments.
	 */
	override redrawpp_(out: string[]): void {
		var fc = this.firstChild;
		out.push('<div id="', this.uuid, '-pp" class="', this.$s('popup'),
		// tabindex=0 to prevent a11y scrollable popup issue, see https://dequeuniversity.com/rules/axe/3.5/scrollable-region-focusable?application=AxeChrome
		'" style="display:none" role="dialog" aria-labelledby="' + (fc ? /*safe*/ fc.uuid : '') + '" tabindex="0">');

		for (var w = fc; w; w = w.nextSibling)
			w.redraw(out);

		out.push('</div>');
	}

	/**
	 * Drops down the popup. If there is no {@link Bandpopup}, nothing is shown,
	 * but `onOpen` is still sent (if the server listens to it) when `opts.sendOnOpen`
	 * is set.
	 * @param opts - the options, see {@link ComboWidget.open}.
	 */
	override open(opts?: zul.inp.OpenOptions): void {
		if (!this.firstChild) {
			// ignore when <bandpopup> is absent, but event is still fired
			if (opts && opts.sendOnOpen)
				this.fire('onOpen', {open: true, value: this.getInputNode()!.value}, {rtags: {onOpen: 1}});
			return;
		}
		super.open(opts);
	}

	/**
	 * Fits the {@link Bandpopup} first if it has `hflex`/`vflex` `min`.
	 * @returns `true` if it has, so the popup size is queried again.
	 */
	override presize_(): boolean {
		var bp = this.firstChild;
		if (bp && (bp._hflex == 'min' || bp._vflex == 'min')) {
			zWatch.fireDown('onFitSize', bp, {reverse: true});
			return true;
		}
		return false;
	}

	/**
	 * Closes the popup on enter, only if the enter is pressed in the input, not in
	 * the children of the popup.
	 * @param evt - the key event.
	 */
	override enterPressed_(evt: zk.Event): void {
		//bug 3280506: do not close when children press enter.
		if (evt.domTarget == this.getInputNode())
			super.enterPressed_(evt);
	}

	override doKeyUp_(evt: zk.Event): void {
		//bug 3287082: do not fire onChanging when children typing.
		if (evt.domTarget == this.getInputNode())
			super.doKeyUp_(evt);
	}

	/** @internal */
	override _fixsz(ppofs: zul.inp.PopupSize): void {
		super._fixsz(ppofs);
		var pp = this.getPopupNode_()!,
			zkpp = zk(pp),
			ppfc = pp.firstChild as HTMLElement;
		if (ppofs[0].endsWith('%') || this.getPopupWidth()) {
			ppfc.style.width = '100%';
		} else if (ppofs[0] != 'auto') {
			pp.style.width = zkpp.revisedWidth(ppfc.offsetWidth + zkpp.padBorderWidth()) + 'px';
		}
	}

	override doFocus_(evt: zk.Event): void {
		var target = evt.domTarget;
		if (!(target != this.getInputNode() && target != this.$n('btn'))) super.doFocus_(evt);
	}
}