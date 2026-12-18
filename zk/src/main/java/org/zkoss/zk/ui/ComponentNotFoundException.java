/* ComponentNotFoundException.java

	Purpose:
		
	Description:
		
	History:
		Sun Jun  5 12:05:40     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown when a requested component, page, desktop or component definition
 * cannot be found, such as by {@link Component#getFellow},
 * {@link Desktop#getPage} or
 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#setDefinition(String)}.
 *
 * @author tomyeh
 */
public class ComponentNotFoundException extends UiException {
	/** Constructs an exception with the given message and cause.
	 * @param msg the message
	 * @param cause the cause
	 */
	public ComponentNotFoundException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with the given message.
	 * @param s the message
	 */
	public ComponentNotFoundException(String s) {
		super(s);
	}

	/** Constructs an exception with the given cause.
	 * @param cause the cause
	 */
	public ComponentNotFoundException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception without a message.
	 */
	public ComponentNotFoundException() {
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public ComponentNotFoundException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public ComponentNotFoundException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public ComponentNotFoundException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public ComponentNotFoundException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param cause the cause
	 */
	public ComponentNotFoundException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 */
	public ComponentNotFoundException(int code) {
		super(code);
	}
}
