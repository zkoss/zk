/* Constrainted.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 28 13:52:43     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.ext;

import org.zkoss.zul.Constraint;

/**
 * Decorates a component whose value is constrained by a {@link Constraint}.
 *
 * @author tomyeh
 */
public interface Constrainted {
	/** Sets the constraint.
	 * <p>Default: null (means no constraint at all).
	 * @param constr the constraint, or null to remove the constraint
	 * @see #getConstraint
	 */
	public void setConstraint(Constraint constr);

	/** Returns the constraint, or null if no constraint at all.
	 * @return the constraint, or null
	 */
	public Constraint getConstraint();
}
