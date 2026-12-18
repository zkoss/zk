/* AbstractSimpleDateTimeConstraint.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 13 17:14:58 CST 2019, Created by rudyhuang

Copyright (C) 2019 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.util.TimeZone;
import java.util.regex.Pattern;

import org.zkoss.util.TimeZones;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.mesg.MZul;

/**
 * The base of the date and time constraints, which add a range to the items
 * of {@link SimpleConstraint}. In a constraint string, the range items are
 * <ul>
 * <li>{@code between <value> and <value>}: the value must be within both
 * bounds; the bounds are swapped if given in reverse order.</li>
 * <li>{@code before <value>}: the value must not be later than the bound.</li>
 * <li>{@code after <value>}: the value must not be earlier than the bound.</li>
 * </ul>
 * The bounds are inclusive, and a subclass decides the format of a bound in
 * {@link #parseFrom} and which values {@link #validate} checks against the range.
 *
 * <p>An input that has its own time zone, such as {@link Datebox}, passes it to
 * {@link #setTimeZone} when the constraint is set.
 *
 * @param <T> the type of a bound
 *
 * @author rudyhuang
 * @since 9.0.0
 */
public abstract class AbstractSimpleDateTimeConstraint<T extends Comparable<? super T>> extends SimpleConstraint {
	/** The beginning bound, or null for none. */
	protected T _beg;
	/** The ending bound, or null for none. */
	protected T _end;
	/** The time zone to parse the bounds and to convert a value in; it is
	 * the current time zone ({@link TimeZones#getCurrent}) when constructed.
	 */
	protected TimeZone _tzone = TimeZones.getCurrent();

	/** Constructs a constraint with flags.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 */
	public AbstractSimpleDateTimeConstraint(int flags) {
		super(flags);
		fixConstraint();
	}

	/** Constructs a constraint with flags and an error message.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public AbstractSimpleDateTimeConstraint(int flags, String errmsg) {
		super(flags, errmsg);
		fixConstraint();
	}

	/** Constructs a regular-expression constraint.
	 *
	 * @param regex the pattern a string value must match entirely; null for
	 * no regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public AbstractSimpleDateTimeConstraint(Pattern regex, String errmsg) {
		super(regex, errmsg);
		fixConstraint();
	}

	/** Constructs a constraint with flags and a regular expression.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param regex the pattern a string value must match entirely; null for
	 * no regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public AbstractSimpleDateTimeConstraint(int flags, Pattern regex, String errmsg) {
		super(flags, regex, errmsg);
		fixConstraint();
	}

	/** Constructs a constraint with a list of constraints separated by comma.
	 * The string is parsed the first time {@link #validate} is called.
	 *
	 * @param constraint a list of constraints separated by comma, in the
	 * syntax of {@link SimpleConstraint#SimpleConstraint(String)} plus the
	 * range items. Example: {@code "no empty, between 20071012 and 20071223"}
	 */
	public AbstractSimpleDateTimeConstraint(String constraint) {
		super(constraint);
		fixConstraint();
	}

	/** Completes the bounds from the flags; every constructor calls it.
	 * The subclasses in this package use the current date or time as the
	 * missing bound for {@link #NO_FUTURE} and {@link #NO_PAST}. Since a
	 * constraint string is parsed later, it has no effect on the flags of a
	 * string.
	 */
	protected abstract void fixConstraint();

	/** Returns the beginning bound, or null if there is none.
	 * For a constraint created from a string, it returns null until the
	 * string is parsed by the first {@link #validate}.
	 * @return the beginning bound, or null if there is none
	 */
	public T getBeginDate() {
		return _beg;
	}

	/** Returns the ending bound, or null if there is none.
	 * For a constraint created from a string, it returns null until the
	 * string is parsed by the first {@link #validate}.
	 * @return the ending bound, or null if there is none
	 */
	public T getEndDate() {
		return _end;
	}

	/**
	 * Sets the time zone to parse the bounds of the constraint string in and
	 * to convert a value in. A constraint string is parsed again on the next
	 * {@link #validate}, so its bounds follow the new time zone.
	 *
	 * @param tzone the time zone, or null for the current time zone
	 * ({@link TimeZones#getCurrent})
	 */
	public void setTimeZone(TimeZone tzone) {
		_tzone = tzone;
		_finishParseCst = false;
	}

	/** Parses the range items {@code between}, {@code before} and
	 * {@code after}, and passes the other items to the super method.
	 *
	 * @throws UiException if {@code between} has no {@code and}, a bound
	 * cannot be parsed, or the item is unknown
	 */
	@Override
	protected int parseConstraint(String constraint) throws UiException {
		if (constraint.startsWith("between")) {
			final int j = constraint.indexOf("and", 7);
			if (j < 0)
				throw new UiException("Constraint syntax error: " + constraint);
			_beg = parseFrom(constraint.substring(7, j));
			_end = parseFrom(constraint.substring(j + 3));
			if (_beg.compareTo(_end) > 0) {
				final T d = _beg;
				_beg = _end;
				_end = d;
			}
			return 0;
		} else if (constraint.startsWith("before") && !constraint.startsWith("before_")) {
			_end = parseFrom(constraint.substring(6));
			return 0;
		} else if (constraint.startsWith("after") && !constraint.startsWith("after_")) {
			_beg = parseFrom(constraint.substring(5));
			return 0;
		}
		return super.parseConstraint(constraint);
	}

	/** Parses a bound of the constraint string.
	 *
	 * @param val the bound as written in the constraint string, not trimmed
	 * @return the bound
	 * @throws UiException if the bound cannot be parsed
	 */
	protected abstract T parseFrom(String val) throws UiException;

	@Override
	public void validate(Component comp, Object value) throws WrongValueException {
		super.validate(comp, value);
	}

	/** Checks a value, already converted to the bound type, against the range.
	 *
	 * @param comp the component being validated
	 * @param value the value to check
	 * @throws WrongValueException if the value is before the beginning or
	 * after the ending bound; it carries the custom error message if any, or
	 * else the localized out-of-range message showing the range
	 */
	protected void validate0(Component comp, T value) throws WrongValueException {
		if (_beg != null && _beg.compareTo(value) > 0) {
			throw outOfRangeValue(comp);
		}
		if (_end != null && _end.compareTo(value) < 0) {
			throw outOfRangeValue(comp);
		}
	}

	private WrongValueException outOfRangeValue(Component comp) {
		final String errmsg = getErrorMessage(comp);
		if (errmsg != null)
			return new WrongValueException(comp, errmsg);

		final String s = _beg != null ? _end != null ? valueToString(comp, _beg) + " ~ " + valueToString(comp, _end)
				: ">= " + valueToString(comp, _beg) : "<= " + valueToString(comp, _end);
		return new WrongValueException(comp, MZul.OUT_OF_RANGE, s);
	}

	/** Formats a bound for the out-of-range message.
	 *
	 * @param comp the component being validated
	 * @param value the bound to format
	 * @return the formatted bound
	 */
	protected abstract String valueToString(Component comp, T value);
}
