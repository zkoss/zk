/* SimpleSpinnerConstraint.java

	Purpose:
		
	Description:
		
	History:
		Fri Mar 14 10:26:55 TST 2008, Created by gracelin

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * The constraint {@link Spinner#setConstraint(String)} creates from a constraint
 * string: the flags of {@link SimpleConstraint} plus an integer range given by
 * {@code min} and {@code max}, such as {@code "no empty, min 0 max 100"}.
 * See {@link SimpleNumberInputConstraint} for the range syntax.
 *
 * @author gracelin
 * @since 3.5.0
 */
public class SimpleSpinnerConstraint extends SimpleNumberInputConstraint<Integer> {

	/** Constructs a constraint without flags or range.
	 */
	public SimpleSpinnerConstraint() {
		super(0);
	}

	/** Constructs a constraint with flags and no range.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 */
	public SimpleSpinnerConstraint(int flags) {
		super(flags);
	}

	/** Constructs a constraint with a list of constraints separated by comma.
	 * The string is parsed the first time {@link #validate} is called.
	 *
	 * @param constraint a list of constraints separated by comma.
	 * Example: {@code "no negative, max 10"}
	 * @see SimpleNumberInputConstraint#SimpleNumberInputConstraint(String)
	 */
	public SimpleSpinnerConstraint(String constraint) {
		super(constraint);
	}

	@Override
	protected Integer parseValue(String value) {
		return Integer.parseInt(value);
	}
}
