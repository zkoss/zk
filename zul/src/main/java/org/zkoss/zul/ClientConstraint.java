/* ClientConstraint.java

	Purpose:
		
	Description:
		
	History:
		Wed Apr 11 18:11:54     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * An additional interface for a {@link Constraint} that also validates at
 * the client, so the user sees an error without a server round trip.
 * The server still calls {@link Constraint#validate} when the value reaches it.
 *
 * <p>This interface is ignored if the constraint also implements
 * {@link CustomConstraint}: such a constraint is validated at the server only.
 *
 * <p>For example, a constraint that validates with a custom client validator,
 * {@code foo.EvenValidator}, defined in the client package {@code foo}:
 * <pre>{@code
 * public class EvenConstraint implements Constraint, ClientConstraint {
 *     public void validate(Component comp, Object value) throws WrongValueException {
 *         if (value != null && ((Integer) value) % 2 != 0)
 *             throw new WrongValueException(comp, "Only even numbers are allowed");
 *     }
 *     public String getClientConstraint() {
 *         return "new foo.EvenValidator()";
 *     }
 *     public String getClientPackages() {
 *         return "foo";
 *     }
 * }
 * }</pre>
 *
 * @author tomyeh
 * @see Constraint
 * @see CustomConstraint
 */
public interface ClientConstraint {
	/** Returns the client-side validator, or null if this constraint validates
	 * at the server only.
	 *
	 * <p>The returned string is one of the following:
	 * <ul>
	 * <li>A JavaScript expression, such as {@code "new foo.MyValidator()"}.
	 * The client evaluates it, after loading {@link #getClientPackages}, and
	 * uses the result as the validator.</li>
	 * <li>A JavaScript string literal enclosed in single or double quotes,
	 * such as {@code "'no empty'"}. The client creates the widget's own simple
	 * constraint from the enclosed string: {@code zul.inp.SimpleConstraint}, or a
	 * subclass the widget picks, such as {@code zul.inp.SimpleDateConstraint} for a
	 * datebox. The string uses the same syntax as
	 * {@link SimpleConstraint#SimpleConstraint(String)}.</li>
	 * </ul>
	 *
	 * <p>A validator object has the following members. {@code validate} is
	 * required; the others are optional.
	 * <pre>{@code
	 * String validate(Widget wgt, Object value);
	 *     // the error message, or a falsy value if valid
	 * boolean showCustomError(Widget wgt, String errmsg);
	 *     // return true to suppress the default error box
	 * boolean serverValidate;
	 *     // true to have the server validate the value as soon as it passes validate
	 * }</pre>
	 *
	 * @return the JavaScript expression or string literal described above, or
	 * null (or an empty string) to validate at the server only
	 * @since 5.0.0
	 */
	public String getClientConstraint();

	/** Returns the client packages, separated by comma, that the client
	 * loads before evaluating {@link #getClientConstraint}, or null if none
	 * is needed.
	 * <p>For example, {@code "com.foo,com.foo.more"}.
	 * @return the package names separated by comma, or null if none is needed
	 * @since 5.0.0
	 */
	public String getClientPackages();
}
