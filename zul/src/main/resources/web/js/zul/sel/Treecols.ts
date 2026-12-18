/* Treecols.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:41     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The column headers of a {@link Tree}; its children are {@link Treecol}.
 * @defaultValue {@link getZclass}: z-treecols
 */
@zk.WrapClass('zul.sel.Treecols')
export class Treecols extends zul.mesh.HeadWidget {
	override parent!: zul.sel.Tree | undefined;
	override firstChild!: zul.sel.Treecol | undefined;
	override lastChild!: zul.sel.Treecol | undefined;

	/**
	 * @returns the tree that it belongs to, or `undefined` if it has no parent.
	 */
	getTree(): zul.sel.Tree | undefined {
		return this.parent;
	}

	/**
	 * Shows or hides the headers and, only when the value changes, re-renders the
	 * whole tree.
	 * @param visible - whether to show the headers
	 * @param opts - the options passed to `super`
	 */
	override setVisible(visible: boolean, opts?: Record<string, boolean>): this {
		if (this._visible != visible) {
			super.setVisible(visible, opts);
			this.getTree()!.rerender();
		}
		return this;
	}
}