/* UiException.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 20 15:47:23     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.lang.Exceptions;
import org.zkoss.lang.Expectable;
import org.zkoss.lang.SystemException;
import org.zkoss.zel.ELException;

/**
 * The base class of the runtime exceptions thrown by the ZK UI layer.
 *
 * <p>Use {@link Aide#wrap} to wrap a checked exception as a
 * {@link UiException}; a {@link RuntimeException} or an {@link Error} is
 * re-thrown instead. The constructors that take an {@code int code}
 * format the message from the message resource with that code
 * (such as the constants of {@link org.zkoss.zk.mesg.MZk}).
 *
 * @author tomyeh
 */
public class UiException extends SystemException {
	/** Utilities to wrap a checked exception as a {@link UiException}.
	 * It is the counterpart of {@link SystemException.Aide} that returns
	 * {@link UiException}.
	 */
	public static class Aide {
		/** Converts an exception to a {@link UiException}.
		 *
		 * <p>The exception is first unwrapped ({@link Exceptions#unwrap}), and
		 * an {@link ELException} caused by a {@link RuntimeException} is
		 * replaced by its cause. Then, a {@link RuntimeException} or an
		 * {@link Error} is not wrapped; it is re-thrown by this method.
		 * Otherwise, the exception is converted to an {@link OperationException}
		 * if it implements {@link Expectable}, or to a {@link UiException}
		 * if not. If one of its causes is already of that type, that cause is
		 * returned instead of a new wrapper.
		 * @param t the exception to convert
		 * @return the converted exception
		 * @see Exceptions#wrap
		 */
		public static UiException wrap(Throwable t) {
			t = Exceptions.unwrap(t);
			boolean skipWrapping = false;
			if (t instanceof Expectable)
				skipWrapping = true;
			else if (t instanceof ELException && t.getCause() instanceof RuntimeException) {
				skipWrapping = true;
				t = t.getCause();
			}
			if (skipWrapping)
				return (OperationException) Exceptions.wrap(t, OperationException.class);
			return (UiException) Exceptions.wrap(t, UiException.class);
		}

		/** Converts an exception to a {@link UiException} the same way as
		 * {@link #wrap(Throwable)}, with the given message.
		 * @param t the exception to convert
		 * @param msg the message of the new exception
		 * @return the converted exception
		 * @see Exceptions#wrap
		 */
		public static UiException wrap(Throwable t, String msg) {
			t = Exceptions.unwrap(t);
			boolean skipWrapping = false;
			if (t instanceof Expectable)
				skipWrapping = true;
			else if (t instanceof ELException && t.getCause() instanceof RuntimeException) {
				skipWrapping = true;
				t = t.getCause();
			}
			if (skipWrapping)
				return (OperationException) Exceptions.wrap(t, OperationException.class, msg);

			return (UiException) Exceptions.wrap(t, UiException.class, msg);
		}

		/** Converts an exception to a {@link UiException} the same way as
		 * {@link #wrap(Throwable)}, with the message formatted from the given
		 * message code.
		 * @param t the exception to convert
		 * @param code the message code, such as a constant of
		 * {@link org.zkoss.zk.mesg.MZk}
		 * @param fmtArgs the arguments to format the message with
		 * @return the converted exception
		 * @see Exceptions#wrap
		 */
		public static UiException wrap(Throwable t, int code, Object[] fmtArgs) {
			t = Exceptions.unwrap(t);
			boolean skipWrapping = false;
			if (t instanceof Expectable)
				skipWrapping = true;
			else if (t instanceof ELException && t.getCause() instanceof RuntimeException) {
				skipWrapping = true;
				t = t.getCause();
			}
			if (skipWrapping)
				return (OperationException) Exceptions.wrap(t, OperationException.class, code, fmtArgs);
			return (UiException) Exceptions.wrap(t, UiException.class, code, fmtArgs);
		}

		/** Converts an exception to a {@link UiException} the same way as
		 * {@link #wrap(Throwable)}, with the message formatted from the given
		 * message code.
		 * @param t the exception to convert
		 * @param code the message code, such as a constant of
		 * {@link org.zkoss.zk.mesg.MZk}
		 * @param fmtArg the argument to format the message with
		 * @return the converted exception
		 * @see Exceptions#wrap
		 */
		public static UiException wrap(Throwable t, int code, Object fmtArg) {
			t = Exceptions.unwrap(t);
			boolean skipWrapping = false;
			if (t instanceof Expectable)
				skipWrapping = true;
			else if (t instanceof ELException && t.getCause() instanceof RuntimeException) {
				skipWrapping = true;
				t = t.getCause();
			}
			if (skipWrapping)
				return (OperationException) Exceptions.wrap(t, OperationException.class, code, fmtArg);
			return (UiException) Exceptions.wrap(t, UiException.class, code, fmtArg);
		}

		/** Converts an exception to a {@link UiException} the same way as
		 * {@link #wrap(Throwable)}, with the message formatted from the given
		 * message code.
		 * @param t the exception to convert
		 * @param code the message code, such as a constant of
		 * {@link org.zkoss.zk.mesg.MZk}
		 * @return the converted exception
		 * @see Exceptions#wrap
		 */
		public static UiException wrap(Throwable t, int code) {
			t = Exceptions.unwrap(t);
			boolean skipWrapping = false;
			if (t instanceof Expectable)
				skipWrapping = true;
			else if (t instanceof ELException && t.getCause() instanceof RuntimeException) {
				skipWrapping = true;
				t = t.getCause();
			}
			if (skipWrapping)
				return (OperationException) Exceptions.wrap(t, OperationException.class, code);
			return (UiException) Exceptions.wrap(t, UiException.class, code);
		}
	}

	/**
	 * Constructs an exception with a message and a cause.
	 *
	 * @param msg the message
	 * @param cause the cause
	 */
	public UiException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/**
	 * Constructs an exception with a message.
	 *
	 * @param s the message
	 */
	public UiException(String s) {
		super(s);
	}

	/**
	 * Constructs an exception with a cause.
	 *
	 * @param cause the cause
	 */
	public UiException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception with no message. */
	public UiException() {
	}

	/**
	 * Constructs an exception with a message code, its format arguments and a cause.
	 *
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public UiException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/**
	 * Constructs an exception with a message code, its format argument and a cause.
	 *
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public UiException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/**
	 * Constructs an exception with a message code and its format arguments.
	 *
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public UiException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/**
	 * Constructs an exception with a message code and its format argument.
	 *
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public UiException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/**
	 * Constructs an exception with a message code and a cause.
	 *
	 * @param code the message code
	 * @param cause the cause
	 */
	public UiException(int code, Throwable cause) {
		super(code, cause);
	}

	/**
	 * Constructs an exception with a message code.
	 *
	 * @param code the message code
	 */
	public UiException(int code) {
		super(code);
	}
}
