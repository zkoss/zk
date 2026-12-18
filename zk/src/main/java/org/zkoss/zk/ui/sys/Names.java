/* Names.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug  2 15:03:50     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Utilities about variable's names.
 *
 * @author tomyeh
 */
public class Names {
	private Names() {
	}

	private static final Set<String> _reves;

	static {
		Set<String> reves = new HashSet<String>();
		final String[] rs = new String[] { "arg", "desktop", "event", "page", "self", "session", "spaceOwner" };
		for (int j = rs.length; --j >= 0;)
			reves.add(rs[j]);
		_reves = Collections.unmodifiableSet(reves);
	}

	/** Returns a set of readonly reserved words.
	 * They are <code>arg</code>, <code>desktop</code>, <code>event</code>,
	 * <code>page</code>, <code>self</code>, <code>session</code> and
	 * <code>spaceOwner</code>.
	 *
	 * @return an unmodifiable set of the reserved names
	 */
	public static final Set<String> getReservedNames() {
		return _reves;
	}

	/** Returns whether the specified name is valid.
	 * A name is valid if it is not {@link #isReserved reserved} and consists
	 * only of the letters a-z and A-Z, the digits and the underscore
	 * (an empty name is valid, too).
	 * name must not be null.
	 *
	 * @param name the name to test; it cannot be null
	 * @return true if the name is valid
	 */
	public static final boolean isValid(String name) {
		if (isReserved(name))
			return false;

		for (int j = name.length(); --j >= 0;) {
			final char cc = name.charAt(j);
			if ((cc < '0' || cc > '9') && (cc < 'a' || cc > 'z') && (cc < 'A' || cc > 'Z') && cc != '_')
				return false;
		}
		return true;
	}

	/** Returns whether the specified name is reserved.
	 * If true, you cannot use it in zscript (and EL).
	 *
	 * @param name the name to test
	 * @return true if the name is one of {@link #getReservedNames}
	 */
	public static final boolean isReserved(String name) {
		return _reves.contains(name);
	}
}
