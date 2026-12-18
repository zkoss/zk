/* Constraint.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 28 13:42:37     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;

/**
 * Validates the value of an input component, such as {@link Textbox} or
 * {@link Intbox}, at the server. {@link Calendar} also accepts a
 * {@link SimpleDateConstraint}, but only to limit the dates the user can pick at
 * the client; it never calls {@link #validate}.
 * Assign one with {@link org.zkoss.zul.impl.InputElement#setConstraint(Constraint)};
 * a constraint string set with
 * {@link org.zkoss.zul.impl.InputElement#setConstraint(String)} becomes a
 * {@link SimpleConstraint}, which covers the common cases (no empty, no zero,
 * a regular expression and so on) without implementing this interface.
 *
 * <p>Two optional interfaces change how a constraint works:
 * <ul>
 * <li>{@link ClientConstraint}: the constraint also validates at the client,
 * so the user gets feedback without a server round trip.</li>
 * <li>{@link CustomConstraint}: the component calls
 * {@link CustomConstraint#showCustomError} instead of showing the default
 * error box. A constraint that implements it is validated at the server only,
 * even if it implements {@link ClientConstraint} too.</li>
 * </ul>
 *
 * <p>For example,
 * <pre>{@code
 * public class EvenConstraint implements Constraint {
 *     public void validate(Component comp, Object value) throws WrongValueException {
 *         if (value != null && ((Integer) value) % 2 != 0)
 *             throw new WrongValueException(comp, "Only even numbers are allowed");
 *     }
 * }
 *
 * intbox.setConstraint(new EvenConstraint());
 * }</pre>
 *
 * @author tomyeh
 * @see CustomConstraint
 * @see ClientConstraint
 */
public interface Constraint {
	/** Verifies whether the value is acceptable.
	 * An {@link org.zkoss.zul.impl.InputElement} calls it when its value is set
	 * at the server (such as {@code setValue}), when the user changes the value
	 * at the client, and when {@link org.zkoss.zul.impl.InputElement#isValid}
	 * or {@code getValue} checks a value that was not validated yet. When the value
	 * is set as text (such as {@code Textbox#setValue} or {@code setText}) or
	 * changed at the client, it skips the call if the value did not change and
	 * was already validated without error.
	 *
	 * @param comp the component being validated
	 * @param value the value to validate, already converted to the type of the
	 * component, such as an {@link Integer} for {@link Intbox}. An empty
	 * {@link Intbox} or {@link Datebox} passes null; an empty {@link Textbox}
	 * passes an empty string.
	 * @throws WrongValueException if the value is not acceptable
	 */
	public void validate(Component comp, Object value) throws WrongValueException;
}
