/* Auxheader.java

	Purpose:
		
	Description:
		
	History:
		Wed Oct 24 10:07:12     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.HeaderElement;

/**
 * An auxiliary header. Its parent must be an {@link Auxhead}. It can span several
 * columns ({@link #setColspan}) and rows ({@link #setRowspan}). Its size follows
 * the columns it spans, so it cannot be sized itself.
 *
 * <p>Default {@link #getZclass}: "z-auxheader" (since 3.5.0).
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class Auxheader extends HeaderElement {
	private int _colspan = 1, _rowspan = 1;

	/**
	 * Constructs an auxheader with no label.
	 */
	public Auxheader() {
	}

	/**
	 * Constructs an auxheader with a label.
	 * @param label the label, or null for no label
	 */
	public Auxheader(String label) {
		super(label);
	}

	/**
	 * Constructs an auxheader with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Auxheader(String label, String src) {
		super(label, src);
	}

	/**
	 * Returns the number of columns this header spans.
	 *
	 * <p>Default: 1.
	 * @return the number of columns spanned
	 */
	public int getColspan() {
		return _colspan;
	}

	/**
	 * Sets the number of columns this header spans, like the colspan attribute of an
	 * HTML td element.
	 * @param colspan the number of columns
	 * @throws WrongValueException if colspan is 0 or negative
	 * @see #getColspan
	 */
	public void setColspan(int colspan) throws WrongValueException {
		if (colspan <= 0)
			throw new WrongValueException("Positive only");
		if (_colspan != colspan) {
			_colspan = colspan;
			smartUpdate("colspan", _colspan);
		}
	}

	/**
	 * Returns the number of rows this header spans.
	 *
	 * <p>Default: 1.
	 * @return the number of rows spanned
	 */
	public int getRowspan() {
		return _rowspan;
	}

	/**
	 * Sets the number of rows this header spans, like the rowspan attribute of an
	 * HTML td element.
	 * @param rowspan the number of rows
	 * @throws WrongValueException if rowspan is 0 or negative
	 * @see #getRowspan
	 */
	public void setRowspan(int rowspan) throws WrongValueException {
		if (rowspan <= 0)
			throw new WrongValueException("Positive only");
		if (_rowspan != rowspan) {
			_rowspan = rowspan;
			smartUpdate("rowspan", _rowspan);
		}
	}

	/**
	 * Not supported: an auxheader cannot set its height.
	 * @throws UiException always
	 * @since 8.0.0
	 */
	@Override
	public void setHeight(String height) {
		throw new UiException("Not allowed to set height in auxhead.");
	}

	/**
	 * Not supported: an auxheader cannot set its width.
	 * @throws UiException always
	 * @since 8.0.0
	 */
	@Override
	public void setWidth(String width) {
		throw new UiException("Not allowed to set width in auxhead.");
	}

	/**
	 * Not supported: an auxheader cannot set its vflex.
	 * @throws UiException always
	 * @since 8.0.0
	 */
	@Override
	public void setVflex(String flex) {
		throw new UiException("Not allowed to set vflex in auxhead.");
	}

	/**
	 * Not supported: an auxheader cannot set its hflex.
	 * @throws UiException always
	 * @since 8.0.0
	 */
	@Override
	public void setHflex(String flex) {
		throw new UiException("Not allowed to set hflex in auxhead.");
	}

	public String getZclass() {
		return _zclass == null ? "z-auxheader" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_colspan != 1)
			renderer.render("colspan", _colspan);
		if (_rowspan != 1)
			renderer.render("rowspan", _rowspan);
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Auxhead))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
