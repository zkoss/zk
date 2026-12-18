/* Strings.java


	Purpose: String utilities and constants
	Description:
	History:
	 2001/4/17, Tom M. Yeh: Created.


Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.lang;

import java.io.UnsupportedEncodingException;

import de.thetaphi.forbiddenapis.SuppressForbidden;
import org.owasp.encoder.Encode;

import org.zkoss.mesg.MCommon;
import org.zkoss.util.IllegalSyntaxException;

/**
 * String utilities and constants
 *
 * @author tomyeh
 */
public class Strings {
	/** The empty string. */
	public static final String EMPTY = "";
	/**
	 * Returns true if the string is null or empty.
	 * @param s the string to test
	 * @return true if s is null or empty
	 */
	public static final boolean isEmpty(String s) {
		return s == null || s.length() == 0;
	}
	/**
	 * Returns true if the string is null or empty or pure blank.
	 * @param s the string to test
	 * @return true if s is null, empty or has nothing but whitespaces
	 */
	public static final boolean isBlank(String s) {
		return s == null || s.trim().length() == 0;
	}
	/** Trims the string buffer by removing the leading and trailing
	 * whitespaces.
	 * Note: unlike String.trim(), you can specify the index of
	 * the first character to start trimming.
	 *
	 * <p>Like String.trim(), a whitespace is a character that has
	 * a code not great than <code>'&#92;u0020'</code> (the space character)
	 *
	 * @param buf the string buffer to trim the leading and trailing.
	 * @param index the index of the first character to trim
	 * (i.e., consider as the leading character).
	 * If 0, it starts from the beginning.
	 * @return the same string buffer
	 * @since 3.0.4
	 */
	public static final StringBuffer trim(StringBuffer buf,
	final int index) {
		for (int j = index, len = buf.length();; ++j) {
			if (j >= len) {
				buf.delete(index, len);
				break;
			}

			char cc = buf.charAt(j);
			if (cc > ' ') { //same as String.trim()
				buf.delete(index, j);

				for (len = j = buf.length(); --j >= index;) {
					cc = buf.charAt(j);
					if (cc > ' ') { //same as String.trim()
						buf.delete(j + 1, len);
						break;
					}
				}
				break;
			}
		}
		return buf;
	}
	/** Returns an encoded string buffer, faster and shorter than
	 * Integer.toHexString. It uses numbers and lower-case letters only.
	 * Thus it is a valid variable name if prefix with an alphabet.
	 * At least one character is generated.
	 *
	 * <p>It works even in system that is case-insensitive, such as IE.
	 *
	 * <p>It is useful to generate a string to represent a number.
	 *
	 * <p>The number is in base 32 (0-9 and a-v), with the least significant
	 * digit first. A negative number is prefixed with 'z'.
	 *
	 * @param sb the string buffer to append the encoded number to
	 * @param val the number to encode
	 * @return sb
	 */
	public static final StringBuffer encode(StringBuffer sb, int val) {
		if (val < 0) {
			sb.append('z');
			val = -val;
		}

		do {
			int v = val & 31;
			if (v < 10) {
				sb.append((char)('0' + v));
			} else {
				sb.append((char)(v + ((int)'a' - 10)));
			}
		} while ((val >>>= 5) != 0);
		return sb;
	}
	/** Returns an encoded string buffer, faster and shorter than
	 * Long.toHexString. It uses numbers and lower-case letters only.
	 * Thus it is a valid variable name if prefix with an alphabet.
	 * At least one character is generated.
	 *
	 * <p>It works even in system that is case-insensitive, such as IE.
	 *
	 * <p>It is useful to generate a string to represent a number.
	 *
	 * <p>The number is in base 32 (0-9 and a-v), with the least significant
	 * digit first. A negative number is prefixed with 'z'.
	 *
	 * @param sb the string buffer to append the encoded number to
	 * @param val the number to encode
	 * @return sb
	 */
	public static final StringBuffer encode(StringBuffer sb, long val) {
		if (val < 0) {
			sb.append('z');
			val = -val;
		}

		do {
			int v = ((int)val) & 31;
			if (v < 10) {
				sb.append((char)('0' + v));
			} else {
				sb.append((char)(v + ((int)'a' - 10)));
			}
		} while ((val >>>= 5) != 0);
		return sb;
	}
	/** Returns an encoded string, faster and shorter than
	 * Long.toHexString. Refer to {@link #encode(StringBuffer, int)}
	 * for the format.
	 * @param val the number to encode
	 * @return the encoded string
	 */
	public static final String encode(int val) {
		return encode(new StringBuffer(12), val).toString();
	}
	/** Returns an encoded string, faster and shorter than
	 * Long.toHexString. Refer to {@link #encode(StringBuffer, long)}
	 * for the format.
	 * @param val the number to encode
	 * @return the encoded string
	 */
	public static final String encode(long val) {
		return encode(new StringBuffer(20), val).toString();
	}

	/** Returns the index of the give character in the given string buffer,
	 * or -1 if not found.
	 * It is equivalent to <code>sb.indexOf(""+cc, j);</code>, but faster.
	 * @param sb the string buffer to search
	 * @param cc the character to search for
	 * @param j the index to start the search from
	 * @return the index of the first occurrence, or -1 if not found
	 * @since 5.0.3
	 */
	public static final int indexOf(StringBuffer sb, char cc, int j) {
		for (int len = sb.length(); j < len; ++j)
			if (sb.charAt(j) == cc)
				return j;
		return -1;
	}
	/** Returns the last index of the give character in the given string buffer,
	 * or -1 if not found.
	 * It is equivalent to <code>sb.lastIndexOf(""+cc, j);</code>, but faster.
	 * @param sb the string buffer to search
	 * @param cc the character to search for
	 * @param j the index to start the backward search from
	 * @return the index of the last occurrence, or -1 if not found
	 * @since 5.0.3
	 */
	public static final int lastIndexOf(StringBuffer sb, char cc, int j) {
		if (j >= sb.length())
			j = sb.length() - 1;
		for (; j >= 0; --j)
			if (sb.charAt(j) == cc)
				return j;
		return -1;
	}

	/**
	 * Returns the index that is one of delimiters, or the length if none
	 * of delimiter is found.
	 *
	 * <p>Unlike String.indexOf(String, int), this method returns the first
	 * occurrence of <i>any</i> character in the delimiters.
	 *
	 * <p>This method is optimized to use String.indexOf(char, int)
	 * if it found the length of delimiter is 1.
	 *
	 * @param src the source string to search
	 * @param from the index to start the search from
	 * @param delimiters the set of characters to search for
	 *
	 * @return the index that is one of delimiters.
	 * If return &gt;= src.length(), it means no such delimiters
	 * @see #lastAnyOf
	 */
	public static final int anyOf(String src, String delimiters, int from) {
		switch (delimiters.length()) {
		case 0:
			return src.length();
		case 1:
			final int j = src.indexOf(delimiters.charAt(0), from);
			return j >= 0 ? j: src.length();
		}

		for (int len = src.length();
		from < len && delimiters.indexOf(src.charAt(from)) < 0; ++from)
			;
		return from;
	}
	/**
	 * The backward version of {@link #anyOf}.
	 *
	 * <p>This method is optimized to use String.indexOf(char, int)
	 * if it found the length of delimiter is 1.
	 *
	 * @param src the source string to search
	 * @param delimiters the set of characters to search for
	 * @param from the index to start the backward search from
	 * @return the previous index that is one of delimiter.
	 * If it is negative, it means no delimiter in front of
	 * <code>from</code>
	 * @see #anyOf
	 */
	public static final int lastAnyOf(String src, String delimiters, int from) {
		switch (delimiters.length()) {
		case 0:
			return -1;
		case 1:
			return src.lastIndexOf(delimiters.charAt(0), from);
		}

		int len = src.length();
		if (from >= len)
			from = len - 1;
		for (; from >= 0 && delimiters.indexOf(src.charAt(from)) < 0; --from)
			;
		return from;
	}
	/**
	 * Returns the next index after skipping whitespaces.
	 * @param src the character sequence
	 * @param from the index to start skipping from
	 * @return the index of the first non-whitespace character, or the length of
	 * src if there is none
	 */
	public static final int skipWhitespaces(CharSequence src, int from) {
		for (final int len = src.length();
		from < len && Character.isWhitespace(src.charAt(from)); ++from)
			;
		return from;
	}
	/**
	 * The backward version of {@link #skipWhitespaces}.
	 *
	 * @param src the character sequence
	 * @param from the index to start skipping backward from
	 * @return the next index that is not a whitespace.
	 * If it is negative, it means no whitespace in front of it.
	 */
	public static final int skipWhitespacesBackward(CharSequence src, int from) {
		final int len = src.length();
		if (from >= len)
			from = len - 1;
		for (; from >= 0 && Character.isWhitespace(src.charAt(from)); --from)
			;
		return from;
	}
	/** Returns the next whitespace.
	 * @param src the character sequence
	 * @param from the index to start searching from
	 * @return the index of the first whitespace, or the length of src if there
	 * is none
	 */
	public static final int nextWhitespace(CharSequence src, int from) {
		for (final int len = src.length();
		from < len && !Character.isWhitespace(src.charAt(from)); ++from)
			;
		return from;
	}

	/** Escapes (a.k.a, quote) the special characters with backslash.
	 * It prefix a backslash to any characters specified in the specials
	 * argument.
	 *
	 * <p>Note: specials usually contains '\\'.
	 *
	 * <p>For example, {@link org.zkoss.util.Maps#parse} will un-quote
	 * backspace. Thus, if you want to preserve backslash, you have
	 * invoke escape(s, "\\") before calling Maps.parse().
	 *
	 * @param src the string to process. If null, null is returned.
	 * @param specials a string of characters that shall be escaped/quoted
	 * To escape a string in JavaScript code snippet, you can use {@link Encode#forJavaScript(String)}.
	 * @return the escaped string
	 * @see #unescape
	 */
	public static final String escape(String src, String specials) {
		if (src == null) return null;
		final char[] chars = src.toCharArray();
		StringBuilder sb = new StringBuilder(src.length());

		int k = 0;
		for (char c : chars) {
			if (specials.indexOf(c) >= 0) {
				char escaped = escapeSpecial(src, c, k, specials);
				if (escaped != (char) 0) {
					sb.append('\\').append(escaped);
				} else {
					sb.append(c);
				}
			} else {
				sb.append(c);
			}
			k++;
		}

		return sb.toString();
	}

	private static char escapeSpecial(CharSequence src,
	char cc, int k, String specials) {
		switch (cc) {
		case '\n': return 'n';
		case '\t': return 't';
		case '\r': return 'r';
		case '\f': return 'f';
		}
		return cc;
	}

	/** Un-escape the quoted string.
	 * It removes each backslash and keeps the character after it, except that
	 * \n, \t, \r and \f are converted to the corresponding control character.
	 * A trailing backslash is not allowed and currently causes
	 * StringIndexOutOfBoundsException.
	 * @param s the string to un-escape. If null, null is returned.
	 * @return the un-escaped string
	 * @see #escape
	 */
	public static final String unescape(String s) {
		if (s == null)
			return null;
		StringBuilder sb = null;
		int j = 0;
		for (int k; (k = s.indexOf('\\', j)) >= 0;) {
			if (sb == null)
				sb = new StringBuilder(s.length());

			char cc = s.charAt(k + 1);
			switch (cc) {
			case 'n': cc = '\n'; break;
			case 't': cc = '\t'; break;
			case 'r': cc = '\r'; break;
			case 'f': cc = '\f'; break;
			}
			sb.append(s.substring(j, k)).append(cc);
			j = k + 2;
		}
		if (sb == null)
			return s;
		return sb.append(s.substring(j)).toString();
	}

	/**
	 * Returns the substring from the <code>from</code> index up to the
	 * <code>until</code> character or end-of-string.
	 * Unlike String.subsring, it converts \f, \n, \t and \r. It doesn't
	 * handle u and x yet.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param until the character to stop at
	 * @return the result (never null). Result.next is the position of
	 * the <code>until</code> character if found, or
	 * the length of src if no such character.
	 */
	public static final Result substring(String src, int from, char until) {
		return substring(src, from, until, true);
	}
	/**
	 * Returns the substring from the <code>from</code> index up to the
	 * <code>until</code> character or end-of-string.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param until the character to stop at
	 * @param escBackslash whether to treat '\\' specially (as escape char)
	 * It doesn't handle u and x yet.
	 * @return the result (never null). Result.next is the position of
	 * the <code>until</code> character if found, or
	 * the length of src if no such character.
	 * You can tell which case it is by examining {@link Result#separator}.
	 */
	public static final
	Result substring(String src, int from, char until, boolean escBackslash) {
		final int len = src.length();
		final StringBuilder sb = new StringBuilder(len);
		for (boolean quoted = false; from < len; ++from) {
			char cc = src.charAt(from);
			if (quoted) {
				quoted = false;
				switch (cc) {
				case 'f': cc = '\f'; break;
				case 'n': cc = '\n'; break;
				case 'r': cc = '\r'; break;
				case 't': cc = '\t'; break;
				}
			} else if (cc == until) {
				break;
			} else if (escBackslash && cc == '\\') {
				quoted = true;
				continue;
			}
			sb.append(cc);
		}
		return new Result(from, sb.toString(), from < len ? until: (char)0);
	}

	/** Returns the next token with unescape.
	 * <ul>
	 * <li>It trims whitespaces before and after the token.</li>
	 * <li>It handles both '\'' and '"'. All characters between them are
	 * considered as a token.</li>
	 * <li>If nothing found before end-of-string, null is returned</li>
	 * </ul>
	 *
	 * If a separator is found, it is returned in
	 * {@link Strings.Result#separator}. For a quoted token, it is the quotation
	 * character instead.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param separators the characters that separate tokens; a space matches
	 * any whitespace
	 * @return the token, or null if nothing is found before end-of-string
	 * @exception IllegalSyntaxException if the quoted string is unclosed.
	 */
	public static final
	Result nextToken(String src, int from, char[] separators)
	throws IllegalSyntaxException {
		return nextToken(src, from, separators, true, true, false);
	}
	/** Returns the next token with additional options.
	 * It is the same as nextToken(src, from, separators, escBackslash, quotAsToken, false);
	 * Refer to {@link #nextToken(String, int, char[], boolean, boolean, boolean)}
	 * for more information.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param separators the characters that separate tokens
	 * @param escBackslash whether to treat '\\' specially (as escape char)
	 * @param quotAsToken whether to treat characters inside '\'' or '"'
	 * as a token
	 * @return the token, or null if nothing is found before end-of-string
	 * @exception IllegalSyntaxException if the quoted string is unclosed.
	 * @see #nextToken(String, int, char[], boolean, boolean, boolean)
	 */
	public static final Result nextToken(String src, int from,
	char[] separators, boolean escBackslash, boolean quotAsToken)
	throws IllegalSyntaxException {
		return nextToken(src, from, separators, escBackslash, quotAsToken, false);
	}
	/** Returns the next token with additional options.
	 *
	 * <ul>
	 * <li>It trims whitespaces before and after the token.</li>
	 * <li>If quotAsToken is true, all characters between quotations
	 * ('\'' or '"') are considered as a token.</li>
	 * <li>If parenthesis is true, the separators and quotes inside
	 * a pair of parenthesis won't be treated specially.
	 * It is useful if EL expressions might be contained.</li>
	 * <li>Consider '\\' as the escape char if escBackslash is true.</li>
	 * <li>If nothing found before end-of-string, null is returned</li>
	 * </ul>
	 *
	 * If a separator is found, it is returned in
	 * {@link Strings.Result#separator}. For a quoted token, it is the quotation
	 * character instead.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param separators the characters that separate tokens; a space matches
	 * any whitespace
	 * @param escBackslash whether to treat '\\' specially (as escape char)
	 * It doesn't handle u and x yet.
	 * @param quotAsToken whether to treat characters inside '\'' or '"'
	 * as a token. Note: the quotes are excluded from the token.
	 * @param parenthesis whether to ignore separators and quotes inside
	 * a pair of parentheses. Recognized parentheses include
	 * {}, [] or ().
	 * @return the token, or null if nothing is found before end-of-string
	 * @exception IllegalSyntaxException if the quoted string is unclosed.
	 * @since 3.0.6
	 */
	public static final Result nextToken(String src, int from,
	char[] separators, boolean escBackslash, boolean quotAsToken,
	boolean parenthesis)
	throws IllegalSyntaxException {
		final int len = src.length();
		from = skipWhitespaces(src, from);
		if (from >= len)
			return null;

		//1. handle quoted
		final char cc = src.charAt(from);
		if (quotAsToken && (cc == '\'' || cc == '"')) {
			final Result res = substring(src, from + 1, cc, escBackslash);
			if (res.separator != cc)
				throw new IllegalSyntaxException(MCommon.QUOTE_UNMATCHED, src);

			res.next = skipWhitespaces(src, res.next + 1);
			if (res.next < len && isSeparator(src.charAt(res.next), separators))
				++res.next;
			return res;
		}

		//2. handle not-quoted
		final int j = nextSeparator(src, from, separators,
			escBackslash, false, quotAsToken, parenthesis);
		int next = j;
		if (j < len) {
			if (quotAsToken) {
				final char c = src.charAt(j);
				if (c != '\'' && c != '"')
					++next;
			} else {
				++next;
			}
		}

		if (j == from) //nothing but separator
			return new Result(next, "", src.charAt(j));

		int k = 1 + skipWhitespacesBackward(src, j - 1);
		return new Result(next,
			k > from ? escBackslash ?
				unescape(src.substring(from, k)) : src.substring(from, k): "",
			j < len ? src.charAt(j): (char)0);
			//if the token is nothing but spaces, k < from
	}

	/** Returns the next separator index in the src string.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param separators the characters that separate tokens; a space matches
	 * any whitespace
	 * @param escBackslash whether to treat '\\' specially (as escape char)
	 * @param escQuot whether to escape characters inside quotations
	 * ('\'' or '"'). In other words, ignore separators inside quotations
	 * @param quotAsSeparator whether to consider quotations as one of
	 * the separators
	 * @return the index of the separator, or the length of src if not found
	 * @since 2.4.0
	 */
	public static int nextSeparator(String src, int from, char[] separators,
	boolean escBackslash, boolean escQuot, boolean quotAsSeparator) {
		return nextSeparator(src, from, separators, escBackslash, escQuot,
			quotAsSeparator, false);
	}
	/** Returns the next separator index in the src string.
	 *
	 * @param src the source string
	 * @param from the index to start from
	 * @param separators the characters that separate tokens; a space matches
	 * any whitespace
	 * @param escBackslash whether to treat '\\' specially (as escape char)
	 * @param escQuot whether to escape characters inside quotations
	 * ('\'' or '"'). In other words, it specifies whether to ignore
	 * separators inside quotations
	 * @param quotAsSeparator whether to consider quotations as one of
	 * the separators.
	 * If escQuot is true, quotAsSeparator is ignored.
	 * @param parenthesis whether to ignore separators and quotes in side
	 * a pair of parentheses. Recognized parentheses include
	 * {}, [] or ().
	 * @return the index of the separator, or the length of src if not found
	 * @since 3.0.6
	 */
	public static int nextSeparator(String src, int from, char[] separators,
	boolean escBackslash, boolean escQuot, boolean quotAsSeparator,
	boolean parenthesis) {
		boolean esc = false;
		char quot = (char)0, endparen;
		for (final int len = src.length(); from < len; ++from) {
			if (esc) {
				esc = false;
				continue;
			}

			final char cc = src.charAt(from);
			if (escBackslash && cc == '\\') {
				esc = true;
			} else if (quot != (char)0) {
				if (cc == quot)
					quot = (char)0;
			} else if (escQuot && (cc == '\'' || cc == '"')) {
				quot = cc;
			} else if ((quotAsSeparator && (cc == '\'' || cc == '"'))
			|| isSeparator(cc, separators)) {
				break;
			} else if (parenthesis
			&& (endparen = getEndingParenthesis(cc)) != (char)0) {
				from = skipParenthesis(src, from, cc, endparen);
				if (from >= len) break; //don't increase
			}
		}
		return from;
	}

	/**
	 * Joins the elements of the array into a single String separated by a comma.
	 * @param <T> the type of the elements
	 * @param array the array to join
	 * @return the joined string, or null if array is null
	 * @since 8.0.0
	 */
	public static final <T> String join(T[] array) {
		return join(array, ',');
	}
	/**
	 * Joins the elements of the array into a single String separated by the given separator.
	 * @param <T> the type of the elements
	 * @param array the array to join
	 * @param separator the separator between elements
	 * @return the joined string, or null if array is null
	 * @since 8.0.0
	 */
	public static final <T> String join(T[] array, char separator) {
		if (array == null) return null;
		return join(array, separator, 0, array.length);
	}
	/**
	 * Joins the elements of the array into a single String separated by the given separator
	 * from the startIndex to the endIndex.
	 * @param <T> the type of the elements
	 * @param array the array to join
	 * @param separator the separator between elements
	 * @param startIndex the index of the first element to join
	 * @param endIndex the index after the last element to join
	 * @return the joined string, an empty string if endIndex is not greater than
	 * startIndex, or null if array is null
	 * @since 8.0.0
	 */
	public static final <T> String join(T[] array, char separator,
			int startIndex, int endIndex) {
		if (array == null)
			return null;
		final int items = endIndex - startIndex;
		if (items <= 0)
			return EMPTY;
		final StringBuilder buf = new StringBuilder(items * 16);
		for (int i = startIndex; i < endIndex; i++) {
			if (i > startIndex) {
				buf.append(separator);
			}
			buf.append(array[i]);
		}
		return buf.toString();
	}

	/**
	 * Converts the given byte[] to UTF-8 string, if possible. Or return with the default charset.
	 * <p>This is a method helper for JDK 5</p>
	 * @param data the bytes to convert
	 * @return the string
	 * @since 8.0.2
	 */
	@SuppressForbidden
	public static final String toString(byte[] data) {
		try {
			return new String(data, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			return new String(data);
		}
	}

	/**
	 * Returns the passed value, or the default value if it is empty.
	 * @param value the value
	 * @param defaultValue the default value
	 * @return {@code value} if not empty. {@code defaultValue} if empty.
	 * @since 9.5.0
	 */
	public static final String defaultIfEmpty(String value, String defaultValue) {
		return isEmpty(value) ? defaultValue : value;
	}

	/** Returns the ending parenthesis (such as }),
	 * or (char)0 if cc is not the beginning parenthesis (such as {).
	 */
	private static final char getEndingParenthesis(char cc) {
		return cc == '{' ? '}': cc == '(' ? ')': cc == '[' ? ']': (char)0;
	}
	/** Skip the string enclosed by a pair of parenthesis and
	 * return index after the ending parenthesis.
	 * @param j the index of the starting parenthesis
	 */
	private static int skipParenthesis(String src, int j, char beg, char end) {
		for (int len = src.length(), depth = 0; ++j < len;) {
			final char cc = src.charAt(j);
			if (cc == '\\') ++j;
			else if (cc == beg) ++depth;
			else if (cc == end && --depth < 0)
				break;
		}
		return j;
	}
	private static final boolean isSeparator(char cc, char[] separators) {
		for (int j = 0; j < separators.length; ++j) {
			if (cc == separators[j]
			|| (separators[j] == ' ' && Character.isWhitespace(cc)))
				return true;
		}
		return false;
	}

	/** The result of {@link #substring}.
	 */
	public static class Result {
		/** The next index. */
		public int next;
		/** The converted string. */
		public String token;
		/** The separator found. If no separator but end-of-line found,
		 * ((char)0) is returned.
		 */
		public char separator;

		/** Constructs a result.
		 * @param next the next index
		 * @param token the converted string
		 * @param separator the separator found, or (char)0 if none
		 */
		protected Result(int next, String token, char separator) {
			this.next = next;
			this.token = token;
			this.separator = separator;
		}
		/** Constructs a result without a token, i.e., token is null.
		 * @param next the next index
		 * @param separator the separator found, or (char)0 if none
		 */
		protected Result(int next, char separator) {
			this.next = next;
			this.separator = separator;
		}
		public String toString() {
			return "[next="+next+", token="+token+" separator="+separator+']';
		}
	}
}
