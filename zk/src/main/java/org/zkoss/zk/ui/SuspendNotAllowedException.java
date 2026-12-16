/* SuspendNotAllowedException.java

	Purpose:
		
	Description:
		
	History:
		Mon Apr  9 13:35:26     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown when the current thread cannot be suspended, such as by
 * {@link Executions#wait} when there are already too many suspended threads, or by
 * {@code org.zkoss.zul.Window#doModal} when it is called on a window that is not
 * attached to a page, or, with the event processing thread enabled, on a non-modal
 * window outside an event listener.
 *
 * <p>Deployers can control the maximum number of suspended threads
 * by specifying {@code max-suspended-thread} in {@code zk.xml},
 * or by calling {@link org.zkoss.zk.ui.util.Configuration#setMaxSuspendedThreads}.
 *
 * <p>By default, there is no limit on the number of suspended threads.
 *
 * @author tomyeh
 */
public class SuspendNotAllowedException extends UiException {
	/**
	 * Constructs an exception with a message and a cause.
	 *
	 * @param msg the message
	 * @param cause the cause
	 */
	public SuspendNotAllowedException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/**
	 * Constructs an exception with a message.
	 *
	 * @param s the message
	 */
	public SuspendNotAllowedException(String s) {
		super(s);
	}

	/**
	 * Constructs an exception with a cause.
	 *
	 * @param cause the cause
	 */
	public SuspendNotAllowedException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception with no message. */
	public SuspendNotAllowedException() {
	}

	/**
	 * Constructs an exception with a message code, its format arguments and a cause.
	 *
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public SuspendNotAllowedException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/**
	 * Constructs an exception with a message code, its format argument and a cause.
	 *
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public SuspendNotAllowedException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/**
	 * Constructs an exception with a message code and its format arguments.
	 *
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public SuspendNotAllowedException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/**
	 * Constructs an exception with a message code and its format argument.
	 *
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public SuspendNotAllowedException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/**
	 * Constructs an exception with a message code and a cause.
	 *
	 * @param code the message code
	 * @param cause the cause
	 */
	public SuspendNotAllowedException(int code, Throwable cause) {
		super(code, cause);
	}

	/**
	 * Constructs an exception with a message code.
	 *
	 * @param code the message code
	 */
	public SuspendNotAllowedException(int code) {
		super(code);
	}
}
