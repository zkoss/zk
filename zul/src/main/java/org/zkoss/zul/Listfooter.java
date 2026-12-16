/* Listfooter.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 13 12:42:38     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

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
 * A cell of the footer of a {@link Listbox}.
 * Its parent must be a {@link Listfoot}. Besides a label and an image, a
 * listfooter can hold any child components.
 *
 * <p>Default {@link #getZclass}: "z-listfooter" (since 5.0.0).
 *
 * @author tomyeh
 */
public class Listfooter extends FooterElement {

	/**
	 * Constructs a listfooter with no label.
	 */
	public Listfooter() {
	}

	/**
	 * Constructs a listfooter with a label.
	 * @param label the label, or null for no label
	 */
	public Listfooter(String label) {
		super(label);
	}

	/**
	 * Constructs a listfooter with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Listfooter(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the listbox that this listfooter belongs to, or null if it is not in a listbox.
	 * @return the listbox, or null if it is not in a listbox
	 */
	public Listbox getListbox() {
		final Component comp = getParent();
		return comp != null ? (Listbox) comp.getParent() : null;
	}

	/**
	 * Returns the index of this listfooter in its {@link Listfoot}, starting at 0.
	 * It is also the index of the column it belongs to, unless a preceding footer
	 * spans more than one column ({@link org.zkoss.zul.impl.FooterElement#setSpan}).
	 * @return the index of this listfooter
	 */
	public int getColumnIndex() {
		int j = 0;
		for (Iterator it = getParent().getChildren().iterator(); it.hasNext(); ++j)
			if (it.next() == this)
				break;
		return j;
	}

	/**
	 * Returns the {@link Listheader} at the same index as this listfooter,
	 * or null if there is none.
	 * @return the listheader, or null if there is none
	 */
	public Listheader getListheader() {
		final Listbox listbox = getListbox();
		if (listbox != null) {
			final Listhead lcs = listbox.getListhead();
			if (lcs != null) {
				final int j = getColumnIndex();
				final List<Listheader> lcschs = lcs.getChildren();
				if (j < lcschs.size())
					return lcschs.get(j);
			}
		}
		return null;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		org.zkoss.zul.impl.Utils.renderCrawlableText(getLabel());
	}

	public String getZclass() {
		return _zclass == null ? "z-listfooter" : _zclass;
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Listfoot))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
