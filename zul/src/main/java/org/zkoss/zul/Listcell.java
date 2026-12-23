/* Listcell.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug  5 13:06:17     2005, Created by tomyeh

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
 * A cell of a {@link Listitem}. Its parent must be a {@link Listitem}. Besides
 * a label and an image, a cell can hold any child components.
 *
 * <p>Default {@link #getZclass}: "z-listcell" (since 5.0.0).
 *
 * @author tomyeh
 */
public class Listcell extends LabelImageElement {
	private Object _value;
	private AuxInfo _auxinf;

	/**
	 * Constructs a cell with no label.
	 */
	public Listcell() {
	}

	/**
	 * Constructs a cell with a label.
	 * @param label the label, or null for no label
	 */
	public Listcell(String label) {
		super(label);
	}

	/**
	 * Constructs a cell with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Listcell(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the listbox that it belongs to, or null if it is not in a listbox.
	 * @return the listbox, or null if it is not in a listbox
	 */
	public Listbox getListbox() {
		final Component comp = getParent();
		return comp != null ? (Listbox) comp.getParent() : null;
	}

	public String getZclass() {
		return _zclass == null ? "z-listcell" : _zclass;
	}

	public Object clone() {
		final Listcell clone = (Listcell) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/**
	 * Returns the {@link Listheader} at the same column index as this cell,
	 * or null if there is none.
	 * @return the listheader, or null if there is none
	 */
	public Listheader getListheader() {
		final Listbox listbox = getListbox();
		if (listbox != null) {
			final Listhead lcs = listbox.getListhead();
			if (lcs != null) {
				final int j = getColumnIndex();
				final List lcschs = lcs.getChildren();
				if (j < lcschs.size())
					return (Listheader) lcschs.get(j);
			}
		}
		return null;
	}

	/**
	 * Returns the index of this cell in its {@link Listitem}, starting at 0.
	 * @return the index of this cell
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
	 * {@link Listbox#getMaxlength} in the "select" mold of the listbox, otherwise
	 * {@link Listheader#getMaxlength} of the header of this column, or 0 if there is
	 * none.
	 * @return the maximal number of characters, or 0 if there is none
	 */
	public int getMaxlength() {
		final Listbox listbox = getListbox();
		if (listbox == null)
			return 0;
		if (listbox.inSelectMold())
			return listbox.getMaxlength();
		final Listheader lc = getListheader();
		return lc != null ? lc.getMaxlength() : 0;
	}

	/**
	 * Returns the value of this cell. It can be any object you want; it stays on
	 * the server and is not sent to the browser.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null if not set
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this cell. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/**
	 * Returns the number of columns this cell spans.
	 *
	 * <p>Default: 1.
	 * @return the number of columns this cell spans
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
			initAuxInfoForListcell().span = span;
			smartUpdate("span", getSpan());
		}
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the flexible width of a cell,
	 * use {@link Listheader#setHflex(String)} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't need to remove this method, it's used to override super.setHflex().
	}

	/**
	 * Not supported: set the width of the {@link Listheader} instead.
	 * @throws UnsupportedOperationException always
	 */
	public void setWidth(String width) {
		throw new UnsupportedOperationException("Set listheader's width instead");
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (getSpan() > 1)
			renderer.render("span", getSpan());
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Listitem))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	private AuxInfo initAuxInfoForListcell() {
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
