/* SimpleConstraint.java

	Purpose:

	Description:

	History:
		Tue Jun 28 13:58:11     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Date;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.owasp.encoder.Encode;

import org.zkoss.lang.Classes;
import org.zkoss.util.Dates;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.mesg.MZul;

/**
 * The default constraint, created by
 * {@link org.zkoss.zul.impl.InputElement#setConstraint(String)} from the
 * {@code constraint} attribute. It supports flags such as no empty or no
 * zero, a regular expression and a custom error message.
 *
 * <p>A constraint string is a list of items separated by commas:
 * <ul>
 * <li>A flag: {@code no positive}, {@code no negative}, {@code no zero},
 * {@code no empty}, {@code no future}, {@code no past}, {@code no today},
 * {@code strict} or {@code server}. See the constants of the same names.</li>
 * <li>An error-box position, such as {@code end_before} or {@code after_start};
 * see {@link #BEFORE_START} and the following constants.</li>
 * <li>A regular expression enclosed in slashes, optionally followed by the
 * flags {@code i}, {@code m}, {@code s} or {@code u}, such as
 * {@code /[a-z]+/i}. A string value must match it entirely.</li>
 * <li>A colon followed by the error message to show instead of the
 * default one.</li>
 * </ul>
 * For example,
 * <pre>{@code
 * <textbox constraint="no empty, /.+@.+\.[a-z]+/: Please enter an e-mail address"/>
 * <intbox constraint="no negative, no zero"/>
 * }</pre>
 *
 * <p>Combine the flags to narrow the accepted values: {@code no positive, no zero}
 * accepts only negative numbers. Subclasses add items for specific
 * components, such as the date range of {@link SimpleDateConstraint}.
 *
 * <p>The client widget validates the same string first; see
 * {@link #getClientConstraint}. The client also accepts a message per item, such as
 * {@code no empty: Required, /[0-9]+/: Digits only}, and a message in curly
 * braces that contains commas; the server stops parsing at the first colon
 * outside a regular expression and uses the rest as one message for every item,
 * so items after it (such as the regex in that example) are checked only at the
 * client.
 *
 * @author tomyeh
 */
public class SimpleConstraint implements Constraint, ClientConstraint, java.io.Serializable {
	private static final long serialVersionUID = 20070411L;

	/** Positive numbers are not allowed.
	 * For a date, it is the same as {@link #NO_FUTURE}. */
	public static final int NO_POSITIVE = 0x0001;
	/** Negative numbers are not allowed.
	 * For a date, it is the same as {@link #NO_PAST}. */
	public static final int NO_NEGATIVE = 0x0002;
	/** Zero is not allowed. For a date, it is the same as {@link #NO_TODAY}. */
	public static final int NO_ZERO = 0x0004;
	/** An empty value is not allowed: null, or an empty string for a text value.
	 * Without this flag, an empty number or date input is accepted as null.
	 * The client widget also rejects a text of only whitespace; the server does not.
	 */
	public static final int NO_EMPTY = 0x0100;
	/**
	 * For a {@link Combobox}, a non-empty value must equal, ignoring case, the
	 * label of one of its enabled and visible items. Other components ignore it.
	 */
	public static final int STRICT = 0x0200;
	/**
	 * Indicates that this constraint requires immediate server validation.
	 * <p>
	 * If this flag is set, after client-side validation succeeds, the value
	 * will be immediately sent to the server for validation by calling {@link #validate}.
	 * <p>
	 * If this flag is not set, the validated value will be queued similarly to
	 * regular unmonitored events and sent to the server at a later time.
	 */
	public static final int SERVER = 0x0400;
	/** A date in the future is not allowed. Only the date part is compared,
	 * in the time zone of the current session or thread.
	 */
	public static final int NO_FUTURE = NO_POSITIVE;
	/** A date in the past is not allowed. Only the date part is compared,
	 * in the time zone of the current session or thread.
	 */
	public static final int NO_PAST = NO_NEGATIVE;
	/** Today is not allowed. Only the date part is compared,
	 * in the time zone of the current session or thread.
	 */
	public static final int NO_TODAY = NO_ZERO;
	/** Opens the error box at the {@code before_start} position of the input.
	 * The position constants, from this one to {@link #AFTER_POINTER}, use the
	 * position names of {@link Popup#open(Component, String)}. Specify at most
	 * one: they share the same bits, so combining two yields another position.
	 * Without one, the client picks the default position
	 * of the error box.
	 */
	public static final int BEFORE_START = 0x1000;
	/** Opens the error box at the {@code before_end} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int BEFORE_END = 0x2000;
	/** Opens the error box at the {@code end_before} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int END_BEFORE = 0x3000;
	/** Opens the error box at the {@code end_after} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int END_AFTER = 0x4000;
	/** Opens the error box at the {@code after_end} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int AFTER_END = 0x5000;
	/** Opens the error box at the {@code after_start} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int AFTER_START = 0x6000;
	/** Opens the error box at the {@code start_after} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int START_AFTER = 0x7000;
	/** Opens the error box at the {@code start_before} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int START_BEFORE = 0x8000;
	/** Opens the error box at the {@code overlap} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int OVERLAP = 0x9000;
	/** Opens the error box at the {@code overlap_end} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int OVERLAP_END = 0xa000;
	/** Opens the error box at the {@code overlap_before} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int OVERLAP_BEFORE = 0xb000;
	/** Opens the error box at the {@code overlap_after} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int OVERLAP_AFTER = 0xc000;
	/** Opens the error box at the {@code at_pointer} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int AT_POINTER = 0xd000;
	/** Opens the error box at the {@code after_pointer} position of the input.
	 * @see #BEFORE_START
	 */
	public static final int AFTER_POINTER = 0xe000;

	/** The flags, a combination of {@link #NO_POSITIVE} and others.
	 * For a constraint created from a string, it is filled in when the string is parsed.
	 */
	protected int _flags;
	/** Whether the constraint string, if any, has been parsed. A subclass sets it
	 * to false to have the string parsed again on the next {@link #validate}.
	 */
	protected boolean _finishParseCst = true;
	private Pattern _regex;
	private String _errmsg;
	private String _raw;
	private String _refined;

	/** Constructs a constraint with flags, and no regular expression or
	 * custom error message.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 */
	public SimpleConstraint(int flags) {
		this(flags, (Pattern) null, null);
	}

	/** Constructs a constraint with flags and an error message.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 */
	public SimpleConstraint(int flags, String errmsg) {
		this(flags, (Pattern) null, errmsg);
	}

	/** Constructs a regular-expression constraint. A string value must
	 * match the whole pattern.
	 *
	 * @param regex the pattern; null for no regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 * @since 8.0.1
	 */
	public SimpleConstraint(Pattern regex, String errmsg) {
		this(0, regex, errmsg);
	}

	/** Constructs a constraint with flags and a regular expression.
	 * The client receives the flags, the pattern and the message as is; it
	 * builds a JavaScript regular expression from {@link Pattern#pattern()},
	 * so the flags of the {@link Pattern} are not sent.
	 *
	 * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
	 * {@link #NO_ZERO}, and so on.
	 * @param regex the pattern a string value must match entirely; null for
	 * no regular expression
	 * @param errmsg the error message to show instead of the default one;
	 * ignored if null or empty
	 * @since 8.0.1
	 */
	public SimpleConstraint(int flags, Pattern regex, String errmsg) {
		_flags = flags;
		_regex = regex;
		_errmsg = errmsg == null || errmsg.length() == 0 ? null : errmsg;
		_raw = null;
	}

	/** Constructs a constraint from a constraint string, in the syntax described
	 * in the class description.
	 * The string is kept as is and parsed the first time {@link #validate} is
	 * called, so {@link #getFlags} and {@link #getErrorMessage} reflect it only
	 * after that, and an unknown item throws {@link UiException} then.
	 *
	 * @param constraint a list of constraints separated by comma, such as
	 * {@code no positive, no zero} or {@code /.+@.+\.[a-z]+/: email only}
	 * @since 3.0.2
	 */
	public SimpleConstraint(String constraint) {
		_raw = constraint;
		_finishParseCst = false;
	}

	private void parseCst(String constraint) {
		String regex = null, errmsg = null, regexFlags = "";
		l_out:
		for (int j = 0, k = 0, len = constraint.length(); k >= 0; j = k + 1) {
			for (; ; ++j) {
				if (j >= len)
					break l_out;

				char cc = constraint.charAt(j);
				switch (cc) {
					case '/':
						boolean hasEndingSlash = false;
						for (k = ++j; ; ++k) {
							if (k >= len) {
								k = -1;
								break;
							}

							cc = constraint.charAt(k);
							if (cc == '/') {
								hasEndingSlash = true;
								break;
							}
							if (cc == '\\')
								++k;
						}
						if (hasEndingSlash) {
							String restCst = constraint.substring(k + 1);
							Pattern pattern = Pattern.compile(".*?(?=,|:|$)");
							final Matcher matcher = pattern.matcher(restCst);
							if (matcher.find()) {
								regexFlags = matcher.group(0).trim();
							}
						}
						regex = k >= 0 ? constraint.substring(j, k) : constraint.substring(j);
						if (regexFlags.length() > 0)
							k += regexFlags.length();
						continue l_out;
					case ':':
						errmsg = constraint.substring(j + 1).trim();
						break l_out;
				}
				if (!Character.isWhitespace(cc))
					break;
			}

			String s;
			for (k = j; ; ++k) {
				if (k >= len) {
					s = constraint.substring(j);
					k = -1;
					break;
				}
				final char cc = constraint.charAt(k);
				if (cc == ',' || cc == ':' || cc == ';' || cc == '/') {
					s = constraint.substring(j, k);
					if (cc == ':' || cc == '/')
						--k;
					break;
				}
			}

			_flags |= parseConstraint(s.trim().toLowerCase(java.util.Locale.ENGLISH));
		}
		_regex = getRegex(regex, regexFlags);
		_errmsg = errmsg == null || errmsg.length() == 0 ? null : errmsg;
	}

	private Pattern getRegex(String regex, String regexFlags) {
		if (regex == null || regex.length() == 0)
			return null;
		if (regexFlags.length() == 0) {
			return Pattern.compile(regex);
		} else { // ZK-4863: add pattern flags
			int regexFlag = 0;
			if (regexFlags.contains("i"))
				regexFlag |= Pattern.CASE_INSENSITIVE;
			if (regexFlags.contains("m"))
				regexFlag |= Pattern.MULTILINE;
			if (regexFlags.contains("s"))
				regexFlag |= Pattern.DOTALL;
			if (regexFlags.contains("u"))
				regexFlag |= Pattern.UNICODE_CASE;

			return Pattern.compile(regex, regexFlag);
		}
	}

	/** Returns a new constraint for a constraint string; the same as
	 * {@link #SimpleConstraint(String)}.
	 *
	 * @param constraint a list of constraints separated by comma.
	 * Example: {@code no positive, no zero}
	 * @return a new constraint
	 */
	public static SimpleConstraint getInstance(String constraint) {
		return new SimpleConstraint(constraint);
	}

	/** Parses one item of the constraint string into a flag.
	 * For example, "no positive" is parsed to {@link #NO_POSITIVE}.
	 *
	 * <p>A subclass overrides it to support more items: handle the item and
	 * return 0, or call the super method for the rest.
	 *
	 * @param constraint the item, trimmed and in lower case
	 * @return the flag of the item, or 0 for an empty item
	 * @throws UiException if the item is unknown
	 * @since 3.0.2
	 */
	protected int parseConstraint(String constraint) throws UiException {
		if (constraint.equals("no positive"))
			return NO_POSITIVE;
		else if (constraint.equals("no negative"))
			return NO_NEGATIVE;
		else if (constraint.equals("no zero"))
			return NO_ZERO;
		else if (constraint.equals("no empty"))
			return NO_EMPTY;
		else if (constraint.equals("no future"))
			return NO_FUTURE;
		else if (constraint.equals("no past"))
			return NO_PAST;
		else if (constraint.equals("no today"))
			return NO_TODAY;
		else if (constraint.equals("strict"))
			return STRICT;
		else if (constraint.equals("server"))
			return SERVER;
		else if (constraint.equals("before_start"))
			return BEFORE_START;
		else if (constraint.equals("before_end"))
			return BEFORE_END;
		else if (constraint.equals("end_before"))
			return END_BEFORE;
		else if (constraint.equals("end_after"))
			return END_AFTER;
		else if (constraint.equals("after_end"))
			return AFTER_END;
		else if (constraint.equals("after_start"))
			return AFTER_START;
		else if (constraint.equals("start_after"))
			return START_AFTER;
		else if (constraint.equals("start_before"))
			return START_BEFORE;
		else if (constraint.equals("overlap"))
			return OVERLAP;
		else if (constraint.equals("overlap_end"))
			return OVERLAP_END;
		else if (constraint.equals("overlap_before"))
			return OVERLAP_BEFORE;
		else if (constraint.equals("overlap_after"))
			return OVERLAP_AFTER;
		else if (constraint.equals("at_pointer"))
			return AT_POINTER;
		else if (constraint.equals("after_pointer"))
			return AFTER_POINTER;
		else if (constraint.length() > 0)
			throw new UiException("Unknown constraint: " + constraint);
		return 0;
	}

	/**
	 * Returns the constraint flags, i.e., a combination of
	 * {@link #NO_POSITIVE}, {@link #NO_NEGATIVE}, {@link #STRICT} and others.
	 * For a constraint created from a string, it returns 0 until the string
	 * is parsed by the first {@link #validate}.
	 *
	 * @return the flags
	 * @since 3.0.2
	 */
	public int getFlags() {
		return _flags;
	}

	/** Returns the custom error message to show instead of the default one,
	 * or null if none is specified.
	 * For a constraint created from a string, it returns null until the string
	 * is parsed by the first {@link #validate}.
	 *
	 * @param comp the component being validated; not used by this class
	 * @return the custom error message, or null
	 */
	public String getErrorMessage(Component comp) {
		return _errmsg;
	}

	/** Validates the value against the flags and the regular expression.
	 * It parses the constraint string first if not parsed yet.
	 * <ul>
	 * <li>null: fails if {@link #NO_EMPTY} is set.</li>
	 * <li>A {@link Number}: checked against {@link #NO_POSITIVE},
	 * {@link #NO_NEGATIVE} and {@link #NO_ZERO}.</li>
	 * <li>A {@link String}: checked against {@link #NO_EMPTY}, the regular
	 * expression and, for a {@link Combobox}, {@link #STRICT}.</li>
	 * <li>A {@link Date}: its date part is checked against {@link #NO_FUTURE},
	 * {@link #NO_PAST} and {@link #NO_TODAY}.</li>
	 * </ul>
	 * Other types pass.
	 *
	 * @throws WrongValueException if the value is not acceptable; it carries
	 * the custom error message if any, or else a localized default message
	 * @throws UiException if the constraint string has an unknown item
	 */
	public void validate(Component comp, Object value) throws WrongValueException {
		if (!_finishParseCst) {
			if (_raw != null) parseCst(_raw);
			_finishParseCst = true;
		}
		if (value == null) {
			if ((_flags & NO_EMPTY) != 0)
				throw wrongValue(comp, MZul.EMPTY_NOT_ALLOWED);
		} else if (value instanceof Number) {
			if ((_flags & (NO_POSITIVE | NO_NEGATIVE | NO_ZERO)) == 0)
				return;

			final int cmp = compareTo((Comparable) value, Classes.coerce(value.getClass(), null, false)); //compare to zero
			if (cmp > 0) {
				if ((_flags & NO_POSITIVE) != 0)
					throw wrongValue(comp, getMessageForNumberDenied());
			} else if (cmp == 0) {
				if ((_flags & NO_ZERO) != 0)
					throw wrongValue(comp, getMessageForNumberDenied());
			} else {
				if ((_flags & NO_NEGATIVE) != 0)
					throw wrongValue(comp, getMessageForNumberDenied());
			}
		} else if (value instanceof String) {
			final String s = (String) value;
			if ((_flags & NO_EMPTY) != 0 && s.length() == 0)
				throw wrongValue(comp, MZul.EMPTY_NOT_ALLOWED);
			if (_regex != null && !_regex.matcher(s).matches())
				throw wrongValue(comp, MZul.ILLEGAL_VALUE);
			if ((_flags & STRICT) != 0) {
				if (s.length() > 0 && comp instanceof Combobox) {
					for (Iterator it = ((Combobox) comp).getItems().iterator(); it.hasNext();) {
						final Comboitem ci = (Comboitem) it.next();
						if (!ci.isDisabled() && ci.isVisible() && s.equalsIgnoreCase(ci.getLabel()))
							return;
					}
					throw wrongValue(comp, MZul.VALUE_NOT_MATCHED);
				}
			}
		} else if (value instanceof Date) {
			if ((_flags & (NO_FUTURE | NO_PAST | NO_TODAY)) == 0)
				return;
			final Date date = Dates.beginOfDate((Date) value, null);
			final int cmp = date.compareTo(Dates.today());
			if (cmp > 0) {
				if ((_flags & NO_FUTURE) != 0)
					throw wrongValue(comp, getMessageForDateDenied());
			} else if (cmp == 0) {
				if ((_flags & NO_TODAY) != 0)
					throw wrongValue(comp, getMessageForDateDenied());
			} else {
				if ((_flags & NO_PAST) != 0)
					throw wrongValue(comp, getMessageForDateDenied());
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static int compareTo(Comparable v1, Object v2) {
		return v1.compareTo(v2);
	}

	private WrongValueException wrongValue(Component comp, int errcode) {
		return _errmsg != null ? new WrongValueException(comp, _errmsg) : new WrongValueException(comp, errcode);
	}

	private int getMessageForNumberDenied() {
		switch (_flags & (NO_POSITIVE | NO_NEGATIVE | NO_ZERO)) {
		case (NO_POSITIVE | NO_ZERO):
			return MZul.NO_POSITIVE_ZERO;
		case (NO_POSITIVE):
			return MZul.NO_POSITIVE;
		case (NO_NEGATIVE | NO_ZERO):
			return MZul.NO_NEGATIVE_ZERO;
		case (NO_NEGATIVE):
			return MZul.NO_NEGATIVE;
		case (NO_ZERO):
			return MZul.NO_ZERO;
		case (NO_POSITIVE | NO_NEGATIVE | NO_ZERO):
			return MZul.NO_POSITIVE_NEGATIVE_ZERO;
		case (NO_POSITIVE | NO_NEGATIVE):
			return MZul.NO_POSITIVE_NEGATIVE;
		}
		throw new InternalError();
	}

	private int getMessageForDateDenied() {
		switch (_flags & (NO_FUTURE | NO_PAST | NO_TODAY)) {
		case (NO_FUTURE | NO_TODAY):
			return MZul.NO_FUTURE_TODAY;
		case (NO_FUTURE):
			return MZul.NO_FUTURE;
		case (NO_PAST | NO_TODAY):
			return MZul.NO_PAST_TODAY;
		case (NO_PAST):
			return MZul.NO_PAST;
		case (NO_TODAY):
			return MZul.NO_TODAY;
		case (NO_FUTURE | NO_PAST | NO_TODAY):
			return MZul.NO_FUTURE_PAST_TODAY;
		case (NO_FUTURE | NO_PAST):
			return MZul.NO_FUTURE_PAST;
		}
		throw new InternalError();
	}

	/** Returns the client constraint. For a constraint created from a string, it
	 * is the string, quoted, so the client widget parses the same string;
	 * otherwise it is a {@code new zul.inp.SimpleConstraint(...)} expression
	 * carrying the flags, the pattern and the error message.
	 */
	public String getClientConstraint() {
		if (_raw != null)
			return '\'' + Encode.forJavaScript(_raw) + '\'';

		final StringBuffer sb = new StringBuffer("new zul.inp.SimpleConstraint(");
		if (_flags != 0 || _regex != null || _errmsg != null) {
			sb.append(_flags);
			if (_regex != null || _errmsg != null) {
				sb.append(',');
				if (_regex != null) {
					sb.append('\'');
					sb.append(Encode.forJavaScript(_regex.pattern()));
					sb.append('\'');
				} else
					sb.append("null");
				if (_errmsg != null) {
					sb.append(",'");
					sb.append(Encode.forJavaScript(_errmsg));
					sb.append('\'');
				}
			}
		}
		return sb.append(')').toString();
	}

	/** Returns null: the client constraint needs only the {@code zul.inp}
	 * package, which every input widget loads.
	 */
	public String getClientPackages() {
		return null;
	}

	/**
	 * Returns the constraint string this constraint was created from, or null
	 * if it was created from flags or a pattern.
	 * @return the constraint string, or null
	 * @since 10.0.0
	 */
	public String getRawValue() {
		return _raw;
	}
}
