/* Treefoot.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:41     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A row of {@link Treefooter}.
 *
 * Like {@link Treecols}, each tree has at most one {@link Treefoot}.
 * @defaultValue {@link getZclass}: z-treefoot
 */
@zk.WrapClass('zul.sel.Treefoot')
export class Treefoot extends zul.Widget {
	override parent!: zul.sel.Tree | undefined;
	/**
	 * @returns the tree that it belongs to, or `undefined` if it has no parent.
	 */
	getTree(): zul.sel.Tree | undefined {
		return this.parent;
	}

	/** Ignores the argument and always passes `false`: no vertical flex. */
	//bug #3014664
	override setVflex(vflex?: boolean | string): this {
		const vflex0 = false;
		return super.setVflex(vflex0);
	}

	/** Ignores the argument and always passes `false`: no horizontal flex. */
	//bug #3014664
	override setHflex(hflex: boolean | string): this {
		const hflex0 = false;
		return super.setHflex(hflex0);
	}

	override deferRedrawHTML_(out: string[]): void {
		out.push('<tr', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></tr>');
	}
}