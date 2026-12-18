/* PropertyNotFoundException.java

	Purpose:
		
	Description:
		
	History:
		Wed Apr 16 15:38:52     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.UiException;

/**
 * Thrown when a property (a.k.a., a method of a component) is not found,
 * e.g., when {@link Property#assign} cannot find the setter of a property.
 * @author tomyeh
 * @since 3.0.5
 */
public class PropertyNotFoundException extends UiException {
	/** Constructs an exception with a message and a cause.
	 *
	 * @param msg the detail message
	 * @param cause the cause, or null if unknown
	 */
	public PropertyNotFoundException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with a message.
	 *
	 * @param s the detail message
	 */
	public PropertyNotFoundException(String s) {
		super(s);
	}

	/** Constructs an exception with a cause.
	 *
	 * @param cause the cause, or null if unknown
	 */
	public PropertyNotFoundException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception without a message or a cause.
	 */
	public PropertyNotFoundException() {
	}

	/** Constructs an exception with an error code, format arguments and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 * @param cause the cause, or null if unknown
	 */
	public PropertyNotFoundException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with an error code, a format argument and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 * @param cause the cause, or null if unknown
	 */
	public PropertyNotFoundException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with an error code and format arguments.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 */
	public PropertyNotFoundException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with an error code and a format argument.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 */
	public PropertyNotFoundException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with an error code and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param cause the cause, or null if unknown
	 */
	public PropertyNotFoundException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with an error code.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 */
	public PropertyNotFoundException(int code) {
		super(code);
	}
}
