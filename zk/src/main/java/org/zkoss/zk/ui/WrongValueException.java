/* WrongValueException.java

	Purpose:
		
	Description:
		
	History:
		Mon Aug  8 18:30:24     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * Thrown when a value passed to a component, through a setter or by the
 * user's input, is wrong.
 *
 * <p>If it is thrown while an event or an AU request is being processed and
 * {@link #getComponent} is not null, ZK does not treat it as an error: the
 * message is shown in an error box next to that component at the client,
 * unless {@link org.zkoss.zk.ui.sys.ComponentCtrl#onWrongValue} returns null.
 * For example, a constraint of an input component throws
 * {@code new WrongValueException(comp, "Must be positive")}.
 *
 * @author tomyeh
 * @see WrongValuesException
 */
public class WrongValueException extends OperationException {
	private Component _comp;

	/** Constructs a wrong value exception to show an error box at the client.
	 * @param comp the component that causes this exception;
	 * the error box is shown next to it.
	 * @param msg the message to show
	 */
	public WrongValueException(Component comp, String msg) {
		super(msg);
		_comp = comp;
	}

	/** Constructs a wrong value exception to show an error box at the client,
	 * with the message formatted from a message code.
	 * @param comp the component that causes this exception;
	 * the error box is shown next to it.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public WrongValueException(Component comp, int code, Object[] fmtArgs) {
		super(code, fmtArgs);
		_comp = comp;
	}

	/** Constructs a wrong value exception to show an error box at the client,
	 * with the message formatted from a message code.
	 * @param comp the component that causes this exception;
	 * the error box is shown next to it.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public WrongValueException(Component comp, int code, Object fmtArg) {
		super(code, fmtArg);
		_comp = comp;
	}

	/** Constructs a wrong value exception to show an error box at the client,
	 * with the message formatted from a message code.
	 * @param comp the component that causes this exception;
	 * the error box is shown next to it.
	 * @param code the message code
	 */
	public WrongValueException(Component comp, int code) {
		super(code);
		_comp = comp;
	}

	/** Constructs a wrong value exception with a cause, to show an error box
	 * at the client.
	 * @param comp the component that causes this exception;
	 * the error box is shown next to it.
	 * @param msg the message to show
	 * @param cause the cause
	 * @since 5.0.11
	 */
	public WrongValueException(Component comp, String msg, Throwable cause) {
		super(msg, cause);
		_comp = comp;
	}

	/** Constructs a wrong value exception without a component.
	 * @param msg the message
	 * @param cause the cause
	 */
	public WrongValueException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs a wrong value exception without a component.
	 * @param s the message
	 */
	public WrongValueException(String s) {
		super(s);
	}

	/** Constructs a wrong value exception without a component.
	 * @param cause the cause
	 */
	public WrongValueException(Throwable cause) {
		super(cause);
	}

	/** Constructs a wrong value exception without a component or a message.
	 */
	public WrongValueException() {
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 * @param cause the cause
	 */
	public WrongValueException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 * @param cause the cause
	 */
	public WrongValueException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 * @param fmtArgs the arguments to format the message
	 */
	public WrongValueException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 * @param fmtArg the argument to format the message
	 */
	public WrongValueException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 * @param cause the cause
	 */
	public WrongValueException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs a wrong value exception without a component, with the message
	 * formatted from a message code.
	 * @param code the message code
	 */
	public WrongValueException(int code) {
		super(code);
	}

	/** Returns the component that causes this exception, or null if not
	 * specified. If null, the message is not shown next to a component: while an
	 * event or an AU request is processed, it is shown by the configured error page,
	 * or in a message box if there is none.
	 * @return the component that causes this exception, or null
	 */
	public Component getComponent() {
		return _comp;
	}
}
