/* Decimalbox.java

	Purpose:

	Description:

	History:
		Tue Jun 28 13:40:20     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.math.BigDecimals;
import org.zkoss.zk.ui.ArithmeticWrongValueException;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.ObjectPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.NumberInputElement;
import org.zkoss.zul.mesg.MZul;

/**
 * An input box for a {@link BigDecimal}.
 * The text the user enters is parsed with {@link #getFormat}, if any.
 * An empty input has the value null. The value is exchanged with the client
 * as a plain string, so no precision is lost to JavaScript numbers.
 * {@link #setScale} fixes the number of digits after the decimal point.
 *
 * <p>Default {@link #getZclass}: z-decimalbox. (since 3.5.0)
 *
 * @author tomyeh
 */
public class Decimalbox extends NumberInputElement {

	private static final Logger log = LoggerFactory.getLogger(Decimalbox.class);
	
	/** Used with {@link #setScale} to denote that the scale is decided by
	 * what the user has entered or the value that is set.
	 */
	public static final int AUTO = -1000000000;
	private int _scale = AUTO;

	/** Constructs a decimalbox with 11 columns and no value.
	 */
	public Decimalbox() {
		setCols(11);
	}

	/** Constructs a decimalbox with 11 columns and the given value.
	 * @param value the initial value, or null for none
	 */
	public Decimalbox(BigDecimal value) throws WrongValueException {
		this();
		setValue(value);
	}

	/** Returns the value, or null if the input is empty.
	 * @return the value, or null if the input is empty
	 * @exception WrongValueException if the user entered a wrong value, or the
	 * value was not validated yet and the constraint rejects it
	 */
	public BigDecimal getValue() throws WrongValueException {
		return (BigDecimal) getTargetValue();
	}

	/** Returns the value as a {@code double}, or 0 if the input is empty.
	 * @return the value as a {@code double}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public double doubleValue() throws WrongValueException {
		final BigDecimal val = getValue();
		return val != null ? val.doubleValue() : 0.0;
	}

	/** Returns the value as an {@code int},
	 * as {@link BigDecimal#intValue} converts it, or 0 if the input is empty.
	 * @return the value as an {@code int}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public int intValue() throws WrongValueException {
		final BigDecimal val = getValue();
		return val != null ? val.intValue() : 0;
	}

	/** Returns the value as a {@code long},
	 * as {@link BigDecimal#longValue} converts it, or 0 if the input is empty.
	 * @return the value as a {@code long}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public long longValue() throws WrongValueException {
		final BigDecimal val = getValue();
		return val != null ? val.longValue() : 0;
	}

	/** Returns the value as a {@code short},
	 * as {@link BigDecimal#shortValue} converts it, or 0 if the input is empty.
	 * @return the value as a {@code short}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public short shortValue() throws WrongValueException {
		final BigDecimal val = getValue();
		return val != null ? val.shortValue() : 0;
	}

	/** Sets the value. The constraint, if any, validates it first; then, if
	 * {@link #getScale} is not {@link #AUTO}, the value is rescaled with
	 * {@link #getRoundingMode}. If the result differs from the current value,
	 * or an error message is shown, it is sent to the client and the error
	 * message is cleared.
	 * @param value the value, or null to clear the input
	 * @exception WrongValueException if the constraint rejects the value
	 * @see #getValue
	 */
	public void setValue(BigDecimal value) throws WrongValueException {
		validate(value);
		setRawValue(value);
	}

	/** Sets the value from its string representation, as
	 * {@link BigDecimal#BigDecimal(String)} parses it; the format and locale
	 * of this component do not apply.
	 * @param str the value, such as {@code "1234.56"}, or null to clear the input
	 * @exception NumberFormatException if {@code str} is not a valid decimal number
	 * @exception WrongValueException if the constraint rejects the value
	 * @see #getValue
	 * @see #setValue(BigDecimal)
	 */
	public void setValue(String str) {
		this.setValue(str == null ? null : new BigDecimal(str));
	}

	/** Returns the scale for the decimal number storing in this component,
	 * or {@link #AUTO} if the scale is decided automatically (based on
	 * what user has entered).
	 *
	 * <p>Default: {@link #AUTO}.
	 * @return the number of digits after the decimal point, or {@link #AUTO}
	 */
	public int getScale() {
		return _scale;
	}

	/** Sets the scale for the decimal number stored in this component,
	 * or {@link #AUTO} to keep the scale of each value.
	 * A value the user enters or that is set is rescaled with
	 * {@link #getRoundingMode}; for example, 1234.1234 becomes 1234.12 with
	 * the scale 2. Setting a scale other than {@link #AUTO} also rescales the
	 * current value through {@link #setValue(BigDecimal)}; setting
	 * {@link #AUTO} leaves the current value as is.
	 * @param scale the number of digits after the decimal point, or {@link #AUTO}
	 * @exception WrongValueException if the constraint rejects the current value
	 * @exception ArithmeticException if the rounding mode is
	 * {@link BigDecimal#ROUND_UNNECESSARY} and the current value needs rounding
	 * @see #getScale
	 */
	public void setScale(int scale) {
		//bug #3089502: setScale in decimalbox not working
		if (_scale != scale) {
			_scale = scale;
			smartUpdate("scale", scale);
			if (scale != AUTO) {
				BigDecimal v = (BigDecimal) _value;
				if (v != null) {
					setValue(v);
				}
			}
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-decimalbox" : _zclass;
	}

	protected Object marshall(Object value) {
		return value != null ? ((BigDecimal) value).toPlainString() : value;
	}

	protected Object unmarshall(Object value) {
		return value != null ? new BigDecimal((String) value) : value;
	}

	/** {@inheritDoc}
	 * <p>If {@link #getScale} is not {@link #AUTO}, the value is first rescaled
	 * with {@link #getRoundingMode}.
	 * @param value a {@link BigDecimal} or null
	 */
	public void setRawValue(Object value) {
		//bug #3089502: setScale in decimalbox not working
		if (_scale != AUTO && value != null) {
			value = ((BigDecimal) value).setScale(_scale, getRoundingMode());
		}
		super.setRawValue(value);
	}

	/**
	 * Sets the constraint from a constraint string, in the syntax of
	 * {@link SimpleConstraint#SimpleConstraint(String)}.
	 *
	 * <p>By default it creates a {@link SimpleConstraint}. If the library
	 * property {@code org.zkoss.zul.Decimalbox.constraint.class} names a subclass of
	 * {@link SimpleConstraint} with a public constructor taking a
	 * {@link String}, such as a {@link SimpleNumberInputConstraint} subclass
	 * that supports {@code min} and {@code max}, it creates that class with the
	 * string instead; if that fails, the error is logged and a
	 * {@link SimpleConstraint} is used.
	 * <pre>{@code
	 * <library-property>
	 *     <name>org.zkoss.zul.Decimalbox.constraint.class</name>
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
		String clsnm = Library.getProperty("org.zkoss.zul.Decimalbox.constraint.class");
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
			BigDecimal v = new BigDecimal(val);
			if (_scale != AUTO)
				v = v.setScale(_scale, getRoundingMode());

			int divscale = vals[1] != null ? ((Integer) vals[1]).intValue() : 0;
			if (divscale > 0) {
				final BigDecimal ten = new BigDecimal(10);
				do {
					v = v.divide(ten, _scale == AUTO ? v.scale() + 1 : _scale, getRoundingMode());
				} while (--divscale > 0);
			}
			return v;
		} catch (NumberFormatException ex) {
			throw showCustomError(new WrongValueException(this, MZul.NUMBER_REQUIRED, value));
		}
	}

	protected String coerceToString(Object value) {
		try {
			return value != null && getFormat() == null ? value instanceof BigDecimal
					? BigDecimals.toLocaleString((BigDecimal) value, getDefaultLocale()) : value.toString()
					/*just in case*/ : formatNumber(value, null);
		} catch (ArithmeticException ex) {
			throw new ArithmeticWrongValueException(this, ex.getMessage(), ex, value);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_scale != AUTO)
			renderer.render("scale", _scale);
	}

	private static Map<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(1);

	static {
		_properties.put("value", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object value) {
				if (value instanceof BigDecimal)
					((Decimalbox) cmp).setValue((BigDecimal) value);
				else if (value instanceof String || value == null) // ZK-3698: Handle null
					((Decimalbox) cmp).setValue((String) value);
			}

			public BigDecimal getValue(Component cmp) {
				return ((Decimalbox) cmp).getValue();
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
