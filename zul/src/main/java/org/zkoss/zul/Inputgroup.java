/* Inputgroup.java

		Purpose:

		Description:

		History:
				Thu Mar 07 16:33:47 CST 2019, Created by charlesqiu

Copyright (C) 2019 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.InputElement;
import org.zkoss.zul.impl.LabelImageElement;
import org.zkoss.zul.impl.XulElement;

/**
 * A container that joins an input with the components placed before or after
 * it, such as a label or a button, so they look like one form field.
 *
 * <h2>Accepted child components</h2>
 * <ul>
 *     <li>{@link Label}</li>
 *     <li>{@link InputElement}, such as {@link Textbox}</li>
 *     <li>{@link LabelImageElement}, such as {@link Button}</li>
 * </ul>
 * Adding any other component throws {@link UiException}.
 * <pre>{@code
 * <inputgroup>
 *     <label value="https://"/>
 *     <textbox/>
 *     <button iconSclass="z-icon-search"/>
 * </inputgroup>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: z-inputgroup.
 *
 * @since 9.0.0
 * @author charlesqiu, rudyhuang
 */
public class Inputgroup extends XulElement {
	private boolean _vertical;

	/**
	 * Returns whether it is a vertical orientation, i.e., {@link #getOrient}
	 * is "vertical".
	 * <p>Default: false
	 *
	 * @return whether it is a vertical orientation
	 */
	public boolean isVertical() {
		return _vertical;
	}

	/**
	 * Returns the orientation: "horizontal" to lay out the children in a row,
	 * "vertical" in a column.
	 * <p>Default: "horizontal"
	 * @return {@code "horizontal"} or {@code "vertical"}
	 */
	public String getOrient() {
		return _vertical ? "vertical" : "horizontal";
	}

	/**
	 * Sets the orientation.
	 *
	 * @param orient either "horizontal" or "vertical".
	 * @exception WrongValueException if {@code orient} is neither, null included
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient)) {
			throw new WrongValueException("orient cannot be " + orient);
		}
		boolean vertical = "vertical".equals(orient);
		if (_vertical != vertical) {
			_vertical = vertical;
			smartUpdate("vertical", _vertical);
		}
	}

	/** {@inheritDoc}
	 * @exception UiException if the child is not a {@link Label}, an
	 * {@link InputElement} or a {@link LabelImageElement}
	 */
	@Override
	public void beforeChildAdded(Component child, Component insertBefore) {
		if (!(child instanceof Label) && !(child instanceof InputElement)
				&& !(child instanceof LabelImageElement)) {
			throw new UiException("Unsupported child: " + child);
		}
		super.beforeChildAdded(child, insertBefore);
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer)
			throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "vertical", _vertical);
	}
}
