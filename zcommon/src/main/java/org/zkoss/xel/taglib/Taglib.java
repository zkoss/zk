/* Taglib.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul  6 09:03:10     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.xel.taglib;

/**
 * Represents a taglib.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class Taglib {
	private final String _prefix, _uri;

	/** Constructs a taglib.
	 *
	 * @param prefix the prefix of the taglib. It cannot be null.
	 * @param uri the URI of the taglib. It cannot be null.
	 * @throws NullPointerException if prefix or uri is null
	 */
	public Taglib(String prefix, String uri) {
		if (prefix == null || uri == null)
			throw new NullPointerException();
		_prefix = prefix;
		_uri = uri;
	}

	/** Returns the prefix.
	 * @return the prefix
	 */
	public String getPrefix() {
		return _prefix;
	}
	/** Returns the uri.
	 * @return the URI
	 */
	public String getURI() {
		return _uri;
	}

	public String toString() {
		return "[prefix: "+_prefix+" uri="+_uri+']';
	}
	public int hashCode() {
		return _prefix.hashCode() + _uri.hashCode();
	}
	public boolean equals(Object o) {
		if (this == o) return true;
		return o instanceof Taglib
			&& ((Taglib)o)._prefix.equals(_prefix)
			&& ((Taglib)o)._uri.equals(_uri);
	}
}
