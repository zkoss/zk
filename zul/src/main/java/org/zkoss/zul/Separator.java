/* Separator.java

	Purpose:

	Description:

	History:
		Tue Jul 19 12:31:35     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.XulElement;

/**
 * Adds space between components, optionally drawn as a line ({@link #isBar}).
 * A horizontal separator (the default) separates components above and below it;
 * a vertical one separates components on the same line. See also {@link Space}.
 * How the space and the line look depends on the theme.
 *
 * <p>Default {@link #getZclass}: "z-separator".
 *
 * @author tomyeh
 */
public class Separator extends XulElement {
	private String _orient = "horizontal";
	private String _spacing;
	private boolean _bar;

	/**
	 * Constructs a horizontal separator.
	 */
	public Separator() {
	}

	/**
	 * Constructs a separator with the given orient.
	 * @param orient either "horizontal" or "vertical"
	 * @throws WrongValueException if orient is another value or null
	 */
	public Separator(String orient) {
		setOrient(orient);
	}

	/** Returns the orient: "horizontal" or "vertical".
	 * <p>Default: "horizontal" ("vertical" for {@link Space}).
	 * @return "horizontal" or "vertical"
	 * @see #setOrient
	 */
	public String getOrient() {
		return _orient;
	}

	/** Sets the orient.
	 * @param orient either "horizontal" or "vertical"
	 * @throws WrongValueException if orient is another value or null
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException(orient);

		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/** Returns whether it is a horizontal separator.
	 * @return true if the orient is "horizontal"
	 * @since 3.0.4
	 */
	public boolean isHorizontal() {
		return "horizontal".equals(getOrient());
	}

	/** Returns whether it is a vertical separator.
	 * @return true if the orient is "vertical"
	 * @since 3.0.4
	 */
	public boolean isVertical() {
		return "vertical".equals(getOrient());
	}

	/** Returns whether to draw a line in the middle of the separator.
	 * <p>Default: false.
	 * @return true if a line is drawn in the middle
	 * @see #setBar
	 */
	public boolean isBar() {
		return _bar;
	}

	/** Sets whether to draw a line in the middle of the separator.
	 * @param bar true to draw a line in the middle
	 * @see #isBar
	 */
	public void setBar(boolean bar) {
		if (_bar != bar) {
			_bar = bar;
			smartUpdate("bar", _bar);
		}
	}

	/** Returns the size of the separator: its height if horizontal, or its width
	 * if vertical. An explicit {@link #setHeight} (horizontal) or {@link #setWidth}
	 * (vertical) takes precedence.
	 * <p>Default: null, which leaves the size to CSS.
	 * <p>For a vertical bar separator, the default theme draws a 1px line whatever
	 * the spacing or width.
	 * @return the spacing, or null if it is left to CSS
	 * @see #setSpacing
	 */
	public String getSpacing() {
		return _spacing;
	}

	/** Sets the size of the separator.
	 * @param spacing the spacing (such as "0", "5px", "3pt"). It is trimmed;
	 * an empty string ("") is stored as null, but a whitespace-only value is
	 * stored as "".
	 * @see #getSpacing
	 */
	public void setSpacing(String spacing) {
		if (spacing != null)
			if (spacing.length() == 0)
				spacing = null;
			else
				spacing = spacing.trim();

		if (!Objects.equals(_spacing, spacing)) {
			_spacing = spacing;
			smartUpdate("spacing", _spacing);
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-separator" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "spacing", _spacing);
		render(renderer, "orient", _orient);
		render(renderer, "bar", _bar);
	}

	/** Returns false: a separator accepts no children.
	 */
	public boolean isChildable() {
		return false;
	}
}
