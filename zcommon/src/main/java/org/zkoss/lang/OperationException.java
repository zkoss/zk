/* OperationException.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 21 13:15:02     2003, Created by tomyeh

Copyright (C) 2003 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.lang;

/**
 * The expectable system exception denoting user's operation errors.
 *
 * @author tomyeh
 */
public class OperationException extends SystemException implements Expectable {
	/** Constructs the exception with a message and a cause.
	 * @param msg the detail message
	 * @param cause the chained throwable object
	 */
	public OperationException(String msg, Throwable cause) {
		super(msg, cause);
	}
	/** Constructs the exception with a message.
	 * @param s the detail message
	 */
	public OperationException(String s) {
		super(s);
	}
	/** Constructs the exception with a cause.
	 * @param cause the chained throwable object
	 */
	public OperationException(Throwable cause) {
		super(cause);
	}
	/** Constructs the exception without a message or cause. */
	public OperationException() {
	}

	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 */
	public OperationException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 */
	public OperationException(int code, Object fmtArg) {
		super(code, fmtArg);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param cause the chained throwable object
	 */
	public OperationException(int code, Throwable cause) {
		super(code, cause);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 */
	public OperationException(int code) {
		super(code);
	}
}
