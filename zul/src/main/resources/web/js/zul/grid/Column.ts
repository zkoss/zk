/* Column.ts

	Purpose:

	Description:

	History:
		Wed Dec 24 15:25:39     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A single column in a {@link Columns} element.
 *
 * It is the header cell of one grid column. Its children, if any, are rendered
 * inside that header cell, and its attributes (such as the width, the alignment
 * and the sorter) define the behavior of the whole column.
 *
 * @defaultValue {@link getZclass}: z-column.
 */
@zk.WrapClass('zul.grid.Column')
export class Column extends zul.mesh.SortWidget {
	override parent!: zul.grid.Columns | undefined;

	/**
	 * @returns the grid that contains this column, or `undefined` if it has no
	 * parent.
	 */
	getGrid(): zul.grid.Grid | undefined {
		return this.parent ? this.parent.parent : undefined;
	}

	/**
	 * Creates a column and registers {@link onGroup} as its `onGroup` listener
	 * (priority -1000).
	 */
	constructor() {
		super(); // FIXME: params?
		this.listen({onGroup: this}, -1000);
	}

	/**
	 * @returns the rows ({@link Rows}) of the grid that contains this column, or
	 * `undefined` if there is no such grid or it has no rows.
	 */
	getMeshBody(): zul.grid.Rows | undefined {
		var grid = this.getGrid();
		return grid ? grid.rows : undefined;
	}

	/**
	 * Additionally refuses to sort at the client if the grid has no
	 * {@link Rows} or the rows contain a group.
	 */
	override checkClientSort_(ascending: boolean): boolean {
		const body = this.getMeshBody();
		return !(!body || body.hasGroup()) && super.checkClientSort_(ascending);
	}

	/**
	 * Groups and sorts the rows ({@link Row}) of the grid at the client based on
	 * {@link getSortAscending} or {@link getSortDescending}.
	 *
	 * It does nothing and returns `false` if the grid has no {@link Rows}, if
	 * {@link getSortDirection} is already the requested direction, if the
	 * corresponding sorter is `fromServer`, if the grid is in model mode, or if the
	 * grouping package `zkex.grid` (ZK PE/EE) is not loaded. If the sorter is
	 * `none`, it also stops `evt`. Otherwise, it stops `evt`, regroups the rows and
	 * updates {@link getSortDirection}.
	 *
	 * @param ascending - `true` to use {@link getSortAscending}, `false` to use
	 * {@link getSortDescending}.
	 * @param evt - the event that causes the grouping
	 * @returns whether the rows are grouped.
	 */
	group(ascending: boolean, evt: zk.Event): boolean {
		return this._groupRows(ascending, evt, 'zkex.grid', (body: zul.grid.Rows) => {
			for (;body.firstChild;)
				body.removeChild(body.firstChild);
		}, (cell: zk.Widget | undefined) => {
			let group: zkex.grid.Group;
			if (cell && cell instanceof zul.wgt.Label) {
				group = new zkex.grid.Group();
				group.appendChild(new zul.wgt.Label({
					value: cell.getValue()
				}));
			} else {
				var cc = cell!.firstChild;
				if (cc && cc instanceof zul.wgt.Label) {
					group = new zkex.grid.Group();
					group.appendChild(new zul.wgt.Label({
						value: cc.getValue()
					}));
				} else {
					group = new zkex.grid.Group();
					group.appendChild(new zul.wgt.Label({
						value: msgzul.GRID_OTHER
					}));
				}
			}
			return group;
		});
	}

	/**
	 * Sets the label and asks the parent {@link Columns} to synchronize its column
	 * menu.
	 *
	 * @param label - the label
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 */
	override setLabel(label: string, opts?: Record<string, boolean>): this {
		super.setLabel(label, opts);
		if (this.parent)
			this.parent._syncColMenu();
		return this;
	}

	/**
	 * Shows or hides the column and, if the visibility changes, asks the parent
	 * {@link Columns} to synchronize its column menu.
	 *
	 * @param visible - whether the column is visible
	 * @returns this widget
	 */
	override setVisible(visible: boolean): this {
		if (this.isVisible() != visible) {
			super.setVisible(visible);
			if (this.parent)
				this.parent._syncColMenu();
		}
		return this;
	}

	/**
	 * Handles the `onGroup` event by invoking {@link group} to group the rows.
	 *
	 * If {@link getSortDirection} is `ascending`, it groups descending, if it is
	 * `descending`, it groups ascending. Otherwise, it tries ascending first and
	 * then descending.
	 *
	 * @param evt - the `onGroup` event
	 */
	onGroup(evt: zk.Event): void {
		this._groupNext(evt, (ascending, e) => this.group(ascending, e));
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var n = this.$n_();
		this.domListen_(n, 'onMouseOver')
			.domListen_(n, 'onMouseOut');
		var btn = this.$n('btn');
		if (btn)
			this.domListen_(btn, 'onClick', '_doMenuClick');
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var n = this.$n_();
		this.domUnlisten_(n, 'onMouseOver')
			.domUnlisten_(n, 'onMouseOut');
		var btn = this.$n('btn');
		if (btn)
			this.domUnlisten_(btn, 'onClick', '_doMenuClick');
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_doMouseOver(evt: zk.Event): void {
		if (this.isSortable_()
				|| (this.parent!._menupopup && this.parent!._menupopup != 'none'))
			jq(this.$n_()).addClass(this.$s('hover'));
	}

	/** @internal */
	_doMouseOut(evt: zk.Event): void {
		if (this.isSortable_()
				|| (this.parent!._menupopup && this.parent!._menupopup != 'none')) {
			var $n = jq(this.$n_());
			if (!$n.hasClass(this.$s('visited')))
				$n.removeClass(this.$s('hover'));
		}
	}
}