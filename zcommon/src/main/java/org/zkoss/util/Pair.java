/* Pair.java


	Purpose: 
	Description: 
	History:
	 2001/8/8, Tom M. Yeh: Created.


Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.util;

import org.zkoss.lang.Objects;

/**
 * A pair of keys. It is used with DualHashSet and DualHashMap to
 * represent a pair of keys as an object.
 *
 * @author tomyeh
 */
public class Pair<X, Y> implements java.io.Serializable {
	/** The first key. */
	public final X x;
	/** The second key. */
	public final Y y;

	/** Constructs a pair of the given keys.
	 *
	 * @param x the first key
	 * @param y the second key
	 */
	public Pair(X x, Y y) {
		this.x = x;
		this.y = y;
	}
	/** Constructs a pair whose keys are both null.
	 */
	protected Pair() {
		this(null, null);
	}

	/** Returns the first value of the pair.
	 *
	 * @return the first value
	 */
	public X getX() {
		return this.x;
	}
	/** Returns the second value of the pair.
	 *
	 * @return the second value
	 */
	public Y getY() {
		return this.y;
	}

	public final boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Pair))
			return false;
		final Pair pair = (Pair)o;
		return Objects.equals(x, pair.x) &&
				Objects.equals(y, pair.y);
	}
	public final int hashCode() {
		return Objects.hashCode(x) ^ Objects.hashCode(y);
	}

	public String toString() {
		return '(' + Objects.toString(x) + ", "  + Objects.toString(y) + ')';
	}
}
