/* Dialog.java

	Purpose:
		
	Description:
		
	History:
		4:47 PM 2023/8/22, Created by jumperchen

Copyright (C) 2023 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <dialog>} element: a dialog box, such as a modal or a non-modal popup.
 *
 * @author jumperchen
 * @since 10.0.0
 */
public class Dialog extends AbstractTag {
	/**
	 * Constructs a {@code <dialog>} element.
	 */
	public Dialog() {
		super("dialog");
	}

	/**
	 * Returns whether the {@code open} attribute is set to {@code true}, the value last set by
	 * {@link #setOpen}. It does not tell whether the browser shows the dialog: after
	 * {@code setOpen(false)} the dialog is still shown, and closing it at the client, such as by
	 * pressing Esc, is not sent to the server.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code open} attribute is set to {@code true},
	 * otherwise {@code false}
	 */
	public boolean isOpen() {
		Boolean open = (Boolean) getDynamicProperty("open");
		return open != null && open;
	}

	/**
	 * Sets whether the dialog is shown (the {@code open} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param open the value; {@code false} is rendered as {@code open="false"} rather than
	 * removing the attribute, and browsers still treat the attribute as on
	 * @see #isOpen
	 */
	public void setOpen(boolean open) throws WrongValueException {
		setDynamicProperty("open", open);
	}
}
