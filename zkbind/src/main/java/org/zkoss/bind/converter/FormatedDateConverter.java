/* FormatedDateConverter.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 11:22:20 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.sys.Binding;
import org.zkoss.util.Locales;
import org.zkoss.util.TimeZones;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;

/**
 * The built-in converter, named {@code 'formattedDate'} (or the older {@code 'formatedDate'}),
 * that converts between a {@link Date} property and its text in the pattern given by the
 * {@code format} converter argument, a {@link SimpleDateFormat} pattern. It uses the current
 * locale and time zone, {@link Locales#getCurrent()} and {@link TimeZones#getCurrent()}.
 * <p>For example:
 * <pre>{@code
 * <label value="@load(vm.creationDate) @converter('formattedDate', format='yyyy/MM/dd')"/>
 * }</pre>
 * @author henrichen
 * @since 6.0.0
 */
public class FormatedDateConverter implements Converter, Serializable {

	private static final long serialVersionUID = 1463169907348730644L;

	/**
	 * Formats a {@link Date} into text.
	 * @param val the date, or {@code null}
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code format}
	 * converter argument
	 * @return the formatted text, or {@code null} if {@code val} is {@code null}
	 * @throws NullPointerException if the {@code format} argument is missing
	 */
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		//user sets format in annotation of binding or args when calling binder.addPropertyBinding()  
		final String format = (String) ctx.getConverterArg("format");
		if (format == null)
			throw new NullPointerException("format attribute not found");
		final Date date = (Date) val;
		return date == null ? null : getLocalizedSimpleDateFormat(format).format(date);
	}

	/**
	 * Parses text into a {@link Date}.
	 * @param val the text, or {@code null}
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code format}
	 * converter argument
	 * @return the parsed date, or {@code null} if {@code val} is {@code null}
	 * @throws NullPointerException if the {@code format} argument is missing
	 * @throws org.zkoss.zk.ui.UiException if the text cannot be parsed
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		final String format = (String) ctx.getConverterArg("format");
		if (format == null)
			throw new NullPointerException("format attribute not found");
		final String date = (String) val;
		try {
			return date == null ? null : getLocalizedSimpleDateFormat(format).parse(date);
		} catch (ParseException e) {
			throw UiException.Aide.wrap(e);
		}
	}

	private static SimpleDateFormat getLocalizedSimpleDateFormat(String formatPtn) {
		SimpleDateFormat sdf = new SimpleDateFormat(formatPtn, Locales.getCurrent());
		sdf.setTimeZone(TimeZones.getCurrent());
		return sdf;
	}
}
