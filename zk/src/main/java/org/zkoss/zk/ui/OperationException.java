/* OperationException.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul 27 16:47:06     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.lang.Expectable;

/**
 * A UI exception that is expected to happen, usually caused by the user
 * (such as a wrong input) rather than by a programming error.
 *
 * <p>Because it implements {@link Expectable}, when it is thrown while an
 * event or an AU request is processed, ZK logs it only at debug level instead
 * of as an error; its message is still reported to the user, through the
 * configured error page or, by default, a message box. Thrown while the
 * components of a page are being created (such as in a composer's
 * {@code doAfterCompose}), it is logged with its stack trace like any other
 * error.
 *
 * @author tomyeh
 */
public class OperationException extends UiException implements Expectable {
	/** Constructs an exception with a message and a cause.
	 * @param msg the message
	 * @param cause the chained throwable object
	 */
	public OperationException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with a message.
	 * @param s the message
	 */
	public OperationException(String s) {
		super(s);
	}

	/** Constructs an exception with a cause.
	 * @param cause the chained throwable object
	 */
	public OperationException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception with no message or cause. */
	public OperationException() {
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 * @param fmtArgs the format arguments of the message
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 * @param fmtArg the format argument of the message
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 * @param fmtArgs the format arguments of the message
	 */
	public OperationException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 * @param fmtArg the format argument of the message
	 */
	public OperationException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception from an error code.
	 * @param code the error code, defined in a message properties file
	 */
	public OperationException(int code) {
		super(code);
	}
}
