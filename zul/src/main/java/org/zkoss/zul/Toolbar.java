/* Toolbar.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 23 11:33:31     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.XulElement;

/**
 * A toolbar. It lays out its children, usually {@link Toolbarbutton}, in a row
 * or a column ({@link #setOrient}).
 *
 * <p>Mold:
 * <ol>
 * <li>default</li>
 * <li>panel: since 3.5.0, this mold is used for {@link Panel} component as its
 * foot toolbar.</li>
 * </ol>
 * <p>Default {@link #getZclass}: z-toolbar
 *
 * @author tomyeh
 */
public class Toolbar extends XulElement {
	private static final String PRELOAD_IMAGE = "org.zkoss.zul.image.preload";
	private String _orient = "horizontal";
	private String _align = "start";
	private boolean _overflowPopup;
	private String _overflowPopupIconSclass = "z-icon-ellipsis-h";

	/** Creates a horizontal toolbar.
	 */
	public Toolbar() {
	}

	/** Creates a toolbar with the specified orient.
	 * @param orient either "horizontal" or "vertical".
	 * @throws WrongValueException if {@code orient} is null or neither of the two
	 * values
	 */
	public Toolbar(String orient) {
		this();
		setOrient(orient);
	}

	/**
	 * Returns the alignment of any children added to this toolbar. Valid values
	 * are "start", "end" and "center".
	 * <p>Default: "start"
	 * @return the alignment
	 * @see #setAlign
	 * @since 3.5.0
	 */
	public String getAlign() {
		return _align;
	}

	/**
	 * Sets the alignment of any children added to this toolbar. Valid values
	 * are "start", "end" and "center".
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 *
	 * @param align one of "start", "end" and "center"; null is treated as "start"
	 * @throws WrongValueException if {@code align} is none of the valid values
	 * @see #getAlign
	 * @since 3.5.0
	 */
	public void setAlign(String align) {
		if (align == null)
			align = "start";
		if (!"start".equals(align) && !"center".equals(align) && !"end".equals(align))
			throw new WrongValueException("align cannot be " + align);
		if (!Objects.equals(_align, align)) {
			_align = align;
			smartUpdate("align", _align);
		}
	}

	boolean inPanelMold() {
		return "panel".equals(getMold());
	}

	public String getZclass() {
		return _zclass == null ? "z-toolbar" : _zclass;
	}

	/** Returns the orient.
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 * @see #setOrient
	 */
	public String getOrient() {
		return _orient;
	}

	/** Sets the orient.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param orient either "horizontal" or "vertical".
	 * @throws WrongValueException if {@code orient} is null or neither of the two
	 * values
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException("orient cannot be " + orient);

		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/**
	 * Return whether toolbar has a button that shows a popup
	 * which contains those content weren't able to fit in the toolbar.
	 * If overflowPopup is false, toolbar will display multiple rows when content is wider than toolbar.
	 * <p>Default: false.
	 *
	 * @return whether toolbar has a button that shows a popup
	 * @see #setOverflowPopup
	 * @since 8.6.0
	 */
	public boolean isOverflowPopup() {
		return _overflowPopup;
	}

	/**
	 * Set whether toolbar has a button that shows a popup
	 * which contains those content weren't able to fit in the toolbar.
	 * If overflowPopup is false, toolbar will display multiple rows when content is wider than toolbar.
	 *
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 *
	 * @param overflowPopup whether toolbar has a button that shows a popup
	 * @see #isOverflowPopup
	 * @since 8.6.0
	 */
	public void setOverflowPopup(boolean overflowPopup) {
		if (_overflowPopup != overflowPopup) {
			_overflowPopup = overflowPopup;
			smartUpdate("overflowPopup", _overflowPopup);
			if (_overflowPopup)
				setAttribute(PRELOAD_IMAGE, "true");
			else
				removeAttribute(PRELOAD_IMAGE);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (!"horizontal".equals(_orient))
			render(renderer, "orient", _orient);
		if (!"start".equals(_align))
			render(renderer, "align", _align);
		render(renderer, "overflowPopup", _overflowPopup);
		if (!"z-icon-ellipsis-h".equals(_overflowPopupIconSclass))
			render(renderer, "overflowPopupIconSclass", getOverflowPopupIconSclass());
	}

	/**
	 * Returns the overflow sclass name of overflow popup icon of this toolbar.
	 * <p>Default: z-icon-ellipsis-h.
	 * @return the overflow popup icon sclass name of this toolbar.
	 * @see #setOverflowPopupIconSclass
	 * @since 9.6.0
	 */
	public String getOverflowPopupIconSclass() {
		return _overflowPopupIconSclass;
	}

	/**
	 * When {@link #isOverflowPopup} is true, toolbar has a button that shows a popup
	 * users can customize the overflow popup icon.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param overflowPopupIconSclass the icon CSS class, such as
	 * "z-icon-ellipsis-h" (default)
	 * @see #getOverflowPopupIconSclass
	 * @since 9.6.0
	 */
	public void setOverflowPopupIconSclass(String overflowPopupIconSclass) {
		if (!Objects.equals(_overflowPopupIconSclass, overflowPopupIconSclass)) {
			_overflowPopupIconSclass = overflowPopupIconSclass;
			smartUpdate("overflowPopupIconSclass", _overflowPopupIconSclass);
		}
	}
}
