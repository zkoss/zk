/* WrongValuesException.java

	Purpose:
		
	Description:
		
	History:
		Oct 16, 2008 10:33:27 AM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown to report multiple {@link WrongValueException}s at once, so that the
 * client shows an error box next to each of their components.
 *
 * @author jumperchen
 * @since 3.6.0
 */
public class WrongValuesException extends OperationException {
	private final WrongValueException[] _wves;

	/** Constructs an exception that aggregates the given wrong value exceptions.
	 * @param wrongValueExs the exceptions to aggregate; the array is kept
	 * as is, not copied
	 * @exception IllegalArgumentException if wrongValueExs is null or empty
	 */
	public WrongValuesException(WrongValueException[] wrongValueExs) {
		if (wrongValueExs == null || wrongValueExs.length == 0)
			throw new IllegalArgumentException();
		_wves = wrongValueExs;
	}

	/** Returns the aggregated exceptions (never null nor empty).
	 * @return the array passed to the constructor, not a copy
	 */
	public WrongValueException[] getWrongValueExceptions() {
		return _wves;
	}
}
