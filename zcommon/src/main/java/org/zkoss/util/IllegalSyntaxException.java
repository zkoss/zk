/* IllegalSyntaxException.java


	Purpose: 
	Description: 
	History:
	2001/10/25 10:31:13, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.util;

import org.zkoss.lang.SystemException;

/**
 * Represents a syntax error.
 *
 * @author tomyeh
 */
public class IllegalSyntaxException  extends SystemException {
	/** Constructs an IllegalSyntaxException with a message and a cause.
	 *
	 * @param msg the error message
	 * @param cause the chained throwable object
	 */
	public IllegalSyntaxException(String msg, Throwable cause) {
		super(msg, cause);
	}
	/** Constructs an IllegalSyntaxException with a message.
	 *
	 * @param msg the error message
	 */
	public IllegalSyntaxException(String msg) {
		super(msg);
	}
	/** Constructs an IllegalSyntaxException with a cause.
	 *
	 * @param cause the chained throwable object
	 */
	public IllegalSyntaxException(Throwable cause) {
		super(cause);
	}
	/** Constructs an IllegalSyntaxException without any message.
	 */
	public IllegalSyntaxException() {
	}

	/** Constructs an IllegalSyntaxException with an error code, format
	 * arguments and a cause.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 * @param fmtArgs the format arguments
	 * @param cause the chained throwable object
	 */
	public IllegalSyntaxException
	(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}
	/** Constructs an IllegalSyntaxException with an error code, a format
	 * argument and a cause.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 * @param fmtArg the format argument
	 * @param cause the chained throwable object
	 */
	public IllegalSyntaxException
	(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}
	/** Constructs an IllegalSyntaxException with an error code and format arguments.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 * @param fmtArgs the format arguments
	 */
	public IllegalSyntaxException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}
	/** Constructs an IllegalSyntaxException with an error code and a format argument.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 * @param fmtArg the format argument
	 */
	public IllegalSyntaxException(int code, Object fmtArg) {
		super(code, fmtArg);
	}
	/** Constructs an IllegalSyntaxException with an error code and a cause.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 * @param cause the chained throwable object
	 */
	public IllegalSyntaxException(int code, Throwable cause) {
		super(code, cause);
	}
	/** Constructs an IllegalSyntaxException with an error code.
	 *
	 * @param code the error code, which must be defined in one of the message
	 * properties files, e.g., msgsys.properties
	 */
	public IllegalSyntaxException(int code) {
		super(code);
	}
}
