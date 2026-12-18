/* Treecell.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:39     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A treecell, a cell of a {@link Treerow}.
 *
 * In XUL, treecell cannot have any child, but ZUL allows it.
 * Thus, you could place any kind of children in it. They will be placed
 * right after the image and label.
 *
 * @defaultValue {@link getZclass}: z-treecell
 */
@zk.WrapClass('zul.sel.Treecell')
export class Treecell extends zul.LabelImageWidget<HTMLTableCellElement> {
	override parent!: zul.sel.Treerow | undefined;
	override nextSibling!: zul.sel.Treecell | undefined;
	override previousSibling!: zul.sel.Treecell | undefined;

	/** @internal */
	_colspan = 1;
	/** @internal */
	_clearCache?: boolean;

	/**
	 * Ignores the width: it can't be specified in this component, which uses the
	 * width of its {@link Treecol}.
	 * @param width - ignored
	 */
	override setWidth(width?: string): this {
		return this;
	}

	/**
	 * @returns number of columns to span this cell.
	 * @defaultValue `1`.
	 */
	getColspan(): number {
		return this._colspan;
	}

	/**
	 * Sets the number of columns to span this cell, and updates the DOM element if it
	 * is rendered. It is the same as the colspan attribute of HTML TD tag.
	 * @param colspan - the number of columns; a value less than `1` is taken as `1`
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getColspan}
	 */
	setColspan(colspan: number, opts?: Record<string, boolean>): this {
		const o = this._colspan;
		this._colspan = colspan = Math.max(colspan, 1);

		if (o !== colspan || opts?.force) {
			var n = this.$n();
			if (n) n.colSpan = this._colspan;
		}

		return this;
	}

	/**
	 * @returns the tree that owns this cell, or `undefined` if it has no parent.
	 */
	getTree(): zul.sel.Tree | undefined {
		return this.parent ? this.parent.getTree() : undefined;
	}

	/** Adds the text alignment of the corresponding {@link Treecol}. */
	override domStyle_(no?: zk.DomStyleOptions): string {
		no = zk.copy(no, {width: true}); //bug#3185657: not span content if given width
		var style = '',
			tc = this.getTreecol();
			// B70-ZK-2946: adds the text-align from treecol, same as Listcell
		if (tc) {
			if (tc._align) style += 'text-align: ' + tc._align + ';';
			if (!tc.isVisible()) no = zk.copy(no, {visible: true});
		}
		return super.domStyle_(no) + style;
	}

	/**
	 * @returns the tree col associated with this cell, or `undefined` if not
	 * available.
	 */
	getTreecol(): zul.sel.Treecol | undefined {
		var tree = this.getTree();
		if (tree && tree.treecols) {
			var j = this.getChildIndex();
			if (j < tree.treecols.nChildren)
				return tree.treecols.getChildAt<zul.sel.Treecol>(j);
		}
		return undefined;
	}

	/**
	 * @returns the level of this cell, the same as its row's. The root is level 0.
	 */
	getLevel(): number {
		return this.parent ? this.parent.getLevel() : 0;
	}

	/**
	 * @returns the maximal length of each item's label, the same as the
	 * corresponding {@link getTreecol}'s {@link Treecol.getMaxlength}; `0` if there
	 * is no such column.
	 */
	getMaxlength(): number {
		var tc = this.getTreecol();
		return tc ? tc.getMaxlength()! : 0;
	}

	override domLabel_(): string {
		return zUtl.encodeXML(this.getLabel(), {maxlength: this.getMaxlength()});
	}

	override getTextNode(): HTMLElement | undefined {
		return this.getCaveNode();
	}

	override domContent_(): string {
		var /*safe*/ s1 = super.domContent_(),
			s2 = this._colHtmlPre();
		return s1 ? s2 ? s2 + '<span class="' + this.$s('text') + '">' + s1 + '</span>' : s1 : s2;
	}

	/** Binds the widget and clears the cache of the row if the cell was re-rendered. */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this._clearCache) { // B60-ZK-1348
			this._clearCache = false;
			const p = this.parent;
			if (p) {
				p.clearCache(); //$n('open')
			}
		}
	}

	override doMouseOver_(evt: zk.Event): void {
		var n = this.$n();

		// ZK-2136: all children should apply -moz-user-select: none
		if (n && zk.gecko && (this._draggable || this.parent!._draggable)
				&& !jq.nodeName(evt.domTarget, 'input', 'textarea')) {
			jq(n).addClass('z-draggable-over');
		}
		super.doMouseOver_(evt);
	}

	override doMouseOut_(evt: zk.Event): void {
		var n = this.$n();

		// ZK-2136: all children should apply -moz-user-select: none
		if (n && zk.gecko && (this._draggable || this.parent!._draggable)
				&& !jq.nodeName(evt.domTarget, 'input', 'textarea')) {
			jq(n).removeClass('z-draggable-over'); // Bug ZK-580
		}
		super.doMouseOut_(evt);
	}

	override doFocus_(evt: zk.Event): void {
		super.doFocus_(evt);
		var tree = this.getTree(),
			frozen = tree ? tree.frozen : undefined,
			tbody = tree && tree.treechildren ? tree.treechildren.$n() : undefined;
		if (frozen && tbody) {
			const tds = jq(evt.domTarget).parents('td');
			for (let i = 0, j = tds.length; i < j; i++) {
				const td = tds[i];
				if (td.parentNode!.parentNode == tbody) {
					tree!._moveToHidingFocusCell(td.cellIndex);
					break;
				}
			}
		}
	}

	/** @internal */
	_syncIcon(isRemoved?: boolean): void {
		this.rerender(isRemoved ? -1 : undefined);
		if (this.parent) {
			this._clearCache = true;
		}
	}

	/** @internal */
	_colHtmlPre(): string {
		if (this.parent!.firstChild == this) {
			var item = this.parent!.parent!,
				tree = item.getTree(),
				out = new zk.Buffer();
			if (tree) {
				if (tree.isCheckmark()) {
					var chkable = item.isSelectable(),
						multi = tree.isMultiple(),
						cmCls = multi ? item.$s('checkbox') : item.$s('radio'),
						ckCls = multi ? ' z-icon-check' : ' z-icon-radio';
					out.push('<span id="', /*safe*/ this.parent!.uuid, '-cm" class="',
							item.$s('checkable'), ' ', /*safe*/ cmCls);

					if (!chkable || item.isDisabled())
						out.push(' ', item.$s('disabled'));

					out.push('"');
					if (!chkable)
						out.push(' style="visibility:hidden"');

					out.push('><i class="', item.$s('icon'), /*safe*/ ckCls, '"></i></span>');
				}
			}
			var iconScls = zUtl.encodeXML(tree ? tree.getZclass() : ''),
				pitems = this._getTreeitems(item, tree);
			for (var j = 0, k = pitems.length; j < k; ++j) {
				// ZK-4494: Add information about whether a line should be omitted when decorating
				const omit = j < k - 1 && pitems[j + 1].treerow?.isLastVisibleChild_();
				this._appendIcon(out, iconScls, 'spacer', false, omit);
			}
			if (item.isContainer()) {
				var name = item.isOpen() ? 'open' : 'close';
				this._appendIcon(out, iconScls, name, true);
			} else {
				this._appendIcon(out, iconScls, 'spacer', false);
			}
			return out.join('');
		} else {
			// ZK-4679: We don't have to generate &nbsp; for empty cell to correct the tree's height in IE anymore
			return '';
		}
	}

	/** @internal */
	_getTreeitems(item: zul.sel.Treeitem, tree: zul.sel.Tree | undefined): zul.sel.Treeitem[] {
		var pitems: zul.sel.Treeitem[] = [],
			p: zul.sel.Treeitem | zul.sel.Tree | undefined = item;
		for (;;) {
			const tch: zul.sel.Treechildren | undefined = (p as zul.sel.Treeitem).parent;
			if (!tch)
				break;
			p = tch.parent;
			if (!p || p == tree)
				break;
			pitems.unshift(p as zul.sel.Treeitem);
		}
		return pitems;
	}

	/** @internal */
	_appendIcon(sb: string[], iconScls: string, name: string, button: boolean, omit?: boolean): void {
		var openCloseIcon = '';
		sb.push('<span class="');
		if (name == 'spacer') {
			// ZK-4494: Add information about whether a line should be omitted when decorating lines
			sb.push(iconScls, '-line ', iconScls, '-', name, omit ? (' ' + iconScls + '-line-omit') : '', '"');
		} else {
			var id = '';
			if (button) {
				var item = this.parent;
				if (item)
					id = item.uuid + '-icon';
			}
			sb.push(iconScls, '-icon"');
			var icon = this.getIconOpenClass_();
			if (name.includes('close'))
				icon = this.getIconCloseClass_();

			/*safe*/ openCloseIcon += '<i id="' + /*safe*/ id + '" class="' + /*safe*/ icon + ' ' + /*safe*/ iconScls
					+ '-' + /*safe*/ name + '"></i>';
		}
		if (button) {
			var item = this.parent; // B65-ZK-1608, appendChild() will invoke before treeitem._fixOnAdd()
			if (item)
				sb.push(' id="', item.uuid, '-open"');
		}
		/*safe*/ sb.push('>', openCloseIcon, '</span>');
	}

	/**
	 * Returns the icon class of the open state. A subclass may override it to
	 * customize the icon.
	 * @returns the class names of the icon.
	 * @protected
	 */
	getIconOpenClass_(): string {
		return 'z-icon-caret-down';
	}

	/**
	 * Returns the icon class of the closed state. A subclass may override it to
	 * customize the icon.
	 * @returns the class names of the icon.
	 * @protected
	 */
	getIconCloseClass_(): string {
		return 'z-icon-caret-right';
	}

	/** @returns the width of the corresponding {@link Treecol}, if any. */
	override getWidth(): string | undefined {
		var col = this.getTreecol();
		return col ? col.getWidth() : undefined;
	}

	override domAttrs_(no?: zk.DomAttrsOptions): string {
		return super.domAttrs_(no)
			+ (this._colspan > 1 ? ' colspan="' + this._colspan + '"' : '');
	}

	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ scls = super.domClass_(no),
			col = this.getTreecol();
		if (col) {
			if (!col.isVisible()) scls += ' ' + this.$s('hidden-col');
		}
		return scls;
	}

	/** Updates the content and clears the cache of the row. */
	override updateDomContent_(): void {
		super.updateDomContent_();
		if (this.parent)
			this.parent.clearCache();
	}

	override deferRedrawHTML_(out: string[]): void {
		out.push('<td', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></td>');
	}
}