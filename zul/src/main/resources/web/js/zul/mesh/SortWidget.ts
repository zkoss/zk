/* SortWidget.ts

	Purpose:

	Description:

	History:
		Tue May 26 14:51:17     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A widget whose label or value can be compared when sorting, see
 * {@link SortWidget.sorting}.
 */
export interface SortableWidget extends zk.Widget {
	/**
	 * Returns the label of the widget.
	 * @returns the label, which is compared first if the widget has one.
	 */
	getLabel?(): string | undefined;
	/**
	 * Returns the value of the widget.
	 * @returns the value, which is compared if the widget has no label getter.
	 */
	getValue?(): unknown;
}

/**
 * A skeletal implementation for a sortable widget, i.e. a header that can sort
 * (or group) the items of its mesh widget when the user clicks it.
 */
@zk.WrapClass('zul.mesh.SortWidget')
export abstract class SortWidget extends zul.mesh.HeaderWidget {
	/** @internal */
	override _sortDirection: zul.mesh.SortDirection = 'natural';
	/** @internal */
	_sortAscending = 'none';
	/** @internal */
	_sortDescending = 'none';
	
	/**
	 * Returns the widget that holds the items to sort.
	 * @returns the widget that holds the items to sort, such as the rows of a grid,
	 * or `undefined` if not available.
	 */
	abstract getMeshBody(): zk.Widget | undefined;

	/**
	 * @returns the sort direction.
	 * @defaultValue `"natural"`.
	 */
	getSortDirection(): zul.mesh.SortDirection {
		return this._sortDirection;
	}

	/**
	 * Sets the sort direction. This does not sort the data, it only serves
	 * as an indicator as to how the widget is sorted.
	 * If this widget is bound, the sort icon is updated at once.
	 *
	 * If you use {@link sort} to sort rows,
	 * the sort direction is maintained automatically.
	 * If you want to sort it in customized way, you have to set the
	 * sort direction manually.
	 *
	 * @param sortDirection - one of `ascending`, `descending` and `natural`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getSortDirection}
	 */
	setSortDirection(sortDirection: zul.mesh.SortDirection, opts?: Record<string, boolean>): this {
		const o = this._sortDirection;
		this._sortDirection = sortDirection;

		if (o !== sortDirection || opts?.force) {
			if (this.desktop) {
				var $n = jq(this.$n_('sort-icon'));
				$n.removeClass();
				switch (sortDirection) {
				case 'ascending':
					$n.addClass('z-icon-caret-up');
					break;
				case 'descending':
					$n.addClass('z-icon-caret-down');
				}
			}
		}

		return this;
	}

	/**
	 * @returns the ascending sorter: `none` if there is no sorter, `fromServer` if
	 * the sorter is a comparator at the server, or `client` or `client(number)` if
	 * the data is sorted at the client (see {@link setSort}).
	 * @defaultValue `"none"`.
	 */
	getSortAscending(): string {
		return this._sortAscending;
	}

	/**
	 * Sets the ascending sorter with `client`, `client(number)`, `fromServer`, or
	 * an empty value (treated as `none`) for no sorter for the ascending order.
	 * If this widget is bound, the sort direction is reset to `natural`.
	 *
	 * @param sortAscending - the ascending sorter
	 * @param opts - set `force` to `true` to apply even if the value is unchanged
	 * @returns this widget
	 * @see {@link getSortAscending}
	 */
	setSortAscending(sortAscending: string, opts?: Record<string, boolean>): this {
		const o = this._sortAscending;
		this._sortAscending = sortAscending;

		if (o !== sortAscending || opts?.force) {
			if (!sortAscending)
				this._sortAscending = sortAscending = 'none';

			if (this.desktop) {
				this.setSortDirection('natural');
				jq(this.$n_()).toggleClass(this.$s('sort'), this.isSortable_());
			}
		}

		return this;
	}

	/**
	 * @returns the descending sorter: `none` if there is no sorter, `fromServer`
	 * if the sorter is a comparator at the server, or `client` or `client(number)`
	 * if the data is sorted at the client (see {@link setSort}).
	 * @defaultValue `"none"`.
	 */
	getSortDescending(): string {
		return this._sortDescending;
	}

	/**
	 * Sets the descending sorter with `client`, `client(number)`, `fromServer`, or
	 * an empty value (treated as `none`) for no sorter for the descending order.
	 * If this widget is bound, the sort direction is reset to `natural`.
	 *
	 * @param sortDescending - the descending sorter
	 * @param opts - set `force` to `true` to apply even if the value is unchanged
	 * @returns this widget
	 * @see {@link getSortDescending}
	 */
	setSortDescending(sortDescending: string, opts?: Record<string, boolean>): this {
		const o = this._sortDescending;
		this._sortDescending = sortDescending;

		if (o !== sortDescending || opts?.force) {
			if (!sortDescending)
				this._sortDescending = sortDescending = 'none';

			if (this.desktop) {
				this.setSortDirection('natural');
				jq(this.$n_()).toggleClass(this.$s('sort'), this.isSortable_());
			}
		}

		return this;
	}

	/**
	 * Creates a sortable widget and registers {@link onSort} as its `onSort`
	 * listener (priority -1000).
	 */
	constructor() {
		super(); // FIXME: params to be decided
		this.listen({onSort: this}, -1000);
	}

	/**
	 * Sets the type of the sorter.
	 * If the type starts with `client`, both the ascending and the descending
	 * sorters are set to it; otherwise (`none`, or any other type) both are set
	 * to `none`.
	 *
	 * If `client` or `client(number)` is specified,
	 * the sort functionality will be done by Javascript at client without notifying
	 * to server, that is, the order of the component in the row is out of sync.
	 *
	 * - `client`: it is treated by a string
	 * - `client(number)`: it is treated by a number
	 *
	 * Note: client sorting cannot work in model case.
	 *
	 * @param sort - the type of the sorter
	 * @returns this widget
	 * @see {@link setSortAscending}
	 */
	setSort(sort: string): this {
		if (sort && sort.startsWith('client')) {
			this.setSortAscending(sort);
			this.setSortDescending(sort);
		} else {
			this.setSortAscending('none');
			this.setSortDescending('none');
		}
		return this;
	}

	override isSortable_(): boolean {
		return this._sortAscending != 'none' || this._sortDescending != 'none';
	}

	/**
	 * Sorts the data of the mesh widget at the client, in the given direction.
	 * It does nothing and returns `false` if the data cannot be sorted at the
	 * client in that direction, see {@link checkClientSort_}. Otherwise, it stops
	 * `evt`, reorders the items by {@link sorting} and updates the sort directions
	 * of the headers.
	 *
	 * @param ascending - `true` to sort ascending, `false` to sort descending
	 * @param evt - the event that causes the sorting
	 * @returns whether the data is sorted at the client
	 */
	sort(ascending: boolean, evt: zk.Event): boolean {
		if (!this.checkClientSort_(ascending))
			return false;

		evt.stop();

		this.replaceCavedChildrenInOrder_(ascending);

		return true;
	}

	/**
	 * Checks whether the data can be sorted at the client in the given direction.
	 * It is `false` if the sort direction is already the given one, the sorter of
	 * that direction is `fromServer` or `none`, the mesh widget is missing, or it
	 * is in model mode (the server sorts then). A subclass can add conditions.
	 *
	 * @param ascending - `true` for the ascending order, `false` for the descending
	 * one
	 * @returns whether the data can be sorted at the client
	 * @see {@link sort}
	 * @since 5.0.6
	 * @protected
	 */
	checkClientSort_(ascending: boolean): boolean {
		var dir = this.getSortDirection();
		if (ascending) {
			if ('ascending' == dir) return false;
		} else {
			if ('descending' == dir) return false;
		}

		var sorter = ascending ? this._sortAscending : this._sortDescending;
		if (sorter == 'fromServer')
			return false;
		else if (sorter == 'none') {
			return false;
		}

		var mesh = this.getMeshWidget();
		if (!mesh || mesh.isModel()) return false;
			// if in model, the sort should be done by server

		return true;
	}

	/**
	 * Reorders the items of the mesh body by the cell of this column, using
	 * {@link sorting} (numerically if the sorter is `client(number)`), and updates
	 * the sort directions of the headers. The body is unbound and rendered again.
	 *
	 * @param ascending - `true` for the ascending order, `false` for the descending
	 * one
	 * @see {@link sort}
	 * @since 5.0.6
	 * @protected
	 */
	replaceCavedChildrenInOrder_(ascending: boolean): void {
		var mesh = this.getMeshWidget()!,
			body = this.getMeshBody()!,
			dir = this.getSortDirection(),
			sorter = ascending ? this._sortAscending : this._sortDescending,
			desktop = body.desktop,
			node = body.$n_();
		try {
			body.unbind();
			var d = this._sortedCells(mesh.getBodyWidgetIterator(), (w) => w.firstChild, dir, sorter == 'client(number)');
			for (var i = 0, k = d.length; i < k; i++) {
				body.appendChild(d[i].wgt.parent!);
			}
			this._fixDirection(ascending);

		} finally {
			body.replaceHTML(node, desktop);
		}
	}

	/**
	 * Collects the cell of this column in each row and sorts them by {@link sorting}; the cells
	 * that compare equal keep the order of their rows.
	 * @param rows - gives the rows in order, then `undefined`
	 * @param firstCell - returns the first cell of a row
	 * @param dir - the sort direction of this column before sorting
	 * @param isNumber - whether the cells are compared as numbers
	 * @returns each cell with the index of its row
	 * @internal
	 */
	_sortedCells<TRow extends zk.Widget, TCell extends zk.Widget & {nextSibling?: TCell}>(rows: {next(): TRow | undefined},
			firstCell: (row: TRow) => TCell | undefined, dir: zul.mesh.SortDirection, isNumber: boolean): {wgt: TCell; index: number}[] {
		var d: {wgt: TCell; index: number}[] = [], col = this.getChildIndex();
		for (var i = 0, z = 0, w: TRow | undefined; (w = rows.next()); z++)
			for (var k = 0, cell = firstCell(w); cell; cell = cell.nextSibling, k++)
				if (k == col) {
					d[i++] = {
						wgt: cell,
						index: z
					};
				}

		var dsc = dir == 'ascending' ? -1 : 1, fn = this.sorting;
		d.sort(function (a, b) {
			var v = fn(a.wgt, b.wgt, isNumber) * dsc;
			if (v == 0) {
				v = (a.index < b.index ? -1 : 1);
			}
			return v;
		});
		return d;
	}

	/**
	 * Groups and sorts the rows by the cells of this column at the client: the body of
	 * {@link zul.sel.Listheader.group} and {@link zul.grid.Column.group}.
	 * @param pkg - the package of the group widget, which must be loaded
	 * @param removeRows - removes the rows from the body, whose groups are removed already
	 * @param newGroup - creates a group, given the cell of this column in its first row
	 * @returns whether the rows are grouped
	 * @internal
	 */
	_groupRows<TBody extends zk.Widget & {hasGroup(): boolean; getGroups(): zk.Widget[]}, TCell extends zk.Widget>(
			ascending: boolean, evt: zk.Event, pkg: string, removeRows: (body: TBody) => void,
			newGroup: (cell: TCell | undefined) => zk.Widget): boolean {
		var dir = this.getSortDirection();
		if (ascending) {
			if ('ascending' == dir) return false;
		} else {
			if ('descending' == dir) return false;
		}

		var sorter = ascending ? this._sortAscending : this._sortDescending;
		if (sorter == 'fromServer')
			return false;
		else if (sorter == 'none') {
			evt.stop();
			return false;
		}

		var mesh = this.getMeshWidget();
		if (!mesh || mesh.isModel() || !zk.feature.pe || !zk.isLoaded(pkg)) return false;
			// if in model, the sort should be done by server

		var	body = this.getMeshBody() as TBody | undefined;
		if (!body) return false;
		evt.stop();

		var desktop = body.desktop,
			node = body.$n_();
		try {
			body.unbind();
			if (body.hasGroup()) {
				for (var gs = body.getGroups(), len = gs.length; --len >= 0;)
					body.removeChild(gs[len]);
			}

			var fn = this.sorting,
				isNumber = sorter == 'client(number)',
				d = this._sortedCells(mesh.getBodyWidgetIterator(), (w) => w.firstChild, dir, isNumber);

			removeRows(body);

			for (var previous: typeof d[number] | undefined, index = this.getChildIndex(), i = 0, k = d.length; i < k; i++) {
				const row = d[i];
				if (!previous || fn(previous.wgt, row.wgt, isNumber) != 0)
					body.appendChild(newGroup(row.wgt.parent!.getChildAt<TCell>(index)));
				body.appendChild(row.wgt.parent!);
				previous = row;
			}
			this._fixDirection(ascending);
		} finally {
			body.replaceHTML(node, desktop);
		}
		return true;
	}

	/**
	 * Calls `group` in the direction {@link onSort} would sort: descending if this column is
	 * ascending, ascending if it is descending, otherwise ascending and, failing that, descending.
	 * @internal
	 */
	_groupNext(evt: zk.Event, group: (ascending: boolean, evt: zk.Event) => boolean): void {
		var dir = this.getSortDirection();
		if ('ascending' == dir)
			group(false, evt);
		else if ('descending' == dir)
			group(true, evt);
		else if (!group(true, evt))
			group(false, evt);
	}

	/**
	 * The default implementation to compare the data. It compares the label
	 * (`getLabel`) of a widget, or its value (`getValue`) if it has no label
	 * getter, or the widget itself if it has neither.
	 *
	 * @param a - the first object to be compared.
	 * @param b - the second object to be compared.
	 * @param isNumber - `true` to compare as numbers (`client(number)`), `false`
	 * to compare as they are
	 * @returns a negative number, zero or a positive number if `a` is less than,
	 * equal to or greater than `b`
	 */
	sorting(a: zul.mesh.SortableWidget, b: zul.mesh.SortableWidget, isNumber: boolean): number {
		var v1: never, v2: never;
		if (typeof a.getLabel == 'function')
			v1 = a.getLabel() as never;
		else if (typeof a.getValue == 'function')
			v1 = a.getValue() as never;
		else v1 = a as never;

		if (typeof b.getLabel == 'function')
			v2 = b.getLabel() as never;
		else if (typeof b.getValue == 'function')
			v2 = b.getValue() as never;
		else v2 = b as never;

		if (isNumber) return v1 - v2;
		return v1 > v2 ? 1 : (v1 < v2 ? -1 : 0);
	}

	/** @internal */
	_fixDirection(ascending: boolean): void {
		var direction: zul.mesh.SortDirection = ascending ? 'ascending' : 'descending';
		for (var w = this.parent!.firstChild; w; w = w.nextSibling)
			w.setSortDirection(w == this ? direction : 'natural');
	}

	/**
	 * Handles the `onSort` event by invoking {@link sort}.
	 *
	 * If {@link getSortDirection} is `ascending`, it sorts descending, if it is
	 * `descending`, it sorts ascending. Otherwise, it tries ascending first and
	 * then descending.
	 *
	 * @param evt - the `onSort` event
	 */
	onSort(evt: zk.Event): void {
		var dir = this.getSortDirection();
		if ('ascending' == dir)
			this.sort(false, evt);
		else if ('descending' == dir)
			this.sort(true, evt);
		else if (!this.sort(true, evt))
			this.sort(false, evt);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this._sortAscending != 'none' || this._sortDescending != 'none') {
			var $n = jq(this.$n_()),
				$sortIcon = jq(this.$n_('sort-icon'));
			$n.addClass(this.$s('sort'));
			switch (this._sortDirection) {
			case 'ascending':
				$sortIcon.addClass('z-icon-caret-up');
				break;
			case 'descending':
				$sortIcon.addClass('z-icon-caret-down');
				break;
			default: // "natural"
				break;
			}
		}
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * An unused stub, which returns `undefined`.
	 * @internal
	 */
	getColumnMenuPopup_(): unknown { return; }

	/** @internal */
	_doMenuClick(evt: zk.Event): void {
		if (this.parent!._menupopup && this.parent!._menupopup != 'none') {
			var pp: string | zul.menu.Menupopup = this.parent!._menupopup,
				btn = this.$n_('btn');

			//for not removing hover effect when moving mouse on menupopup
			jq(this.$n_()).addClass(this.$s('visited'));

			if ((pp == 'auto' || pp == 'auto-keep') && this.parent!._mpop)
				pp = this.parent!._mpop;
			else
				pp = this.$f<zul.menu.Menupopup>(this.parent!._menupopup)!;

			if (pp instanceof zul.menu.Menupopup) {
				var ofs = zk(btn).revisedOffset(),
					asc = this.getSortAscending() != 'none',
					desc = this.getSortDescending() != 'none',
					mw = this.getMeshWidget() as zul.sel.Listbox;
				if (pp instanceof zul.mesh.ColumnMenupopup) {
					pp.getAscitem()!.setVisible(asc);
					pp.getDescitem()!.setVisible(desc);
					var model = mw.getModel();
					if (zk.feature.pe && pp.getGroupitem()) {
						if (model as unknown == 'group' || !model || this.isListen('onGroup', {asapOnly: true}))
							pp.getGroupitem()!.setVisible((asc || desc));
						else
							pp.getGroupitem()!.setVisible(false);
					}
					if (zk.feature.ee && pp.getUngroupitem()) {
						var visible = !model || this.isListen('onUngroup', {asapOnly: true});
						pp.getUngroupitem()!.setVisible(visible && mw.hasGroup());
					}

					var sep = pp.getDescitem()!.nextSibling;
					if (sep)
						sep.setVisible((asc || desc));
				} else {
					// In general, parent is not zul.mesh.ColumnMenuWidget, but it is here.
					pp.listen({onOpen: [this.parent, (this.parent as zul.mesh.ColumnMenuWidget)._onMenuPopup]});
				}
				pp.open(btn, [ofs[0], ofs[1] + btn.offsetHeight - 4], undefined, {sendOnOpen: true});
			}
			evt.stop(); // avoid onSort event.
		}
	}
}