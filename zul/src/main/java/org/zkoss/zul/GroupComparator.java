/* GroupComparator.java

	Purpose:
		
	Description:
		
	History:
		Wed Sep  3 10:31:01     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Comparator;

/**
 * A comparator that also tells which group an object belongs to, used by
 * {@link GroupsModelArray} to group its data.
 *
 * <p>{@link #compareGroup} decides whether two objects are in the same group
 * (zero) and orders the groups; {@link #compare} orders the objects within a
 * group. {@link GroupsModelArray} calls {@link #compare} only for two objects
 * of the same group.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public interface GroupComparator<D> extends Comparator<D> {
	/** Compares the groups of the two arguments.
	 *
	 * <ul>
	 * <li>{@code compareGroup(x, y) == 0}: x and y are in the same group.</li>
	 * <li>{@code compareGroup(x, y) > 0}: x and y are in different groups,
	 * and x's group comes after y's group.</li>
	 * <li>{@code compareGroup(x, y) < 0}: x and y are in different groups,
	 * and x's group comes before y's group.</li>
	 * </ul>
	 *
	 * @param o1 the first object
	 * @param o2 the second object
	 * @return zero, a positive or a negative integer as described above
	 */
	public int compareGroup(D o1, D o2);
}
