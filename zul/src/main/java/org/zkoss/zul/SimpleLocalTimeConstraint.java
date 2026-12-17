/* SimpleLocalDateConstraint.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 13 17:04:23 CST 2019, Created by rudyhuang

Copyright (C) 2019 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;
import java.util.TimeZone;
import java.util.regex.Pattern;

import de.thetaphi.forbiddenapis.SuppressForbidden;

import org.zkoss.util.Locales;
import org.zkoss.util.TimeZones;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The constraint for a time of day, created by
 * {@link Timebox#setConstraint(String)}. Its bounds are {@link LocalTime}s.
 * In addition to the items of {@link SimpleConstraint}, a constraint string
 * accepts the range items of {@link AbstractSimpleDateTimeConstraint} with
 * bounds in the {@code HHmmss} format (24-hour clock), such as
 * {@code "between 093000 and 183000"} or {@code "before 210000"}.
 * A {@link Date} value is converted to a {@link LocalTime} in the time zone of
 * {@link #setTimeZone} before it is compared with the bounds.
 *
 * <p>The flags {@link #NO_FUTURE}, {@link #NO_PAST} and {@link #NO_TODAY} of a
 * constraint string are checked by {@link SimpleConstraint#validate}, which
 * compares the date part of a {@link Date} value with today; use the range
 * items to limit the time of day.
 *
 * @author rudyhuang
 * @since 9.0.0
 */
public class SimpleLocalTimeConstraint extends AbstractSimpleDateTimeConstraint<LocalTime> {
	/** Constructs a constraint with flags.
	 * With {@link #NO_FUTURE} or {@link #NO_PAST}, the ending or beginning
	 * bound is the current time of day in the default time zone of the JVM,
	 * as of the construction.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 */
	public SimpleLocalTimeConstraint(int flags) {
		super(flags);
	}

	/** Constructs a constraint with flags and an error message.
	 * With {@link #NO_FUTURE} or {@link #NO_PAST}, the ending or beginning
	 * bound is the current time of day in the default time zone of the JVM,
	 * as of the construction.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public SimpleLocalTimeConstraint(int flags, String errmsg) {
		super(flags, errmsg);
	}

	/** Constructs a regular-expression constraint. The regular expression
	 * applies to a {@link String} value only, so it does not check a time.
	 *
	 * @param regex the pattern; null for no regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public SimpleLocalTimeConstraint(Pattern regex, String errmsg) {
		super(regex, errmsg);
	}

	/** Constructs a constraint with flags and a regular expression.
	 * With {@link #NO_FUTURE} or {@link #NO_PAST}, the ending or beginning
	 * bound is the current time of day in the default time zone of the JVM,
	 * as of the construction.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param regex the pattern for a {@link String} value; null for no
	 * regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public SimpleLocalTimeConstraint(int flags, Pattern regex, String errmsg) {
		super(flags, regex, errmsg);
	}

	/** Constructs a constraint with flags and a time range.
	 * With {@link #NO_FUTURE} or {@link #NO_PAST} and no ending or beginning,
	 * that bound is the current time of day in the default time zone of the
	 * JVM, as of the construction.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param begin the beginning time (inclusive), or null for no beginning
	 * @param end the ending time (inclusive), or null for no ending
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public SimpleLocalTimeConstraint(int flags, LocalTime begin, LocalTime end, String errmsg) {
		super(flags, errmsg);
		_beg = begin;
		_end = end;
		fixConstraint();
	}

	/** Constructs a constraint with a list of constraints separated by comma.
	 * The string is parsed the first time {@link #validate} is called.
	 *
	 * @param constraint a list of constraints separated by comma.
	 * Example: {@code "between 093000 and 183000"}, {@code "before 210000"}
	 */
	public SimpleLocalTimeConstraint(String constraint) {
		super(constraint);
	}

	@SuppressForbidden
	protected void fixConstraint() {
		if ((_flags & NO_FUTURE) != 0 && _end == null)
			_end = LocalTime.now();
		if ((_flags & NO_PAST) != 0 && _beg == null)
			_beg = LocalTime.now();
	}

	/** Validates the value as {@link SimpleConstraint#validate} does, then
	 * converts a {@link Date} value to a {@link LocalTime} in the time zone of
	 * {@link #setTimeZone} and checks it against the range.
	 *
	 * @throws WrongValueException if the value is not acceptable
	 */
	@Override
	public void validate(Component comp, Object value) throws WrongValueException {
		super.validate(comp, value);
		if (value instanceof Date) {
			final Instant instant = ((Date) value).toInstant();
			validate0(comp,
				LocalDateTime.ofInstant(instant, getZoneId(_tzone)).toLocalTime()
			);
		}
	}

	@Override
	protected LocalTime parseFrom(String val) throws UiException {
		try {
			return LocalTime.from(getDateFormat(_tzone).parse(val.trim()));
		} catch (DateTimeException ex) {
			throw new UiException("Not a time: " + val + ". Format: HHmmss", ex);
		}
	}

	private static DateTimeFormatter getDateFormat(TimeZone tzone) {
		return DateTimeFormatter.ofPattern("HHmmss", Locales.getCurrent())
				.withZone(getZoneId(tzone));
	}

	private static ZoneId getZoneId(TimeZone tzone) {
		return Optional.ofNullable(tzone).orElse(TimeZones.getCurrent()).toZoneId();
	}

	@Override
	protected String valueToString(Component comp, LocalTime value) {
		if (value == null)
			return "";
		if (comp instanceof Datebox) {
			final ZoneId zoneId = getZoneId(_tzone);
			return ((Datebox) comp).coerceToString(
				Date.from(ZonedDateTime.of(LocalDate.now(zoneId), value, zoneId).toInstant())
			);
		}
		return getDateFormat(_tzone).format(value);
	}
}
