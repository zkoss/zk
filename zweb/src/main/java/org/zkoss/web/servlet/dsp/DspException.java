/* DspException.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 30 10:06:53     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp;

import org.zkoss.lang.Exceptions;
import org.zkoss.lang.SystemException;

/**
 * Represents a DSP exception.
 *
 * @author tomyeh
 * @since 3.0.7
 */
public class DspException extends SystemException {
	/** Utilities.
	 *
	 * <p>The reason to use a class to hold static utilities is we can
	 * override the method's return type later.
	 */
	public static class Aide {
		/** Converts an exception to DspException if it is
		 * not RuntimeException nor Error.
		 * @param t the exception to convert; a RuntimeException or Error (after
		 * unwrapping InvocationTargetException and UndeclaredThrowableException)
		 * is thrown as is
		 * @return the exception itself or the first DspException found in its causes, or
		 * a new DspException that wraps it
		 * @see Exceptions#wrap
		 */
		public static DspException wrap(Throwable t) {
			return (DspException) Exceptions.wrap(t, DspException.class);
		}

		/** Converts an exception to DspException if it is
		 * not RuntimeException nor Error.
		 * @param t the exception to convert; a RuntimeException or Error (after
		 * unwrapping InvocationTargetException and UndeclaredThrowableException)
		 * is thrown as is
		 * @param msg the message of the new DspException, if one is created
		 * @return the exception itself or the first DspException found in its causes, or
		 * a new DspException that wraps it
		 * @see Exceptions#wrap
		 */
		public static DspException wrap(Throwable t, String msg) {
			return (DspException) Exceptions.wrap(t, DspException.class, msg);
		}

		/** Converts an exception to DspException if it is
		 * not RuntimeException nor Error.
		 * @param t the exception to convert; a RuntimeException or Error (after
		 * unwrapping InvocationTargetException and UndeclaredThrowableException)
		 * is thrown as is
		 * @param code the error code of the message, if a new DspException is created
		 * @param fmtArgs the format arguments of the message
		 * @return the exception itself or the first DspException found in its causes, or
		 * a new DspException that wraps it
		 * @see Exceptions#wrap
		 */
		public static DspException wrap(Throwable t, int code, Object[] fmtArgs) {
			return (DspException) Exceptions.wrap(t, DspException.class, code, fmtArgs);
		}

		/** Converts an exception to DspException if it is
		 * not RuntimeException nor Error.
		 * @param t the exception to convert; a RuntimeException or Error (after
		 * unwrapping InvocationTargetException and UndeclaredThrowableException)
		 * is thrown as is
		 * @param code the error code of the message, if a new DspException is created
		 * @param fmtArg the format argument of the message
		 * @return the exception itself or the first DspException found in its causes, or
		 * a new DspException that wraps it
		 * @see Exceptions#wrap
		 */
		public static DspException wrap(Throwable t, int code, Object fmtArg) {
			return (DspException) Exceptions.wrap(t, DspException.class, code, fmtArg);
		}

		/** Converts an exception to DspException if it is
		 * not RuntimeException nor Error.
		 * @param t the exception to convert; a RuntimeException or Error (after
		 * unwrapping InvocationTargetException and UndeclaredThrowableException)
		 * is thrown as is
		 * @param code the error code of the message, if a new DspException is created
		 * @return the exception itself or the first DspException found in its causes, or
		 * a new DspException that wraps it
		 * @see Exceptions#wrap
		 */
		public static DspException wrap(Throwable t, int code) {
			return (DspException) Exceptions.wrap(t, DspException.class, code);
		}
	}

	/** Constructs a DspException with the given message and cause.
	 * @param msg the message
	 * @param cause the cause
	 */
	public DspException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs a DspException with the given message.
	 * @param s the message
	 */
	public DspException(String s) {
		super(s);
	}

	/** Constructs a DspException with the given cause.
	 * @param cause the cause
	 */
	public DspException(Throwable cause) {
		super(cause);
	}

	/** Constructs a DspException without a message. */
	public DspException() {
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 * @param cause the cause
	 */
	public DspException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 * @param cause the cause
	 */
	public DspException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 */
	public DspException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 */
	public DspException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 * @param cause the cause
	 */
	public DspException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs a DspException with a message of the given error code.
	 * @param code the error code
	 */
	public DspException(int code) {
		super(code);
	}
}
