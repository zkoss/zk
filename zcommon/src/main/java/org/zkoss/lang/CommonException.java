/* CommonException.java


	Purpose: The most fundamental non-runtime exception
	Description: 
	History:
	 2001/6/1, Tom M. Yeh: Created.


Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.lang;

import org.zkoss.mesg.Messageable;

/**
 * The most fundamental non-runtime exception of Potix classes.
 * All exceptions specific to Potix classes must derive from
 * SystemException or CommonException.
 *
 * <p>SystemException indicates programming bugs, while
 * CommonException indicates exceptional cases.
 *
 * @author tomyeh
 * @see SystemException
 */
public class CommonException extends Exception implements Messageable {
	/** The message code, or {@link #NULL_CODE} if the exception is not
	 * constructed with a code.
	 */
	protected int _code = NULL_CODE;

	/**
	 * Constructs an CommonException by specifying message directly.
	 * @param msg the detail message
	 * @param cause the chained throwable object
	 */
	public CommonException(String msg, Throwable cause) {
		super(msg, cause);
	}
	/** Constructs the exception with the given message.
	 * @param msg the detail message
	 */
	public CommonException(String msg) {
		super(msg);
	}
	/** Constructs the exception with the given cause.
	 * @param cause the chained throwable object
	 */
	public CommonException(Throwable cause) {
		super(cause);
	}
	/** Constructs the exception without a message or cause. */
	public CommonException() {
	}

	/**
	 * Constructs an CommonException by use of an error code.
	 * The error code must be defined in
	 * one of properties files, e.g., msgsys.properties.
	 *
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 * @param cause the chained throwable object
	 */
	public CommonException(int code, Object[] fmtArgs, Throwable cause) {
		super(Exceptions.getMessage(code, fmtArgs), cause);
		_code = code;
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 * @param cause the chained throwable object
	 */
	public CommonException(int code, Object fmtArg, Throwable cause) {
		super(Exceptions.getMessage(code, fmtArg), cause);
		_code = code;
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 */
	public CommonException(int code, Object[] fmtArgs) {
		super(Exceptions.getMessage(code, fmtArgs));
		_code = code;
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 */
	public CommonException(int code, Object fmtArg) {
		super(Exceptions.getMessage(code, fmtArg));
		_code = code;
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param cause the chained throwable object
	 */
	public CommonException(int code, Throwable cause) {
		super(Exceptions.getMessage(code), cause);
		_code = code;
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 */
	public CommonException(int code) {
		super(Exceptions.getMessage(code));
		_code = code;
	}

	/** Returns the message code.
	 * @return the message code, or {@link #NULL_CODE} if the exception is not
	 * constructed with a code
	 */
	public final int getCode() {
		return _code;
	}
}
