/* Grid.ts

	Purpose:

	Description:

	History:
		Tue Dec 23 15:23:39     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _fixForEmpty(wgt: zul.grid.Grid): void {
	if (wgt.desktop) {
		var empty = wgt.$n_<HTMLTableCellElement>('empty'),
			colspan = 0;
		if (wgt.rows?.nChildren) {
			empty.style.display = 'none';
		} else {
			if (wgt.columns) {
				for (var w = wgt.columns.firstChild; w; w = w.nextSibling)
					colspan++;
			}
			empty.colSpan = colspan || 1;
			// ZK-2365 table cell needs the "display:table-cell" when colspan is enable.
			empty.style.display = 'table-cell';
		}
		wgt._updateEmptyBody();
	}
	wgt._shallFixEmpty = false;
}

/**
 * A grid is an element that contains both rows and columns elements.
 * It is used to create a grid of elements.
 * Both the rows and columns are displayed at once although only one will
 * typically contain content, while the other may provide size information.
 *
 * @defaultValue {@link getZclass}: z-grid.
 */
@zk.WrapClass('zul.grid.Grid')
export class Grid extends zul.mesh.MeshWidget {
	/** @internal */
	_grid$rod?: boolean; // zkex.grid.Group
	/** @internal */
	_fixhdwcnt?: number; // zkex.grid.Detail
	/** @internal */
	_fixhdoldwd?: number; // zkex.grid.Detail
	/** @internal */
	_emptyMessage?: string;
	/** The rows child of this grid, or `undefined` if it has none. */
	rows?: zul.grid.Rows;
	/** The columns child of this grid, or `undefined` if it has none. */
	columns?: zul.grid.Columns;
	/** @internal */
	_shallFixEmpty?: boolean;
	/** @internal */
	_scOddRow?: string;
	// Prevent name clash with inherited method `_visibleRows`. Fortunately, Java
	// calls its setter, so this renaming is safe. See `renderProperties`
	// in `Grid.java`.
	/** @internal */
	_visibleRows_?: number;

	/**
	 * @returns the message to display when the grid has no row, or `undefined` if
	 * not set.
	 * @defaultValue `undefined`.
	 * @since 5.0.7
	 */
	getEmptyMessage(): string | undefined {
		return this._emptyMessage;
	}

	/**
	 * Sets the message to display when the grid has no row. It is shown as plain
	 * text, and the DOM is updated at once if the grid is bound.
	 *
	 * @param emptyMessage - the message
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getEmptyMessage}
	 * @since 5.0.7
	 */
	setEmptyMessage(emptyMessage: string, opts?: Record<string, boolean>): this {
		const o = this._emptyMessage;
		this._emptyMessage = emptyMessage;

		if (o !== emptyMessage || opts?.force) {
			if (this.desktop) {
				var emptyContentDiv = jq(this.$n_('empty-content')),
					emptyContentClz = this.$s('emptybody-content');
				if (emptyMessage && emptyMessage.trim().length != 0)
					emptyContentDiv.addClass(emptyContentClz);
				else
					emptyContentDiv.removeClass(emptyContentClz);
				emptyContentDiv.text(emptyMessage);
				this._updateEmptyBody();
			}
		}

		return this;
	}

	/**
	 * Returns the number of rows the body shows before it scrolls.
	 * @returns the visible rows, i.e. the number of rows the body shows before it
	 * scrolls, as set by {@link setVisibleRows}. Zero or `undefined` means no
	 * limitation.
	 * @defaultValue `undefined`.
	 * @since 8.5.0
	 */
	getVisibleRows(): number | undefined {
		return this._visibleRows_;
	}

	/**
	 * Sets the visible rows and applies it as {@link setRows}.
	 * It is not allowed to set the visible rows and height/vflex at the same time
	 * (the server throws an exception; the client does not check).
	 *
	 * @param visibleRows - the number of rows to show; zero means no limitation
	 * @param opts - set `force` to `true` to apply even if the value is unchanged
	 * @returns this widget
	 * @see {@link getVisibleRows}
	 * @since 10.0.0
	 */
	setVisibleRows(visibleRows: number, opts?: Record<string, boolean>): this {
		const o = this._visibleRows_;
		this._visibleRows_ = visibleRows;

		if (o !== visibleRows || opts?.force) {
			this.setRows(visibleRows);
		}

		return this;
	}

	/**
	 * Returns the cell at the given row and column.
	 * @param row - which row to fetch (starting at 0).
	 * @param col - which column to fetch (starting at 0).
	 * @returns the specified cell, or `undefined` if not available.
	 */
	getCell(row: number, col: number): zk.Widget | undefined {
		const rows = this.rows;
		if (!rows)
			return undefined;

		if (rows.nChildren <= row)
			return undefined;

		const gridRow = rows.getChildAt<zul.grid.Row>(row)!;
		return gridRow.nChildren <= col ? undefined : gridRow.getChildAt(col);
	}

	/**
	 * @returns the style class for the odd rows.
	 * @defaultValue {@link getZclass}-odd.
	 */
	getOddRowSclass(): string {
		return this._scOddRow == null ? this.$s('odd') : this._scOddRow;
	}

	/**
	 * Sets the style class for the odd rows.
	 * If the style class doesn't exist, the striping effect disappears.
	 * You can provide different effects by providing the proper style
	 * classes. The rows are striped again at once if the grid is bound.
	 *
	 * @param oddRowSclass - the style class
	 * @returns this widget
	 * @see {@link getOddRowSclass}
	 */
	setOddRowSclass(oddRowSclass: string): this {
		const scls = oddRowSclass;
		if (this._scOddRow != scls) {
			this._scOddRow = scls;
			var n = this.$n();
			if (n && this.rows)
				this.rows.stripe();
		}
		return this;
	}

	/**
	 * Rerenders this grid and marks its rows to be striped again.
	 *
	 * @param skipper - see {@link zk.Widget.rerender}
	 * @returns this widget
	 */
	override rerender(skipper?: zk.Skipper | number): this {
		super.rerender(skipper);
		if (this.rows)
			this.rows._syncStripe();
		return this;
	}

	/**
	 * Inserts a child before the given sibling.
	 * A child that is a {@link Rows}, {@link Columns}, {@link Foot},
	 * {@link zul.mesh.Paging} or {@link zul.mesh.Frozen} is also remembered as the
	 * corresponding member (`rows`, `columns`, `foot`, `paging` or `frozen`).
	 * Unless `ignoreDom` is `true`, the grid is rerendered and its size is
	 * synchronized afterwards.
	 *
	 * @param child - the child to insert
	 * @param sibling - the reference child, or `undefined` to append
	 * @param ignoreDom - `true` to neither rerender nor synchronize the size
	 * @returns whether the child is inserted
	 */
	override insertBefore(child: zk.Widget, sibling: zk.Widget | undefined, ignoreDom?: boolean): boolean {
		if (super.insertBefore(child, sibling, !this.z_rod)) {
			this._fixOnAdd(child, ignoreDom, ignoreDom);
			return true;
		}
		return false;
	}

	/**
	 * Appends a child. A child that is a {@link Rows}, {@link Columns},
	 * {@link Foot}, {@link zul.mesh.Paging} or {@link zul.mesh.Frozen} is also
	 * remembered as the corresponding member (`rows`, `columns`, `foot`, `paging`
	 * or `frozen`). Unless `ignoreDom` is `true`, the grid is rerendered and its
	 * size is synchronized afterwards.
	 *
	 * @param child - the child to append
	 * @param ignoreDom - `true` to neither rerender nor synchronize the size
	 * @returns whether the child is appended
	 */
	override appendChild(child: zk.Widget, ignoreDom?: boolean): boolean {
		if (super.appendChild(child, !this.z_rod)) {
			if (!this.insertingBefore_)
				this._fixOnAdd(child, ignoreDom, ignoreDom);
			return true;
		}
		return false;
	}

	/** @internal */
	_fixOnAdd(child: zk.Widget, ignoreDom?: boolean, _noSync?: boolean): void {
		if (child instanceof zul.grid.Rows) {
			this.rows = child;
			this._syncEmpty();
		} else if (child instanceof zul.grid.Columns) {
			this.columns = child;
			this._syncEmpty();
		} else if (child instanceof zul.grid.Foot)
			this.foot = child;
		else if (child instanceof zul.mesh.Paging) {
			this.paging = child;
			this.paging.setMeshWidget(this);
		} else if (child instanceof zul.mesh.Frozen)
			this.frozen = child;

		if (!ignoreDom)
			this.rerender();
		if (!_noSync) //bug#3301498: we have to sync even if child is rows
			this._syncSize();
		this._syncFrozenForMobile(); // ZK-5847
	}

	/** @internal */
	_syncFrozenForMobile(): void {
		// ZK-5847
		if (zk.mobile && this.frozen)
			this.frozen._syncColumnBorders();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);

		var isRows;
		if (child == this.rows) {
			this.rows = undefined;
			isRows = true;
			this._syncEmpty();
		} else if (child == this.columns) {
			this.columns = undefined;
			this._syncEmpty();
		} else if (child == this.foot)
			this.foot = undefined;
		else if (child == this.paging) {
			this.paging.setMeshWidget(undefined);
			this.paging = undefined;
		} else if (child == this.frozen) {
			this.frozen = undefined;
			this.destroyBar_();
		}
		if (!isRows && !this.childReplacing_)
			this._syncSize();
	}

	/**
	 * Redraws the body that shows the empty message, which is displayed when the
	 * grid has no row. The grid mold calls it; override it to customize the
	 * message.
	 *
	 * @param out - the array to push the HTML fragments to, usually the one passed
	 * to the mold
	 * @protected
	 */
	redrawEmpty_(out: string[]): void {
		out.push('<tbody class="', this.$s('emptybody'), '"><tr><td id="',
			this.uuid, '-empty" style="display:none">',
			'<div id="', this.uuid, '-empty-content"');
		if (this._emptyMessage && this._emptyMessage.trim().length != 0)
			out.push('class="', this.$s('emptybody-content'), '"');
		out.push('>', zUtl.encodeXML(this._emptyMessage!), '</div></td></tr></tbody>');
	}

	override bind_(desktop: zk.Desktop | undefined, skipper: zk.Skipper | undefined, after: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		after.push(() => {
			_fixForEmpty(this);
		});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this.destroyBar_();
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Besides what {@link zul.mesh.MeshWidget.onSize} does, it creates the embedded
	 * scrollbar if this grid does not use the native one, and refreshes the
	 * scrollbar 200 ms later.
	 */
	override onSize(): void {
		super.onSize();
		var canInitScrollbar = this.desktop && !this._nativebar;
		if (!this._scrollbar && canInitScrollbar) {
			this._scrollbar = zul.mesh.Scrollbar.init(this); // 1823278: should show scroll bar here
		}
		setTimeout(() => {
			if (canInitScrollbar) {
				this.refreshBar_();
			}
		}, 200);
	}

	/**
	 * Destroys the embedded scrollbar, if any.
	 * @internal
	 */
	destroyBar_(): void {
		var bar = this._scrollbar;
		if (bar) {
			bar.destroy();
			bar = this._scrollbar = undefined;
		}
	}

	/**
	 * Updates the empty-message body if it is pending (for example, after rows or
	 * columns were added or removed), and then does what
	 * {@link zul.mesh.MeshWidget.onResponse} does.
	 *
	 * @param ctl - the controller passed by `zWatch`
	 * @param opts - the options passed by `zWatch`
	 */
	override onResponse(ctl?: zk.ZWatchController, opts?: Record<string, unknown>): void {
		if (this.desktop) {
			if (this._shallFixEmpty)
				_fixForEmpty(this);
		}
		super.onResponse(ctl, opts);
	}

	/** @internal */
	override _syncEmpty(): void {
		this._shallFixEmpty = true;
	}
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.childReplacing_)
			this._fixOnAdd(child, true); //_syncSize required
		//else handled by insertBefore/appendChild
	}

	override insertChildHTML_(child: zk.Widget, before?: zk.Widget, desktop?: zk.Desktop): void {
		if (child instanceof zul.grid.Rows) {
			this.rows = child;
			var fakerows = this.$n('rows');
			if (fakerows) {
				jq(fakerows).replaceWith(/*safe*/ child.redrawHTML_());
				child.bind(desktop);
				this.ebodyrows = child.$n();
				return;
			} else {
				var tpad = this.$n('tpad');
				if (tpad) {
					jq(tpad).after(/*safe*/ child.redrawHTML_());
					child.bind(desktop);
					this.ebodyrows = child.$n();
					return;
				} else if (this.ebodytbl) {
					jq(this.ebodytbl).append(/*safe*/ child.redrawHTML_());
					child.bind(desktop);
					this.ebodyrows = child.$n();
					return;
				}
			}
		}

		this.rerender();
	}

	/**
	 * @returns the class of the head widget, i.e. {@link Columns}.
	 */
	getHeadWidgetClass(): typeof zul.grid.Columns {
		return zul.grid.Columns;
	}

	/**
	 * Returns an iterator over the rows of this grid.
	 * @param opts - set `skipHidden` to `true` to skip the invisible rows
	 * @returns an iterator over the rows of this grid.
	 */
	getBodyWidgetIterator(opts?: Record<string, unknown>): zul.grid.RowIter {
		return new zul.grid.RowIter(this, opts);
	}
	/** An alias of {@link getBodyWidgetIterator}. */
	itemIterator = Grid.prototype.getBodyWidgetIterator;

	/**
	 * @returns whether the grid has any group. It is always `false` if the grouping
	 * package `zkex.grid` (ZK PE/EE) is not loaded.
	 * @since 6.5.0
	 */
	hasGroup(): boolean {
		return !!this.rows?.hasGroup();
	}

	/**
	 * Scrolls to the specified row by the given index, once the pending rendering
	 * of the rows is done.
	 *
	 * @param index - the index of the row, i.e. the one the server sends as the
	 * index of the row
	 * @param scrollRatio - if the row is not rendered yet, the ratio of the scroll
	 * height of the body to scroll to; if `undefined`, the body is scrolled toward
	 * the row step by step
	 * @since 8.5.2
	 */
	scrollToIndex(index: number, scrollRatio: number): void {
		void this.waitForRendered_().then(() => {
			this._scrollToIndex(index, scrollRatio);
		});
	}

	/** @internal */
	_getFirstItemIndex(): number | undefined {
		return this.rows!.firstChild!._index;
	}

	/** @internal */
	_getLastItemIndex(): number | undefined {
		return this.rows!.lastChild!._index;
	}
}

/**
 * The iterator over the rows of a grid, see {@link Grid.getBodyWidgetIterator}.
 */
@zk.WrapClass('zul.grid.RowIter')
export class RowIter extends zk.Object implements zul.mesh.ItemIterator {
	/** The grid that this iterator belongs to. */
	grid: zul.grid.Grid;
	/** The options, `skipHidden` being `true` skips the invisible rows. */
	opts?: Record<string, unknown>;
	/** @internal */
	_isInit?: boolean;
	/**
	 * The row that {@link next} returns next, or `undefined` if exhausted or not
	 * initialized yet.
	 */
	p?: zul.grid.Row;
	/** Declared by {@link zul.mesh.ItemIterator}; this iterator never sets it. */
	length?: number;

	/**
	 * @param grid - the widget that the iterator belongs to
	 * @param opts - the options, `skipHidden` being `true` skips the invisible rows
	 */
	constructor(grid: zul.grid.Grid, opts?: Record<string, unknown>) {
		super();
		this.grid = grid;
		this.opts = opts;
	}

	/** @internal */
	_init(): void {
		if (!this._isInit) {
			this._isInit = true;
			var p = this.grid.rows ? this.grid.rows.firstChild : undefined;
			if (this.opts?.skipHidden)
				for (; p && !p.isVisible(); p = p.nextSibling) { /* empty */ }
			this.p = p;
		}
	}

	/**
	 * @returns `true` if the iteration has more elements
	 */
	hasNext(): boolean {
		this._init();
		return !!this.p;
	}

	/**
	 * @returns the next row in the iteration, or `undefined` if there is none.
	 */
	next(): zul.grid.Row | undefined {
		this._init();
		var p = this.p,
			q = p ? p.nextSibling : undefined;
		if (this.opts?.skipHidden)
			for (; q && !q.isVisible(); q = q.nextSibling) { /* empty */ }
		if (p)
			this.p = q;
		return p;
	}
}