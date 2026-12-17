/* SimpleDoubleSpinnerConstraint.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Dec 17, 2010 10:04:58 AM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * The constraint {@link Doublespinner#setConstraint(String)} creates from a constraint
 * string: the flags of {@link SimpleConstraint} plus a double range given by
 * {@code min} and {@code max}, such as {@code "no empty, min 0.5 max 9.5"}.
 * See {@link SimpleNumberInputConstraint} for the range syntax.
 *
 * @author jumperchen
 * @since 5.0.6
 */
public class SimpleDoubleSpinnerConstraint extends SimpleNumberInputConstraint<Double> {

	/** Constructs a constraint without flags or range.
	 */
	public SimpleDoubleSpinnerConstraint() {
		super(0);
	}

	/** Constructs a constraint with flags and no range.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 */
	public SimpleDoubleSpinnerConstraint(int flags) {
		super(flags);
	}

	/** Constructs a constraint with a list of constraints separated by comma.
	 * The string is parsed the first time {@link #validate} is called.
	 *
	 * @param constraint a list of constraints separated by comma.
	 * Example: {@code "no negative, max 10"}
	 * @see SimpleNumberInputConstraint#SimpleNumberInputConstraint(String)
	 */
	public SimpleDoubleSpinnerConstraint(String constraint) {
		super(constraint);
	}

	@Override
	protected Double parseValue(String value) {
		return Double.parseDouble(value);
	}
}
