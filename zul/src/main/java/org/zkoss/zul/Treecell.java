/* Treecell.java

	Purpose:

	Description:

	History:
		Wed Jul  6 18:56:30     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Iterator;
import java.util.List;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * A cell of a {@link Treerow}. Its parent must be a {@link Treerow}. Besides a
 * label and an image, a treecell can hold any child components; they are placed
 * after the image and the label.
 *
 * <p>Default {@link #getZclass}: "z-treecell" (since 5.0.0).
 * @author tomyeh
 */
public class Treecell extends LabelImageElement {
	private AuxInfo _auxinf;

	/**
	 * Constructs a treecell with no label.
	 */
	public Treecell() {
	}

	/**
	 * Constructs a treecell with a label.
	 * @param label the label, or null for no label
	 */
	public Treecell(String label) {
		super(label);
	}

	/**
	 * Constructs a treecell with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Treecell(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the tree that contains this treecell, or null if it is not in a tree.
	 * @return the tree, or null
	 */
	public Tree getTree() {
		for (Component n = this; (n = n.getParent()) != null;)
			if (n instanceof Tree)
				return (Tree) n;
		return null;
	}

	/**
	 * Returns the {@link Treecol} at the same column index as this cell,
	 * or null if there is none.
	 * @return the treecol, or null
	 */
	public Treecol getTreecol() {
		final Tree tree = getTree();
		if (tree != null) {
			final Treecols lcs = tree.getTreecols();
			if (lcs != null) {
				final int j = getColumnIndex();
				final List lcschs = lcs.getChildren();
				if (j < lcschs.size())
					return (Treecol) lcschs.get(j);
			}
		}
		return null;
	}

	/**
	 * Returns the index of this cell in its {@link Treerow}, starting at 0.
	 * @return the index, starting at 0
	 */
	public int getColumnIndex() {
		int j = 0;
		for (Iterator it = getParent().getChildren().iterator(); it.hasNext(); ++j)
			if (it.next() == this)
				break;
		return j;
	}

	/**
	 * Returns the maximal number of characters of the label shown in this cell:
	 * {@link Treecol#getMaxlength} of the column of this cell, or 0 (no limit) if
	 * there is none.
	 * @return the maximal length, or 0 for no limit
	 */
	public int getMaxlength() {
		final Tree tree = getTree();
		if (tree == null)
			return 0;
		final Treecol lc = getTreecol();
		return lc != null ? lc.getMaxlength() : 0;
	}

	/**
	 * Returns the level of the {@link Treeitem} of this cell. A top-level item is
	 * at level 0.
	 * @return the level, 0 for a top-level item
	 */
	public int getLevel() {
		final Component parent = getParent();
		return parent != null ? ((Treerow) parent).getLevel() : 0;
	}

	/**
	 * Returns the number of columns this cell spans.
	 *
	 * <p>Default: 1.
	 * @return the number of columns
	 */
	public int getSpan() {
		return _auxinf != null ? _auxinf.span : 1;
	}

	/**
	 * Sets the number of columns this cell spans, like the colspan attribute of an
	 * HTML td element.
	 * @param span the number of columns
	 * @see #getSpan
	 */
	public void setSpan(int span) {
		if (getSpan() != span) {
			initAuxInfoForTreecell().span = span;
			smartUpdate("colspan", getSpan());
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-treecell" : _zclass;
	}

	public Object clone() {
		final Treecell clone = (Treecell) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/**
	 * Returns the width of the {@link Treecol} of this cell, or null if there is none.
	 */
	public String getWidth() {
		final Treecol col = getTreecol();
		return col != null ? col.getWidth() : null;
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the width of a cell,
	 * use {@link Treecol#setWidth(String)} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't remove this method, it's to override super.setWidth().
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the flexible width of a cell,
	 * use {@link Treecol#setHflex(String)} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't remove this method, it's to override super.setHflex().
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (getSpan() > 1)
			renderer.render("colspan", getSpan());
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Treerow))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	private AuxInfo initAuxInfoForTreecell() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private int span = 1;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
