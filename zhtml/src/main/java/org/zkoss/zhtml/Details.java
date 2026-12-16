/* Details.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:19:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <details>} element: a disclosure widget that shows its content only when open; a
 * {@link Summary} child gives its label.
 *
 * @author jameschu
 */
public class Details extends AbstractTag {
	/**
	 * Constructs a {@code <details>} element.
	 */
	public Details() {
		super("details");
	}
	/**
	 * Returns whether the {@code open} attribute was set to {@code true}; the attribute shows the
	 * details. It also returns {@code false} after {@code setOpen(false)}, which still renders the
	 * attribute. The user opening or closing the details is not sent to the server, so it does not
	 * change this value.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code open} attribute is set to {@code true},
	 * otherwise {@code false}
	 * @since 8.5.1
	 */
	public boolean isOpen() {
		Boolean open = (Boolean) getDynamicProperty("open");
		return open != null && open;
	}

	/**
	 * Sets whether the details are shown (the {@code open} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param open the value; {@code false} is rendered as {@code open="false"} rather than
	 * removing the attribute, and browsers still treat the attribute as on
	 * @see #isOpen
	 * @since 8.5.1
	 */
	public void setOpen(boolean open) throws WrongValueException {
		setDynamicProperty("open", open);
	}
}
