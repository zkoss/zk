/* Intbox.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 28 13:39:37     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.NumberInputElement;
import org.zkoss.zul.mesg.MZul;

/**
 * An input box for an {@link Integer}.
 * The text the user enters is parsed with {@link #getFormat}, if any, and a
 * text that is not an integer in the range of {@code int} is reported as an
 * error. An empty input has the value null.
 *
 * <p>Default {@link #getZclass}: z-intbox. (since 3.5.0)
 *
 * @author tomyeh
 */
public class Intbox extends NumberInputElement {
	
	private static final Logger log = LoggerFactory.getLogger(Intbox.class);
	
	/** Constructs an intbox with 11 columns and no value.
	 */
	public Intbox() {
		setCols(11);
	}

	/** Constructs an intbox with 11 columns and the given value.
	 * @param value the initial value
	 */
	public Intbox(int value) throws WrongValueException {
		this();
		setValue(Integer.valueOf(value));
	}

	/** Returns the value, or null if the input is empty.
	 * @return the value, or null if the input is empty
	 * @exception WrongValueException if the user entered a wrong value, or the
	 * value was not validated yet and the constraint rejects it
	 */
	public Integer getValue() throws WrongValueException {
		return (Integer) getTargetValue();
	}

	/** Returns the value as an {@code int}, or 0 if the input is empty.
	 * @return the value as an {@code int}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public int intValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Integer) val).intValue() : 0;
	}

	/** Sets the value. The constraint, if any, validates it first.
	 * If the value differs from the current one, or an error message is
	 * shown, the value is sent to the client and the error message is cleared.
	 * @param value the value, or null to clear the input
	 * @exception WrongValueException if the constraint rejects the value
	 * @see #getValue
	 */
	public void setValue(Integer value) throws WrongValueException {
		validate(value);
		setRawValue(value);
	}

	public String getZclass() {
		return _zclass == null ? "z-intbox" : _zclass;
	}

	/**
	 * Sets the constraint from a constraint string, in the syntax of
	 * {@link SimpleConstraint#SimpleConstraint(String)}.
	 *
	 * <p>By default it creates a {@link SimpleConstraint}. If the library
	 * property {@code org.zkoss.zul.Intbox.constraint.class} names a subclass of
	 * {@link SimpleConstraint} with a public constructor taking a
	 * {@link String}, such as a {@link SimpleNumberInputConstraint} subclass
	 * that supports {@code min} and {@code max}, it creates that class with the
	 * string instead; if that fails, the error is logged and a
	 * {@link SimpleConstraint} is used.
	 * <pre>{@code
	 * <library-property>
	 *     <name>org.zkoss.zul.Intbox.constraint.class</name>
	 *     <value>com.foo.MyNumberConstraint</value>
	 * </library-property>
	 * }</pre>
	 * The client widget validates the string with its default client
	 * constraint, which skips the items it does not know, such as {@code min}
	 * and {@code max}; the server checks them.
	 *
	 * @param constr a list of constraints separated by comma, such as
	 * {@code "no negative, no zero"}; null removes the constraint, unless the
	 * library property is set, in which case null is passed to the constructor
	 * @since 10.2.0
	 */
	public void setConstraint(String constr) {
		String clsnm = Library.getProperty("org.zkoss.zul.Intbox.constraint.class");
		if (clsnm != null) {
			try {
				setConstraint((SimpleConstraint) Classes.newInstanceByThread(clsnm, new Class<?>[] {String.class}, new Object[] {constr}));
				return;
			} catch (Throwable ex) {
				log.error("Unable to instantiate " + clsnm, ex);
			}
		}
		super.setConstraint(constr);
	}

	protected Object coerceFromString(String value) throws WrongValueException {
		final Object[] vals = toNumberOnly(value);
		final String val = (String) vals[0];
		if (val == null || val.length() == 0)
			return null;

		try {
			int v = Integer.parseInt(val);
			int divscale = vals[1] != null ? ((Integer) vals[1]).intValue() : 0;
			while (v != 0 && --divscale >= 0)
				v /= 10;
			return Integer.valueOf(v);
		} catch (NumberFormatException ex) {
			throw showCustomError(new WrongValueException(this, MZul.NUMBER_REQUIRED, value));
		}
	}

	protected String coerceToString(Object value) {
		return value != null && getFormat() == null ? value.toString() : formatNumber(value, null);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(1);

	static {
		_properties.put("value", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer value) {
				((Intbox) cmp).setValue(value);
			}

			public Integer getValue(Component cmp) {
				return ((Intbox) cmp).getValue();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}
}
