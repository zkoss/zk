/* Rows.ts

	Purpose:

	Description:

	History:
		Tue Dec 23 15:26:20     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
var _isPE = (function () {
	var _isPE_ = zk.feature.pe;
	return function () {
			return _isPE_ && zk.isLoaded('zkex.grid');
		};
})();
function _syncFrozen(wgt: zul.grid.Rows): void {
	var grid = wgt.getGrid(),
		frozen: zul.mesh.Frozen | undefined;
	if (grid && grid._nativebar && (frozen = grid.frozen))
		frozen._syncFrozen();
}

/**
 * Defines the rows of a grid.
 * Each child of a rows element should be a {@link Row} element.
 * @defaultValue {@link getZclass}: z-rows.
 */
@zk.WrapClass('zul.grid.Rows')
export class Rows extends zul.Widget<HTMLTableSectionElement> {
	override parent!: zul.grid.Grid | undefined;
	override firstChild!: zul.grid.Row | undefined;
	override lastChild!: zul.grid.Row | undefined;

	/** @internal */
	_visibleItemCount = 0;
	/** @internal */
	_groupsInfo: zkex.grid.Group[];
	/** @internal */
	_shallStripe?: boolean;
	/** @internal */
	_musout?: zul.grid.Row;
	/** @internal */
	_offset?: number;

	constructor() {
		super(); // FIXME: params?
		this._groupsInfo = [];
	}

	/**
	 * @returns the number of visible descendant {@link Row}, as last sent by the
	 * server. The client does not update it when rows are added, removed or
	 * hidden.
	 * @defaultValue `0`.
	 */
	getVisibleItemCount(): number {
		return this._visibleItemCount;
	}

	/**
	 * Sets the number of visible descendant {@link Row}. The server sets it; it is
	 * not recalculated at the client.
	 *
	 * @param visibleItemCount - the number of visible descendant rows
	 * @returns this widget
	 * @see {@link getVisibleItemCount}
	 */
	setVisibleItemCount(visibleItemCount: number): this {
		this._visibleItemCount = visibleItemCount;
		return this;
	}

	/**
	 * @returns the grid that contains this rows, or `undefined` if it has no
	 * parent. It is the same as `parent`.
	 */
	getGrid(): zul.grid.Grid | undefined {
		return this.parent;
	}

	/**
	 * @returns the number of groups. Groups are tracked only if the grouping
	 * package `zkex.grid` (ZK PE/EE) is loaded; otherwise it is always `0`.
	 */
	getGroupCount(): number {
		return this._groupsInfo.length;
	}

	/**
	 * @returns a copy of the list of all groups (`zkex.grid.Group`), in the
	 * order they were added. It is always empty if the grouping package
	 * `zkex.grid` (ZK PE/EE) is not loaded.
	 */
	getGroups(): zkex.grid.Group[] {
		return this._groupsInfo.$clone();
	}

	/**
	 * @returns whether any group exists, see {@link getGroupCount}.
	 */
	hasGroup(): boolean {
		return this._groupsInfo.length !== 0;
	}

	override bind_(desktop: zk.Desktop | undefined, skipper: zk.Skipper | undefined, after: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var grid = this.getGrid();
		if (grid) // bind ebodyrows for MeshWidget
			grid.ebodyrows = this.$n();
		zWatch.listen({onResponse: this});
		var w = this;
		after.push(function () {
			w.stripe();
			_syncFrozen(w);
		});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onResponse: this});
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Stripes the rows and recalculates the size of the grid after an AU response,
	 * if a stripe is pending.
	 */
	onResponse(): void {
		if (this.desktop) {
			if (this._shallStripe) { //since bind_(...after)
				this.stripe();
				this.getGrid()!.onSize();
				this.getGrid()!._afterCalcSize();
			}
		}
	}

	override replaceChildHTML_(child: zk.Widget, n: HTMLElement | string, desktop?: zk.Desktop, skipper?: zk.Skipper, _trim_?: boolean): void {
		if (child._renderdefer) {
			var scOdd = this.getGrid()!.getOddRowSclass(),
				isOdd = jq(n).hasClass(scOdd); // supers will change this result, we need to cache it

			super.replaceChildHTML_(child, n, desktop, skipper, _trim_);
			if (isOdd) jq(child).addClass(scOdd);
		} else
			super.replaceChildHTML_(child, n, desktop, skipper, _trim_);
	}

	/** @internal */
	_syncStripe(): void {
		this._shallStripe = true;
	}

	/**
	 * Stripes the rows: alternately adds or removes the odd-row style class
	 * ({@link Grid.getOddRowSclass}) on each visible and stripeable row, and fires
	 * `onStripe` on each of them.
	 * It does nothing if the odd-row style class is empty or this widget has no
	 * DOM element yet.
	 */
	stripe(): void {
		var grid = this.getGrid()!,
			scOdd = grid.getOddRowSclass();
		if (!scOdd) return;
		var n = this.$n();
		if (!n) return; //Bug #2873478. Rows might not bounded yet

		for (var j = 0, w = this.firstChild, even = !(this._offset! & 1); w; w = w.nextSibling, ++j) {
			if (w.isVisible() && w.isStripeable_()) {
				// check whether is a legal Row or not for zkex.grid.Detail
				for (; n.rows[j] && n.rows[j].id != w.uuid; ++j);

				jq(n.rows[j])[even ? 'removeClass' : 'addClass'](scOdd);
				w.fire('onStripe');
				even = !even;
			}
		}
		this._shallStripe = false;
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (_isPE() && child instanceof zkex.grid.Group)
			this._groupsInfo.push(child);

		const g = this.getGrid();
		if (g) {
			g._syncEmpty();
			g._syncFrozenForMobile(); // ZK-5847
		}
		this._syncStripe();

		if (this.desktop)
			_syncFrozen(this);

		if (g && g._cssflex && g.isChildrenFlex())
			g._syncSize();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (_isPE() && child instanceof zkex.grid.Group)
			this._groupsInfo.$remove(child);
		if (!this.childReplacing_)
			this._syncStripe();

		var g = this.getGrid();
		if (g) g._syncEmpty();
	}

	override deferRedrawHTML_(out: string[]): void {
		out.push('<tbody', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></tbody>');
	}
}