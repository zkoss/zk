/* Doublebox.java

	Purpose:
		
	Description:
		
	History:
		Sat Oct 14 12:59:39     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.zk.ui.ArithmeticWrongValueException;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.NumberInputElement;
import org.zkoss.zul.mesg.MZul;

/**
 * An input box for a floating-point number ({@link Double}).
 * The text the user enters is parsed with {@link #getFormat}, if any.
 * An empty input has the value null. Without a format, the client shows the
 * value with the decimal separator of {@link #getLocale} (the current locale
 * if not set); {@link #getText} also localizes the minus sign and drops a
 * trailing {@code .0}.
 *
 * <p>Default {@link #getZclass}: z-doublebox. (since 3.5.0)
 *
 * @author henrichen
 */
public class Doublebox extends NumberInputElement {

	private static final Logger log = LoggerFactory.getLogger(Doublebox.class);

	/** Constructs a doublebox with 11 columns and no value.
	 */
	public Doublebox() {
		setCols(11);
	}

	/** Constructs a doublebox with 11 columns and the given value.
	 * @param value the initial value
	 */
	public Doublebox(double value) throws WrongValueException {
		this();
		setValue(value);
	}

	/** Constructs a doublebox with 11 columns and the given value.
	 * @param value the initial value, or null for none
	 */
	public Doublebox(Double value) throws WrongValueException {
		this();
		setValue(value);
	}

	/** Returns the value, or null if the input is empty.
	 * @return the value, or null if the input is empty
	 * @exception WrongValueException if the user entered a wrong value, or the
	 * value was not validated yet and the constraint rejects it
	 */
	public Double getValue() throws WrongValueException {
		return (Double) getTargetValue();
	}

	/** Returns the value as a {@code double}, or 0 if the input is empty.
	 * @return the value as a {@code double}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public double doubleValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Double) val).doubleValue() : 0.0;
	}

	/** Returns the value as an {@code int},
	 * as {@link Double#intValue} converts it, or 0 if the input is empty.
	 * @return the value as an {@code int}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public int intValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Double) val).intValue() : 0;
	}

	/** Returns the value as a {@code long},
	 * as {@link Double#longValue} converts it, or 0 if the input is empty.
	 * @return the value as a {@code long}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public long longValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Double) val).longValue() : 0;
	}

	/** Returns the value as a {@code short},
	 * as {@link Double#shortValue} converts it, or 0 if the input is empty.
	 * @return the value as a {@code short}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public short shortValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Double) val).shortValue() : 0;
	}

	/** Sets the value. The constraint, if any, validates it first.
	 * If the value differs from the current one, or an error message is
	 * shown, the value is sent to the client and the error message is cleared.
	 * @param value the value, or null to clear the input
	 * @exception WrongValueException if the constraint rejects the value
	 * @see #getValue
	 */
	public void setValue(Double value) throws WrongValueException {
		validate(value);
		setRawValue(value);
	}

	/** Sets the value; the same as {@link #setValue(Double)}.
	 * @param value the value
	 * @exception WrongValueException if the constraint rejects the value
	 */
	public void setValue(double value) throws WrongValueException {
		setValue(Double.valueOf(value));
	}

	public String getZclass() {
		return _zclass == null ? "z-doublebox" : _zclass;
	}

	public Object unmarshall(Object value) {
		return value instanceof Number //sometimes JSON might interpret value to Integer
				? Double.valueOf(((Number) value).doubleValue()) : value;
	}

	/**
	 * Sets the constraint from a constraint string, in the syntax of
	 * {@link SimpleConstraint#SimpleConstraint(String)}.
	 *
	 * <p>By default it creates a {@link SimpleConstraint}. If the library
	 * property {@code org.zkoss.zul.Doublebox.constraint.class} names a subclass of
	 * {@link SimpleConstraint} with a public constructor taking a
	 * {@link String}, such as a {@link SimpleNumberInputConstraint} subclass
	 * that supports {@code min} and {@code max}, it creates that class with the
	 * string instead; if that fails, the error is logged and a
	 * {@link SimpleConstraint} is used.
	 * <pre>{@code
	 * <library-property>
	 *     <name>org.zkoss.zul.Doublebox.constraint.class</name>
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
		String clsnm = Library.getProperty("org.zkoss.zul.Doublebox.constraint.class");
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
			double v = Double.parseDouble(val);
			int divscale = vals[1] != null ? ((Integer) vals[1]).intValue() : 0;
			if (divscale > 0)
				v /= Math.pow(10, divscale);
			return Double.valueOf(v);
		} catch (NumberFormatException ex) {
			throw showCustomError(new WrongValueException(this, MZul.NUMBER_REQUIRED, value));
		}
	}

	protected String coerceToString(Object value) {
		try {
			return value != null && getFormat() == null
					? value instanceof Double ? toLocaleString((Double) value, getDefaultLocale()) : value.toString()
					/*just in case*/ : formatNumber(value, null);
		} catch (ArithmeticException ex) {
			throw new ArithmeticWrongValueException(this, ex.getMessage(), ex, value);
		}
	}

	static String toLocaleString(Double v, java.util.Locale locale) {
		final DecimalFormatSymbols symbols = new DecimalFormatSymbols(locale);
		final char DECIMAL = symbols.getDecimalSeparator();
		final char MINUS = symbols.getMinusSign();
		String valStr = v.toString();
		String patternStr = "\\.0+$";
		Pattern pattern = Pattern.compile(patternStr);
		Matcher matcher = pattern.matcher(v.toString());
		int zIndex = valStr.length();
		if (matcher.find())
			zIndex = matcher.start();
		// only replace MINUS and DECIMAL as toPlainString() implementation
		// only involves these two chars.
		// B65-ZK-1909: Remove .0 part
		return valStr.substring(0, zIndex).replace('.', DECIMAL).replace('-', MINUS);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(1);

	static {
		_properties.put("value", new PropertyAccess<Double>() {
			public void setValue(Component cmp, Double value) {
				((Doublebox) cmp).setValue(value);
			}

			public Class<Double> getType() {
				return Double.class;
			}

			public Double getValue(Component cmp) {
				return ((Doublebox) cmp).getValue();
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
