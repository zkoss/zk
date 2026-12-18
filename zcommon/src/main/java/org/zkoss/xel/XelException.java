/* XelException.java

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
package org.zkoss.xel;

import org.zkoss.lang.SystemException;
import org.zkoss.lang.Exceptions;

/**
 * Represents a XEL exception.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class XelException extends SystemException {
	/** Utilities.
	 *
	 * <p>The reason to use a class to hold static utilities is we can
	 * override the method's return type later.
	 */
	public static class Aide {
		/** Wraps a throwable in a XelException.
		 * A RuntimeException or an Error is thrown as is, and an
		 * InvocationTargetException or UndeclaredThrowableException is
		 * unwrapped first. If a XelException is found in the causes,
		 * it is returned. Otherwise, a new XelException is created
		 * with the throwable as its cause.
		 *
		 * @param t the throwable to wrap
		 * @return the XelException
		 * @see Exceptions#wrap
		 */
		public static XelException wrap(Throwable t) {
			return (XelException)Exceptions.wrap(t, XelException.class);
		}
		/** Wraps a throwable in a XelException.
		 * A RuntimeException or an Error is thrown as is, and an
		 * InvocationTargetException or UndeclaredThrowableException is
		 * unwrapped first. If a XelException is found in the causes,
		 * it is returned. Otherwise, a new XelException is created
		 * with the throwable as its cause.
		 *
		 * @param t the throwable to wrap
		 * @param msg the message of the new XelException, if one is created
		 * @return the XelException
		 * @see Exceptions#wrap
		 */
		public static XelException wrap(Throwable t, String msg) {
			return (XelException)Exceptions.wrap(t, XelException.class, msg);
		}
		/** Wraps a throwable in a XelException.
		 * A RuntimeException or an Error is thrown as is, and an
		 * InvocationTargetException or UndeclaredThrowableException is
		 * unwrapped first. If a XelException is found in the causes,
		 * it is returned. Otherwise, a new XelException is created
		 * with the throwable as its cause.
		 *
		 * @param t the throwable to wrap
		 * @param code the error code of the new XelException, if one is created
		 * @param fmtArgs the format arguments of the message
		 * @return the XelException
		 * @see Exceptions#wrap
		 */
		public static XelException wrap(Throwable t, int code, Object[] fmtArgs) {
			return (XelException)Exceptions.wrap(t, XelException.class, code, fmtArgs);
		}
		/** Wraps a throwable in a XelException.
		 * A RuntimeException or an Error is thrown as is, and an
		 * InvocationTargetException or UndeclaredThrowableException is
		 * unwrapped first. If a XelException is found in the causes,
		 * it is returned. Otherwise, a new XelException is created
		 * with the throwable as its cause.
		 *
		 * @param t the throwable to wrap
		 * @param code the error code of the new XelException, if one is created
		 * @param fmtArg the format argument of the message
		 * @return the XelException
		 * @see Exceptions#wrap
		 */
		public static XelException wrap(Throwable t, int code, Object fmtArg) {
			return (XelException)Exceptions.wrap(t, XelException.class, code, fmtArg);
		}
		/** Wraps a throwable in a XelException.
		 * A RuntimeException or an Error is thrown as is, and an
		 * InvocationTargetException or UndeclaredThrowableException is
		 * unwrapped first. If a XelException is found in the causes,
		 * it is returned. Otherwise, a new XelException is created
		 * with the throwable as its cause.
		 *
		 * @param t the throwable to wrap
		 * @param code the error code of the new XelException, if one is created
		 * @return the XelException
		 * @see Exceptions#wrap
		 */
		public static XelException wrap(Throwable t, int code) {
			return (XelException)Exceptions.wrap(t, XelException.class, code);
		}
	}

	/** Constructs a XelException with a message and a cause.
	 *
	 * @param msg the detail message
	 * @param cause the cause, or null if unknown
	 */
	public XelException(String msg, Throwable cause) {
		super(msg, cause);
	}
	/** Constructs a XelException with a message.
	 *
	 * @param s the detail message
	 */
	public XelException(String s) {
		super(s);
	}
	/** Constructs a XelException with a cause.
	 *
	 * @param cause the cause, or null if unknown
	 */
	public XelException(Throwable cause) {
		super(cause);
	}
	/** Constructs a XelException without a message or a cause.
	 */
	public XelException() {
	}

	/** Constructs a XelException with an error code, the format arguments
	 * and a cause.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 * @param fmtArgs the format arguments of the message
	 * @param cause the cause, or null if unknown
	 */
	public XelException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}
	/** Constructs a XelException with an error code, a format argument
	 * and a cause.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 * @param fmtArg the format argument of the message
	 * @param cause the cause, or null if unknown
	 */
	public XelException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}
	/** Constructs a XelException with an error code and the format arguments.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 * @param fmtArgs the format arguments of the message
	 */
	public XelException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}
	/** Constructs a XelException with an error code and a format argument.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 * @param fmtArg the format argument of the message
	 */
	public XelException(int code, Object fmtArg) {
		super(code, fmtArg);
	}
	/** Constructs a XelException with an error code and a cause.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 * @param cause the cause, or null if unknown
	 */
	public XelException(int code, Throwable cause) {
		super(code, cause);
	}
	/** Constructs a XelException with an error code.
	 *
	 * @param code the error code, defined in one of the message properties
	 * files, e.g., msgcommon.properties
	 */
	public XelException(int code) {
		super(code);
	}
}
