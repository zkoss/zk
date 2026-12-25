/* NumberInputElement.java

	Purpose:
		
	Description:
		
	History:
		Fri May  4 11:39:46     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.zkoss.json.JSONValue;
import org.zkoss.lang.JVMs;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.math.RoundingModes;
import org.zkoss.util.Locales;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.sys.ObjectPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;

/**
 * A skeletal implementation of an input component that holds a number, such as
 * {@link org.zkoss.zul.Intbox}, {@link org.zkoss.zul.Decimalbox} and
 * {@link org.zkoss.zul.Doublebox}. It adds a rounding mode and a locale to the
 * format of {@link FormatInputElement}.
 *
 * @author tomyeh
 */
public abstract class NumberInputElement extends FormatInputElement {
	private int _rounding = BigDecimal.ROUND_HALF_EVEN;
	private Locale _locale;

	/** Sets the rounding mode, as {@link #getRoundingMode} describes.
	 *
	 * @param mode the rounding mode. Allowed values:
	 * {@link BigDecimal#ROUND_CEILING}, {@link BigDecimal#ROUND_DOWN},
	 * {@link BigDecimal#ROUND_FLOOR}, {@link BigDecimal#ROUND_HALF_DOWN},
	 * {@link BigDecimal#ROUND_HALF_UP}, {@link BigDecimal#ROUND_HALF_EVEN},
	 * {@link BigDecimal#ROUND_UNNECESSARY} and {@link BigDecimal#ROUND_UP}
	 * @see #getRoundingMode
	 */
	public void setRoundingMode(int mode) {
		if (_rounding != mode) {
			if (!JVMs.isJava6())
				throw new UnsupportedOperationException("Java 6 or above is required");
			_rounding = mode;
			smartUpdate("rounding", mode);
		}
	}

	/** Sets the rounding mode by its name.
	 *
	 * @param name the name of the rounding mode, case-insensitive, not null. Allowed values:
	<dl>
	<dt>CEILING</dt>
	<dd>Rounding mode to round towards positive infinity.</dd>
	<dt>DOWN</dt>
	<dd>Rounding mode to round towards zero.</dd>
	<dt>FLOOR</dt>
	<dd>Rounding mode to round towards negative infinity.</dd>
	<dt>HALF_DOWN</dt>
	<dd>Rounding mode to round towards "nearest neighbor" unless both neighbors are equidistant, in which case round down.</dd>
	<dt>HALF_EVEN</dt>
	<dd>Rounding mode to round towards the "nearest neighbor" unless both neighbors are equidistant, in which case, round towards the even neighbor.</dd>
	<dt>HALF_UP</dt>
	<dd>Rounding mode to round towards "nearest neighbor" unless both neighbors are equidistant, in which case round up.</dd>
	<dt>UNNECESSARY</dt>
	<dd>Rounding mode to assert that the requested operation has an exact result, hence no rounding is necessary.</dd>
	<dt>UP</dt>
	<dd>Rounding mode to round away from zero.</dd>
	</dl>
	 * @throws IllegalArgumentException if the name is none of the above
	 * @see #getRoundingMode
	 * @see RoundingModes
	 */
	public void setRoundingMode(String name) {
		setRoundingMode(RoundingModes.valueOf(name));
	}

	/** Returns the rounding mode used to format the value. A
	 * {@link org.zkoss.zul.Decimalbox} with a scale ({@link org.zkoss.zul.Decimalbox#getScale})
	 * also uses it to round the value to that scale.
	 * <p>Default: {@link BigDecimal#ROUND_HALF_EVEN}.
	 * @return the rounding mode, one of the {@link BigDecimal} {@code ROUND_} constants
	 * @see #setRoundingMode(int)
	 */
	public int getRoundingMode() {
		return _rounding;
	}

	/** Returns the locale used to identify the symbols of this input, such as
	 * the decimal and grouping separators.
	 * <p>Default: null, which means the current locale ({@link Locales#getCurrent}) is used.
	 * A {@code locale:} format ({@link #getFormat}) takes precedence over this locale
	 * and the current locale;
	 * see {@link #getDefaultLocale}.
	 * @return the locale, or null for the current locale
	 * @since 5.0.8
	 * @see #setLocale(Locale)
	 */
	public Locale getLocale() {
		return _locale;
	}

	/** Sets the locale used to identify the symbols of this input, and re-renders it.
	 * <p>If {@link #getFormat()} is null, the format is set to
	 * {@link #getDefaultFormat()} (since 5.0.9).
	 * @param locale the locale, or null to use the current locale
	 * @since 5.0.8
	 * @see #getLocale
	 */
	public void setLocale(Locale locale) {
		if (!Objects.equals(_locale, locale)) {
			_locale = locale;

			if (getFormat() == null)
				setFormat(getDefaultFormat());

			invalidate();
		}
	}

	/** Sets the locale by its name, such as {@code de_DE}.
	 * @param locale the name of the locale; null or "" to use the current locale
	 * @since 5.0.8
	 * @see #setLocale(Locale)
	 */
	public void setLocale(String locale) {
		setLocale(locale != null && locale.length() > 0 ? Locales.getLocale(locale) : null);
	}

	/** Returns the real symbols according to the current locale.
	 * @since 5.0.8
	 */
	private String getRealSymbols() {
		if (_locale != null || isLocaleFormat()) {
			Locale usedLocale = getDefaultLocale();
			String localeName = usedLocale.toString();
			if (org.zkoss.zk.ui.impl.Utils.markClientInfoPerDesktop(getDesktop(),
					"org.zkoss.zul.impl.NumberInputElement" + localeName)) {
				final DecimalFormatSymbols symbols = new DecimalFormatSymbols(usedLocale);
				Map<String, String> map = new HashMap<String, String>();
				map.put("GROUPING", String.valueOf(symbols.getGroupingSeparator()));
				map.put("DECIMAL", String.valueOf(symbols.getDecimalSeparator()));
				map.put("PERCENT", String.valueOf(symbols.getPercent()));
				map.put("PER_MILL", String.valueOf(symbols.getPerMill()));
				map.put("MINUS", String.valueOf(symbols.getMinusSign()));
				return JSONValue.toJSONString(new Object[] { localeName, map });
			} else
				return JSONValue.toJSONString(new Object[] { localeName, null });
		}
		return null;
	}

	/**
	 * Returns whether {@link #getFormat()} starts with {@code locale:}, such as
	 * {@code locale:de-DE}, which formats the value with the default pattern of that locale.
	 * @return true if the format names a locale
	 * @since 9.5.1
	 */
	protected boolean isLocaleFormat() {
		String format = getFormat();
		return format != null && format.startsWith("locale:");
	}

	/** Returns the locale this input formats and parses with (never null): the locale
	 * named by a {@code locale:} format (see {@link #isLocaleFormat}), else
	 * {@link #getLocale}, else {@link Locales#getCurrent}.
	 * @return the locale to use
	 * @since 5.0.10
	 */
	protected Locale getDefaultLocale() {
		if (isLocaleFormat())
			return Locales.getLocale(getFormat().substring(7), '-');
		return _locale != null ? _locale : Locales.getCurrent();
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_rounding != BigDecimal.ROUND_HALF_EVEN)
			renderer.render("_rounding", _rounding);
		if (_locale != null)
			renderer.render("localizedSymbols", getRealSymbols());
	}

	/**
	 * Returns the format that {@link #setLocale(Locale)} applies when no format is set.
	 * <p>Default: {@code ##,##0.##}; override it with the following setting in {@code zk.xml}:
	 * <pre>{@code
	 *	<library-property>
	 *		<name>org.zkoss.zul.numberFormat</name>
	 *		<value>##,##0.##</value>
	 *	</library-property>
	 * }</pre>
	 * @return the default format
	 * @since 5.0.9
	 * @see #setLocale(Locale)
	 */
	protected String getDefaultFormat() {
		return Library.getProperty("org.zkoss.zul.numberFormat", "##,##0.##");
	}

	/** Formats a number, such as an {@link Integer} or a {@link BigDecimal}, into a string
	 * with {@link #getDefaultLocale} and the rounding mode.
	 *
	 * @param value the number to format; null gives ""
	 * @param defaultFormat the format used if {@link #getFormat} returns null.
	 * If both are null, or the format names a locale, the locale's default number format is used.
	 * @return the formatted string
	 * @see #toNumberOnly
	 */
	protected String formatNumber(Object value, String defaultFormat) {
		if (value == null)
			return "";

		final DecimalFormat df = (DecimalFormat) NumberFormat.getInstance(getDefaultLocale());
		if (_rounding != BigDecimal.ROUND_HALF_EVEN)
			df.setRoundingMode(RoundingMode.valueOf(_rounding));

		String fmt = getFormat();
		if (fmt == null)
			fmt = defaultFormat;
		if (fmt != null && !isLocaleFormat()) {
			try {
				df.applyPattern(fmt); //Bug ZK-1518: should try apply pattern first
			} catch (IllegalArgumentException e) {
				if (_locale != null)
					df.applyLocalizedPattern(fmt); //Bug ZK-1227: apply localized pattern for decimalbox
			}
		}
		return df.format(value);
	}

	/** Filters out the characters that are not part of the number, such as the
	 * grouping separator, whitespace and the literals of the format, from the given text.
	 * It lets a user enter a number with or without the format.
	 * The locale's minus sign and decimal separator become {@code -} and {@code .},
	 * and a number in parentheses becomes negative.
	 *
	 * @param val the text a user entered
	 * @return a two-element array. The first element is the string to
	 * parse, for example with {@link Double#parseDouble}.
	 * The second element is an {@link Integer} telling how many decimal digits the
	 * result shall be scaled by, from a percent or per-mille sign: if it is 2,
	 * the result shall be divided by 10<sup>2</sup>. Both elements are null if
	 * {@code val} is null.
	 * @see #formatNumber
	 */
	protected Object[] toNumberOnly(String val) {
		if (val == null)
			return new Object[] { null, null };

		final DecimalFormatSymbols symbols = new DecimalFormatSymbols(getDefaultLocale());
		final char GROUPING = symbols.getGroupingSeparator(), DECIMAL = symbols.getDecimalSeparator(),
				PERCENT = symbols.getPercent(), PER_MILL = symbols.getPerMill(), //1/1000
				//not support yet: INFINITY = symbols.getInfinity(), NAN = symbols.getNaN(),
				MINUS = symbols.getMinusSign();
		final String fmt = getFormat();
		StringBuffer sb = null;
		int divscale = 0; //the second element
		boolean minus = false;
		for (int j = 0, len = val.length(); j < len; ++j) {
			final char cc = val.charAt(j);

			boolean ignore = false;
			//We handle percent and (nnn) specially
			if (cc == PERCENT) {
				divscale += 2;
				ignore = true;
			} else if (cc == PER_MILL) {
				divscale += 3;
				ignore = true;
			} else if (cc == '(') {
				minus = true;
				ignore = true;
			} else if (cc == '+') {
				ignore = true;
			}

			//We don't add if cc shall be ignored (not alphanum but in fmt)
			if (!ignore)
				ignore = (cc < '0' || cc > '9') && cc != DECIMAL && cc != MINUS && cc != '+'
						&& (Character.isWhitespace(cc) || cc == GROUPING || cc == ')'
								|| (fmt != null && fmt.indexOf(cc) >= 0));
			if (ignore) {
				if (sb == null)
					sb = new StringBuffer(len).append(val.substring(0, j));
			} else {
				final char c2 = cc == MINUS ? '-' : cc == DECIMAL ? '.' : cc;
				if (cc != c2) {
					if (sb == null)
						sb = new StringBuffer(len).append(val.substring(0, j));
					sb.append(c2);
				} else if (sb != null) {
					sb.append(c2);
				}
			}
		}
		if (minus) {
			if (sb == null)
				sb = new StringBuffer(val.length() + 1).append(val);
			if (sb.length() > 0) {
				if (sb.charAt(0) == '-') {
					sb.deleteCharAt(0);
				} else {
					sb.insert(0, '-');
				}
			}
		}

		if (fmt != null && divscale > 0) {
			l_out: for (int j = 0, k, len = fmt.length(); (k = fmt.indexOf('\'', j)) >= 0;) {
				while (++k < len) {
					final char cc = fmt.charAt(k);
					if (cc == '%')
						divscale -= 2;
					else if (cc == '‰')
						divscale -= 3;
					else if (cc == '\'') {
						++k;
						break;
					}
					if (divscale <= 0) {
						divscale = 0;
						break l_out;
					}
				}
				j = k;
			}
		}

		return new Object[] { (sb != null ? sb.toString() : val), Integer.valueOf(divscale) };
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(2);

	static {
		_properties.put("locale", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object locale) {
				if (locale instanceof String)
					((NumberInputElement) cmp).setLocale((String) locale);
				else if (locale instanceof Locale)
					((NumberInputElement) cmp).setLocale((Locale) locale);
			}

			public String getValue(Component cmp) {
				return ((NumberInputElement) cmp).getLocale().toString();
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
