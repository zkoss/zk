/* DesktopUnavailableException.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug  3 17:31:08     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown when the desktop being accessed is no longer available.
 * It is typically thrown by {@link Executions#activate} or
 * {@link Executions#schedule} in a server push when the desktop has been
 * destroyed, such as when the user closed the browser tab.
 *
 * @author tomyeh
 * @see Executions#activate
 * @since 3.0.0
 */
public class DesktopUnavailableException extends UiException {
	/** Constructs an exception with the given message and cause.
	 * @param msg the message
	 * @param cause the cause
	 */
	public DesktopUnavailableException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with the given message.
	 * @param s the message
	 */
	public DesktopUnavailableException(String s) {
		super(s);
	}

	/** Constructs an exception with the given cause.
	 * @param cause the cause
	 */
	public DesktopUnavailableException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception without a message.
	 */
	public DesktopUnavailableException() {
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public DesktopUnavailableException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public DesktopUnavailableException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public DesktopUnavailableException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public DesktopUnavailableException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param cause the cause
	 */
	public DesktopUnavailableException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 */
	public DesktopUnavailableException(int code) {
		super(code);
	}
}
