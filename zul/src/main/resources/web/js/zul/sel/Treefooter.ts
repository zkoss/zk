/* Treefooter.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:42     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A column of the footer of a tree ({@link Tree}).
 * Its parent must be {@link Treefoot}.
 *
 * Unlike {@link Treecol}, you could place any child in a tree footer.
 * Note: {@link Treecell} also accepts children.
 * @defaultValue {@link getZclass}: z-treefooter
 */
@zk.WrapClass('zul.sel.Treefooter')
export class Treefooter extends zul.mesh.FooterWidget {
	// NOTE: The parent of Treefooter should be Treefoot, but Treefoot is not a HeadWidget.
	// override parent!: zul.sel.Treefoot | null;

	/**
	 * @returns the tree that this belongs to, or `undefined` if not available.
	 */
	getTree(): zul.sel.Tree | undefined {
		return this.getMeshWidget() as zul.sel.Tree | undefined;
	}

	/**
	 * @returns the tree header that is in the same column as
	 * this footer, or `undefined` if not available.
	 */
	getTreecol(): zul.sel.Treecol | undefined {
		return this.getHeaderWidget() as zul.sel.Treecol | undefined;
	}

	/**
	 * Returns the maximal length for this cell: the same as the corresponding
	 * {@link getTreecol}'s {@link Treecol.getMaxlength}.
	 * @returns the maximal length, or `0` if there is no corresponding header.
	 * @since 5.0.5
	 */
	getMaxlength(): number {
		var tc = this.getTreecol();
		return tc ? tc.getMaxlength()! : 0;
	}

	override domLabel_(): string {
		return zUtl.encodeXML(this.getLabel(), {maxlength: this.getMaxlength()});
	}
}