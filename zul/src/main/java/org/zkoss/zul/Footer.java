/* Footer.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 19 12:27:04     2007, Created by tomyeh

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
 * A cell of the footer of a {@link Grid}.
 * Its parent must be a {@link Foot}. Besides a label and an image, a footer can
 * hold any child components.
 *
 * <p>Default {@link #getZclass}: "z-footer" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Footer extends FooterElement {

	/**
	 * Constructs a footer with no label.
	 */
	public Footer() {
	}

	/**
	 * Constructs a footer with a label.
	 * @param label the label, or null for no label
	 */
	public Footer(String label) {
		super(label);
	}

	/**
	 * Constructs a footer with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Footer(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the grid that this footer belongs to, or null if it is not in a grid.
	 * @return the grid, or null if the footer is not in a grid
	 */
	public Grid getGrid() {
		final Component comp = getParent();
		return comp != null ? (Grid) comp.getParent() : null;
	}

	/**
	 * Returns the index of this footer in its {@link Foot}, starting at 0.
	 * It is also the index of the column it belongs to, unless a preceding footer
	 * spans more than one column ({@link org.zkoss.zul.impl.FooterElement#setSpan}).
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
	 * Returns the column at the same index as this footer, or null if there is none.
	 * @return the column, or null if there is none
	 */
	public Column getColumn() {
		final Grid grid = getGrid();
		if (grid != null) {
			final Columns cs = grid.getColumns();
			if (cs != null) {
				final int j = getColumnIndex();
				final List<Column> cschs = cs.getChildren();
				if (j < cschs.size())
					return cschs.get(j);
			}
		}
		return null;
	}

	public String getZclass() {
		return _zclass == null ? "z-footer" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		org.zkoss.zul.impl.Utils.renderCrawlableText(getLabel());
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Foot))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
