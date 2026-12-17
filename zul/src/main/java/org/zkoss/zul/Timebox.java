/* Timebox.java


 Purpose:

 Description:

 History:
 	Jul 9, 2007 10:03:38 AM , Created by Dennis Chen


 Copyright (C) 2007 Potix Corporation. All Rights Reserved.

 {{IS_RIGHT
 This program is distributed under LGPL Version 2.1 in the hope that
 it will be useful, but WITHOUT ANY WARRANTY.
 }}IS_RIGHT
 */
package org.zkoss.zul;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import de.thetaphi.forbiddenapis.SuppressForbidden;

import org.zkoss.json.JavaScriptValue;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.text.DateFormats;
import org.zkoss.util.Locales;
import org.zkoss.util.TimeZones;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.DateTimeFormatInputElement;
import org.zkoss.zul.mesg.MZul;

/**
 * An input box for a time of day. The value is a {@link java.util.Date};
 * the fields shown and edited, such as the hour, minute and second, are those
 * of {@link #getRealFormat}, in the time zone of
 * {@link #getTimeZone}. An empty input has the value null.
 *
 * <p>Default {@link #getZclass}: z-timebox. (since 3.5.0)
 *
 * <p>The timebox handles the following keys, acting on the field at the caret:
 * <ul>
 * <li>0-9: type the digit into the field.</li>
 * <li>Up and Down: increase or decrease the field.</li>
 * <li>Delete and Backspace: delete digits of the field.</li>
 * </ul>
 * Other printable keys are ignored.
 *
 * <p>Like {@link Combobox} and {@link Datebox},
 * the value of a read-only time box ({@link #isReadonly}) can be changed
 * by clicking the up or down button (though users cannot type anything
 * in the input box).
 *
 * <p>A constraint string accepts a time range in addition to the items of
 * {@link SimpleConstraint}; see {@link #setConstraint(String)}.
 * <pre>{@code
 * <timebox format="HH:mm" constraint="between 090000 and 180000"/>
 * }</pre>
 *
 * <p>Since 10.0.0, if cols is not set by user, it will match the formatted value at the beginning
 * (or 5 when value is null).
 *
 * @author Dennis Chen
 * @since 3.0.0
 */
public class Timebox extends DateTimeFormatInputElement {
	/** The fallback time format of {@link #getDefaultFormat}, used when no
	 * time format is found for the locale. */
	public static final String DEFAULT_FORMAT = "HH:mm";
	private boolean _btnVisible = true;
	private static Date _dummyDate = new Date();
	private static int DEFAULT_COLS_VALUE = Integer.MAX_VALUE;

	/** Constructs a timebox with the default format ({@link #getDefaultFormat})
	 * and no value.
	 */
	public Timebox() {
		_cols = DEFAULT_COLS_VALUE;
		setFormat("");
	}

	/** Constructs a timebox with the given value.
	 * @param date the initial value, or null for none
	 */
	public Timebox(Date date) throws WrongValueException {
		this();
		setValue(date);
	}

	/** Constructs a timebox with the given value,
	 * as {@link #setValueInZonedDateTime} sets it.
	 * @param value the initial value, or null for none
	 */
	public Timebox(ZonedDateTime value) throws WrongValueException {
		this();
		setValueInZonedDateTime(value);
	}

	/** Constructs a timebox with the given value,
	 * as {@link #setValueInLocalDateTime} sets it.
	 * @param value the initial value, or null for none
	 */
	public Timebox(LocalDateTime value) throws WrongValueException {
		this();
		setValueInLocalDateTime(value);
	}

	/** Constructs a timebox with the given value,
	 * as {@link #setValueInLocalTime} sets it.
	 * @param value the initial value, or null for none
	 */
	public Timebox(LocalTime value) throws WrongValueException {
		this();
		setValueInLocalTime(value);
	}

	/** Sets the time format.
	 * <p>If null or empty is specified, {@link #getDefaultFormat} is assumed.
	 * Since 5.0.7, you could specify one of the following reserved words,
	 * and {@link DateFormats#getTimeFormat} will be used to retrieve the real
	 * format.
	 * <table>
	 * <caption>Format length options</caption>
	 * <tr><th>Word</th><th>Real format</th></tr>
	 * <tr><td>short</td>
	 * <td>{@link DateFormats#getTimeFormat} with {@link DateFormat#SHORT}</td></tr>
	 * <tr><td>medium</td>
	 * <td>{@link DateFormats#getTimeFormat} with {@link DateFormat#MEDIUM}</td></tr>
	 * <tr><td>long</td>
	 * <td>{@link DateFormats#getTimeFormat} with {@link DateFormat#LONG}</td></tr>
	 * <tr><td>full</td>
	 * <td>{@link DateFormats#getTimeFormat} with {@link DateFormat#FULL}</td></tr>
	 * </table>
	 *
	 * <p>Otherwise, the format is a {@link SimpleDateFormat} pattern combining
	 * the following letters, such as {@code "HH:mm:ss"} or {@code "hh:mm a"}:
	 * <table>
	 * <caption>Pattern letters</caption>
	 * <tr><th>Letter</th><th>Time component</th><th>Examples</th></tr>
	 * <tr><td>{@code a}</td><td>Am/pm marker</td><td>{@code PM}</td></tr>
	 * <tr><td>{@code H}</td><td>Hour in day (0-23)</td><td>{@code 0}</td></tr>
	 * <tr><td>{@code k}</td><td>Hour in day (1-24)</td><td>{@code 24}</td></tr>
	 * <tr><td>{@code K}</td><td>Hour in am/pm (0-11)</td><td>{@code 0}</td></tr>
	 * <tr><td>{@code h}</td><td>Hour in am/pm (1-12)</td><td>{@code 12}</td></tr>
	 * <tr><td>{@code m}</td><td>Minute in hour</td><td>{@code 30}</td></tr>
	 * <tr><td>{@code s}</td><td>Second in minute</td><td>{@code 55}</td></tr>
	 * </table>
	 *
	 * <p>The new format is sent to the client together with the current value, and
	 * the client formats the value with it.
	 *
	 * @param format the format, a reserved word or a pattern; null or empty
	 * for {@link #getDefaultFormat}
	 * @see #getFormat
	 * @see #getRealFormat
	 * @since 5.0.0
	 */
	public void setFormat(String format) throws WrongValueException {
		if (!Objects.equals(getFormat(), format)) {
			String realformat = getRealFormat();
			if (realformat.indexOf("z") != -1) {
				String timezone = getFormattedTimezone();
				smartUpdate("timezone", timezone);
			}

			super.setFormat(format != null ? format : "");
		}
	}

	/** Returns the real format, i.e., the combination of the format patterns,
	 * such as {@code hh:mm}.
	 * <p>As described in {@link #setFormat}, a developer could specify
	 * an abstract name, such as short, or an empty string as the format,
	 * and this method will convert it to a real time format.
	 * @since 5.0.7
	 */
	public String getRealFormat() {
		final String format = getFormat();
		if (format == null || format.length() == 0)
			return getDefaultFormat();

		int ts = Datebox.toStyle(format);
		return ts != -111 ? DateFormats.getTimeFormat(ts, _locale, DEFAULT_FORMAT) : format;
	}

	/**
	 * Not supported: a date alone has no time to show.
	 * @exception UnsupportedOperationException always
	 */
	@Override
	public void setValueInLocalDate(LocalDate value) throws WrongValueException {
		throw new UnsupportedOperationException("need time");
	}

	/** Returns whether the up and down buttons (on the right of the input) are visible.
	 * <p>Default: true.
	 * @return whether the up and down buttons are visible
	 */
	public boolean isButtonVisible() {
		return _btnVisible;
	}

	/** Sets whether the up and down buttons (on the right of the input) are visible.
	 * @param visible whether to show the buttons
	 * @see #isButtonVisible
	 */
	public void setButtonVisible(boolean visible) {
		if (_btnVisible != visible) {
			_btnVisible = visible;
			smartUpdate("buttonVisible", visible);
		}
	}

	/**
	 * Sets the constraint from a constraint string by creating a
	 * {@link SimpleLocalTimeConstraint}: the items of {@link SimpleConstraint}
	 * plus a time range in the {@code HHmmss} format, such as
	 * {@code "between 093000 and 183000"} or {@code "before 210000"}.
	 * @param constr a list of constraints separated by comma, or null to remove
	 * the constraint
	 */
	@Override
	public void setConstraint(String constr) {
		setConstraint(constr != null ? new SimpleLocalTimeConstraint(constr) : null);
	}

	/**
	 * Returns the default format, which is used when constructing a timebox,
	 * or when {@link #setFormat} is called with null or empty.
	 * <p>Default: {@code DateFormats.getTimeFormat(DateFormat.DEFAULT, locale, "HH:mm")},
	 * where {@code locale} is the locale of this timebox, or null for the
	 * current locale (see {@link DateFormats#getTimeFormat}).
	 *
	 * <p>Though you might override this method to provide your own default format,
	 * it is suggested to specify the format for the current thread
	 * with {@link DateFormats#setLocalFormatInfo}.
	 * @return the default format pattern
	 * @since 5.0.7
	 */
	protected String getDefaultFormat() {
		return DateFormats.getTimeFormat(DateFormat.DEFAULT, _locale, "HH:mm");
		//We use HH:mm for backward compatibility
	}

	protected Object coerceFromString(String value) throws WrongValueException {
		if (value == null || value.length() == 0) {
			return null;
		}
		final String fmt = getRealFormat();
		final DateFormat df = getDateFormat(fmt);
		final Date date;
		try {
			date = df.parse(value);
		} catch (ParseException ex) {
			throw showCustomError(new WrongValueException(this, MZul.DATE_REQUIRED, new Object[] { value, fmt }));
		}
		return date;
	}

	protected String coerceToString(Object value) {
		final DateFormat df = getDateFormat(getRealFormat());
		return value != null ? df.format((Date) value) : "";
	}

	/** Returns the date format of the specified pattern.
	 *
	 * <p>Default: a {@link SimpleDateFormat} with the locale and time zone of
	 * this timebox, or the current ones if not set.
	 *
	 * @param fmt the pattern
	 * @return a new date format
	 */
	protected DateFormat getDateFormat(String fmt) {
		final DateFormat df = new SimpleDateFormat(fmt, _locale != null ? _locale : Locales.getCurrent());
		final TimeZone tz = _tzone != null ? _tzone : TimeZones.getCurrent();
		df.setTimeZone(tz);
		return df;
	}

	private String getUnformater() {
		if (org.zkoss.zk.ui.impl.Utils.markClientInfoPerDesktop(getDesktop(),
				"org.zkoss.zul.Timebox.unformater.isSent")) {
			return Library.getProperty("org.zkoss.zul.Timebox.unformater");
		}
		return null;
	}

	@SuppressForbidden
	private Object[] getRealSymbols() {
		if (_locale != null) {
			final String localeName = _locale.toString();
			if (org.zkoss.zk.ui.impl.Utils.markClientInfoPerDesktop(getDesktop(), getClass().getName() + localeName)) {
				final Map<String, String[]> map = new HashMap<String, String[]>(2);
				final Calendar cal = Calendar.getInstance(_locale);

				SimpleDateFormat df = new SimpleDateFormat("a", _locale);
				cal.set(Calendar.HOUR_OF_DAY, 3);
				final String[] ampm = new String[2];
				ampm[0] = df.format(cal.getTime());
				cal.set(Calendar.HOUR_OF_DAY, 15);
				ampm[1] = df.format(cal.getTime());
				map.put("APM", ampm);
				return new Object[] { localeName, map };
			}
			return new Object[] { localeName, null };
		}
		return null;
	}

	public String getZclass() {
		return _zclass == null ? "z-timebox" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		String realformat = getRealFormat();
		if (realformat.indexOf("z") != -1) {
			String timezone = getFormattedTimezone();
			renderer.render("timezoneAbbr", timezone);
		}

		if (getCols() == DEFAULT_COLS_VALUE) { // try to modify default col by value
			Date value = (Date) getRawValue();
			int cols = 5; // original default cols value
			if (value != null) {
				cols = coerceToString(value).length();
			}
			_cols = cols;
			renderer.render("cols", getCols());
		}

		if (!_btnVisible)
			renderer.render("buttonVisible", _btnVisible);

		String unformater = getUnformater();
		if (!Strings.isBlank(unformater))
			renderer.render("unformater", new JavaScriptValue(unformater)); // TODO: compress

		if (_locale != null)
			renderer.render("localizedSymbols", getRealSymbols());
	}

	private String getFormattedTimezone() {
		return getDateFormat("z").format(_dummyDate);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(1);

	static {
		_properties.put("buttonVisible", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Timebox) cmp).setButtonVisible(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Timebox) cmp).isButtonVisible();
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
