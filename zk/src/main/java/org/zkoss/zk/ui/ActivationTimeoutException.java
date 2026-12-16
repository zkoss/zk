/* ActivationTimeoutException.java

	Purpose:
		
	Description:
		
	History:
		Sun Jan  7 2013, Created by tomyeh

Copyright (C) 2013 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown when an execution gives up waiting to activate a desktop that another
 * execution is still using.
 *
 * <p>It is thrown only if the library property
 * {@code org.zkoss.zk.ui.activate.wait.retry.timeout} is set to a positive
 * number of milliseconds and {@code org.zkoss.zk.ui.activate.wait.retry.abort}
 * is {@code true}; otherwise the execution keeps waiting.
 *
 * @author tomyeh
 * @since 6.5.2
 */
public class ActivationTimeoutException extends UiException {
	/** Constructs an exception with the message and the cause.
	 * @param msg the detail message
	 * @param cause the cause
	 */
	public ActivationTimeoutException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with the message.
	 * @param s the detail message
	 */
	public ActivationTimeoutException(String s) {
		super(s);
	}

	/** Constructs an exception with the cause.
	 * @param cause the cause
	 */
	public ActivationTimeoutException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception without a message. */
	public ActivationTimeoutException() {
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the format arguments
	 * @param cause the cause
	 */
	public ActivationTimeoutException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the format argument
	 * @param cause the cause
	 */
	public ActivationTimeoutException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the format arguments
	 */
	public ActivationTimeoutException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the format argument
	 */
	public ActivationTimeoutException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param cause the cause
	 */
	public ActivationTimeoutException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 */
	public ActivationTimeoutException(int code) {
		super(code);
	}
}
