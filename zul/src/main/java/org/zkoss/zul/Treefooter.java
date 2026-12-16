/* Treefooter.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 19 15:36:11     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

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
import org.zkoss.zul.impl.FooterElement;

/**
 * A cell of the footer of a {@link Tree}.
 * Its parent must be a {@link Treefoot}. Besides a label and an image, a
 * treefooter can hold any child components.
 *
 * <p>Default {@link #getZclass}: "z-treefooter" (since 5.0.0).
 *
 * @author tomyeh
 */
public class Treefooter extends FooterElement {

	/**
	 * Constructs a treefooter with no label.
	 */
	public Treefooter() {
	}

	/**
	 * Constructs a treefooter with a label.
	 * @param label the label, or null for no label
	 */
	public Treefooter(String label) {
		super(label);
	}

	/**
	 * Constructs a treefooter with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Treefooter(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the tree that this treefooter belongs to, or null if it is not in a tree.
	 * @return the tree, or null if there is none
	 */
	public Tree getTree() {
		final Component comp = getParent();
		return comp != null ? (Tree) comp.getParent() : null;
	}

	/**
	 * Returns the index of this treefooter in its {@link Treefoot}, starting at 0.
	 * It is also the index of the column it belongs to, unless a preceding footer
	 * spans more than one column ({@link org.zkoss.zul.impl.FooterElement#setSpan}).
	 * @return the zero-based index
	 */
	public int getColumnIndex() {
		int j = 0;
		for (Iterator it = getParent().getChildren().iterator(); it.hasNext(); ++j)
			if (it.next() == this)
				break;
		return j;
	}

	/**
	 * Returns the {@link Treecol} at the same index as this treefooter,
	 * or null if there is none.
	 * @return the treecol, or null if there is none
	 */
	public Treecol getTreecol() {
		final Tree tree = getTree();
		if (tree != null) {
			final Treecols cs = tree.getTreecols();
			if (cs != null) {
				final int j = getColumnIndex();
				final List cschs = cs.getChildren();
				if (j < cschs.size())
					return (Treecol) cschs.get(j);
			}
		}
		return null;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		org.zkoss.zul.impl.Utils.renderCrawlableText(getLabel());
	}

	public String getZclass() {
		return _zclass == null ? "z-treefooter" : _zclass;
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Treefoot))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
