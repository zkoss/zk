/* Columns.ts

	Purpose:

	Description:

	History:
		Wed Dec 24 15:25:32     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * Defines the columns of a grid.
 * Each child of a columns element should be a {@link Column} element.
 * @defaultValue {@link getZclass}: z-columns.
 */
@zk.WrapClass('zul.grid.Columns')
export class Columns extends zul.mesh.ColumnMenuWidget {
	override parent?: zul.grid.Grid;

	/**
	 * @returns the grid that contains this columns, or `undefined` if it has no
	 * parent. It is the same as `parent`.
	 */
	getGrid(): zul.grid.Grid | undefined {
		return this.parent;
	}

	/**
	 * Rerenders the grid that contains this columns, since the columns are drawn
	 * as a part of the grid, or this widget itself if it has no parent.
	 * It does nothing if this widget is not bound to a desktop.
	 *
	 * @param skipper - ignored if the parent grid is rerendered
	 * @returns this widget
	 */
	override rerender(skipper?: zk.Skipper | number): this {
		if (this.desktop) {
			if (this.parent)
				this.parent.rerender();
			else
				super.rerender(skipper);
		}
		return this;
	}

	/**
	 * Returns `zkex.grid`, the package that provides grouping (ZK PE/EE).
	 */
	override getGroupPackage_(): string {
		return 'zkex.grid';
	}

	/**
	 * Always returns `true`: the `onSize` of this widget is fired after the
	 * pending AU commands are processed ({@link onCommandReady}).
	 */
	override shallFireSizedLaterWhenAddChd_(): boolean {
		zWatch.listen({
			onCommandReady: this
		});
		return true;
	}

	// ZK-4008
	/**
	 * Fires `onSize` on this widget and then stops listening to `onCommandReady`.
	 */
	onCommandReady(): void {
		zUtl.fireSized(this);
		zWatch.unlisten({
			onCommandReady: this
		});
	}
}