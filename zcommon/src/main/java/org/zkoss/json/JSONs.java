/* JSONs.java

	Purpose:
		
	Description:
		
	History:
		Wed Oct 27 09:26:49 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.json;

import java.util.Locale;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.TimeZone;

import org.zkoss.util.TimeZones;

/**
 * Utilities to JSON-ize objects that JSON is not aware, such as Date.
 * <p>Notice that implementing {@link JSONAware} is another way to make
 * an object able to JSON-ized.
 * @author tomyeh
 * @since 5.0.5
 */
public class JSONs {
	/** Marshalls a Date object to a string, such that it can be add
	 * to {@link JSONArray} or {@link JSONObject} (a.k.a., JSON-ize).
	 * <p>It is used with {@link #j2d}. {@link #d2j} is used to JSON-ize a Date
	 * object, while {@link #j2d} is to unmarshall it back to a Date object.
	 * <p>The string is in the form of <code>yyyy.M.d.H.m.s.S</code>
	 * (year, month, day, hour, minute, second and millisecond, without
	 * padding zeros), in the UTC time zone and Locale-independent.
	 * Notice that it doesn't depend on {@link TimeZones#getCurrent}.
	 * The client unmarshalls it with <code>jq.j2d</code>
	 * and marshalls a date back with <code>jq.d2j</code> in the same form.
	 *
	 * @param d the date to marshall; cannot be null
	 * @return the string that represents the date
	 */
	public static final String d2j(Date d) {
		return getDateFormat().format(d);
	}
	/**
	 * Unmarshalls a string to a date.
	 * It is used with {@link #d2j}. {@link #d2j} is used to JSON-ize a Date
	 * object, while {@link #j2d} is to unmarshall it back to a Date object.
	 * <p>The string is in the same form as {@link #d2j}, i.e., in the UTC
	 * time zone and Locale-independent.
	 *
	 * @param s the string that is marshalled by {@link #d2j} or the client
	 * @return the date
	 * @exception ParseException if the string is not in the expected form
	 */
	public static final Date j2d(String s)
	throws ParseException {
		return getDateFormat().parse(s);
	}
	private static final SimpleDateFormat getDateFormat() {
		SimpleDateFormat df = new SimpleDateFormat("yyyy.M.d.H.m.s.S", Locale.US);
		df.setTimeZone(TimeZone.getTimeZone("UTC"));
		return df;
	}
}
