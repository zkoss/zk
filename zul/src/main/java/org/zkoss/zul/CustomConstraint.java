/* CustomConstraint.java

	Purpose:
		
	Description:
		
	History:
		Wed Apr 11 17:59:43     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;

/**
 * An additional interface for a {@link Constraint} that shows the error
 * message itself instead of the default error box. The input component calls
 * {@link #showCustomError} rather than opening the error box.
 *
 * <p>A constraint that implements this interface is validated at the server
 * only: if it also implements {@link ClientConstraint}, the client constraint
 * is ignored. To show a custom error at the client instead, let the client
 * validator returned by {@link ClientConstraint#getClientConstraint} implement
 * {@code showCustomError}, as described there.
 *
 * <p>For example,
 * <pre>{@code
 * public class MyConstraint implements Constraint, CustomConstraint {
 *     public void validate(Component comp, Object value) throws WrongValueException {
 *         if (value == null || ((String) value).isEmpty())
 *             throw new WrongValueException(comp, "Required");
 *     }
 *     public void showCustomError(Component comp, WrongValueException ex) {
 *         errorLabel.setValue(ex != null ? ex.getMessage() : "");
 *     }
 * }
 * }</pre>
 *
 * @author tomyeh
 * @see Constraint
 * @see ClientConstraint
 */
public interface CustomConstraint {
	/** Displays or clears the error message in a custom way.
	 * For an {@link org.zkoss.zul.impl.InputElement}, it is called with
	 * the exception when a {@link WrongValueException} of the component is
	 * handled (such as one thrown by {@link Constraint#validate} while the
	 * user's input is processed, or a value the component cannot convert),
	 * and with null after {@link Constraint#validate} accepts a value (but not
	 * when the validation is only a check by
	 * {@link org.zkoss.zul.impl.InputElement#isValid}).
	 * An exception thrown by this method is logged and ignored.
	 *
	 * @param comp the component being validated
	 * @param ex the error to display, or null to clear the error message
	 */
	public void showCustomError(Component comp, WrongValueException ex);
}
