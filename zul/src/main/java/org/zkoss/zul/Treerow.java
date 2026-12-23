/* Treerow.java

	Purpose:

	Description:

	History:
		Wed Jul  6 18:56:22     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * The row of a {@link Treeitem}: the cells shown for the item. Its parent must be
 * a {@link Treeitem}, and each child must be a {@link Treecell}, usually one for
 * each column.
 *
 * <p>Default {@link #getZclass}: "z-treerow" (since 5.0.0).
 * @author tomyeh
 */
public class Treerow extends XulElement {
	/**
	 * Constructs an empty treerow.
	 */
	public Treerow() {
	}

	/**
	 * Constructs a treerow with one {@link Treecell} that shows the label.
	 * @param label the label of the first cell
	 * @since 5.0.8
	 */
	public Treerow(String label) {
		setLabel(label);
	}

	/**
	 * Returns the tree that contains this treerow, or null if it is not in a tree.
	 * @return the tree, or null if there is none
	 */
	public Tree getTree() {
		for (Component p = this; (p = p.getParent()) != null;)
			if (p instanceof Tree)
				return (Tree) p;
		return null;
	}

	/**
	 * Returns the level of the {@link Treeitem} of this row. A top-level item is
	 * at level 0.
	 * @return the level, or 0 if this row has no parent
	 */
	public int getLevel() {
		final Component parent = getParent();
		return parent != null ? ((Treeitem) parent).getLevel() : 0;
	}

	/**
	 * Returns the {@link Treechildren} of the parent {@link Treeitem}, that is,
	 * the child items of this row's item, or null if there is none.
	 * @return the treechildren, or null if there is none
	 * @since 2.4.1
	 * @see Treechildren#getLinkedTreerow
	 */
	public Treechildren getLinkedTreechildren() {
		final Component parent = getParent();
		return parent != null ? ((Treeitem) parent).getTreechildren() : null;
	}

	/**
	 * Returns the label of the first {@link Treecell}, or null if there is no cell.
	 * @return the label, or null if there is no cell
	 * @since 5.0.8
	 */
	public String getLabel() {
		final Treecell cell = (Treecell) getFirstChild();
		return cell != null ? cell.getLabel() : null;
	}

	/**
	 * Sets the label of the first {@link Treecell}, creating the cell if there is none.
	 * @param label the label
	 * @see #getLabel
	 * @since 5.0.8
	 */
	public void setLabel(String label) {
		autoFirstCell().setLabel(label);
	}

	/**
	 * Returns the image of the first {@link Treecell}, or null if there is no cell.
	 * @return the URI of the image, or null if there is no cell or the cell has no image
	 * @since 5.0.8
	 */
	public String getImage() {
		final Treecell cell = (Treecell) getFirstChild();
		return cell != null ? cell.getImage() : null;
	}

	/**
	 * Sets the image of the first {@link Treecell}, creating the cell if there is none.
	 * @param image the URI of the image
	 * @see #getImage
	 * @since 5.0.8
	 */
	public void setImage(String image) {
		autoFirstCell().setImage(image);
	}

	private Treecell autoFirstCell() {
		Treecell cell = (Treecell) getFirstChild();
		if (cell == null) {
			cell = new Treecell();
			cell.applyProperties();
			cell.setParent(this);
		}
		return cell;
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of tree components,
	 * use {@link Tree} and {@link Treecol} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't remove this method, it's to override super.setWidth().
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of tree components,
	 * use {@link Tree} and {@link Treecol} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't remove this method, it's to override super.setHflex().
	}

	public String getZclass() {
		return _zclass == null ? "z-treerow" : _zclass;
	}

	public void smartUpdate(String attr, Object value) {
		super.smartUpdate(attr, value);
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Treeitem))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Treecell))
			throw new UiException("Unsupported child for tree row: " + child);
		super.beforeChildAdded(child, refChild);
	}
}
