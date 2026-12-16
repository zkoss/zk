/* ArithmeticWrongValueException.java

	Purpose:
		
	Description:
		
	History:
		Mon Mar  22 15:27:24     2012, Created by tomyeh

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */
package org.zkoss.zk.ui;

/**
 * A {@link WrongValueException} that wraps an {@link ArithmeticException}
 * thrown when a number component converts a value, such as when
 * {@code Doublebox} or {@code Decimalbox} formats a value.
 * {@link #getValue} returns the value that could not be converted.
 *
 * @author tony
 * @since 5.0.11
 */
public class ArithmeticWrongValueException extends WrongValueException {

	private static final long serialVersionUID = 2388564567451692996L;
	private Object _value;

	/** Constructs an exception for the given component and value.
	 * @param comp the component that causes this exception
	 * @param msg the message to show
	 * @param cause the {@link ArithmeticException} that occurred
	 * @param value the value that could not be converted
	 */
	public ArithmeticWrongValueException(Component comp, String msg, Throwable cause, Object value) {
		super(comp, msg, cause);
		_value = value;
	}

	/** Constructs an exception for the given component and value.
	 * @param comp the component that causes this exception
	 * @param msg the message to show
	 * @param value the value that could not be converted
	 */
	public ArithmeticWrongValueException(Component comp, String msg, Object value) {
		super(comp, msg);
		_value = value;
	}

	/** Constructs an exception for the given value, without a component
	 * or a message.
	 * @param value the value that could not be converted
	 */
	public ArithmeticWrongValueException(Object value) {
		_value = value;
	}

	/** Constructs an exception without a message.
	 */
	public ArithmeticWrongValueException() {
	}

	/** Constructs an exception for the given component and value, with the
	 * message formatted from a message code.
	 * @param comp the component that causes this exception
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param value the value that could not be converted
	 */
	public ArithmeticWrongValueException(Component comp, int code, Object[] fmtArgs, Object value) {
		this(comp, code, fmtArgs);
		_value = value;
	}

	/** Constructs an exception for the given component, with the message
	 * formatted from a message code.
	 * @param comp the component that causes this exception
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public ArithmeticWrongValueException(Component comp, int code, Object[] fmtArgs) {
		super(comp, code, fmtArgs);
	}

	/** Constructs an exception for the given component, with the message
	 * formatted from a message code.
	 * @param comp the component that causes this exception
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public ArithmeticWrongValueException(Component comp, int code, Object fmtArg) {
		super(comp, code, fmtArg);
	}

	/** Constructs an exception for the given component, with the message
	 * formatted from a message code.
	 * @param comp the component that causes this exception
	 * @param code the message code
	 */
	public ArithmeticWrongValueException(Component comp, int code) {
		super(comp, code);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public ArithmeticWrongValueException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public ArithmeticWrongValueException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public ArithmeticWrongValueException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public ArithmeticWrongValueException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with the message formatted from a message code,
	 * and a cause.
	 * @param code the message code
	 * @param cause the cause
	 */
	public ArithmeticWrongValueException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with the message formatted from a message code.
	 * @param code the message code
	 */
	public ArithmeticWrongValueException(int code) {
		super(code);
	}

	/** Constructs an exception with the given message and cause.
	 * @param msg the message
	 * @param cause the cause
	 */
	public ArithmeticWrongValueException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with the given message.
	 * @param s the message
	 */
	public ArithmeticWrongValueException(String s) {
		super(s);
	}

	/** Constructs an exception with the given cause.
	 * @param cause the cause
	 */
	public ArithmeticWrongValueException(Throwable cause) {
		super(cause);
	}

	/** Returns the value that causes the exception, or null if not specified.
	 * @return the value that could not be converted
	 */
	public Object getValue() {
		return _value;
	}
}
