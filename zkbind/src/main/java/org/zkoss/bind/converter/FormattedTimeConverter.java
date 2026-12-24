/* FormattedTimeConverter.java

	Purpose:
		
	Description:
		
	History:
		Mar 20, 2015 12:30:00 PM, Created by jameschu

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import de.thetaphi.forbiddenapis.SuppressForbidden;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.sys.Binding;
import org.zkoss.bind.sys.PropertyBinding;
import org.zkoss.util.Locales;
import org.zkoss.util.TimeZones;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;

/**
 * The built-in converter, named {@code 'formattedTime'}, that converts between the time of
 * day of a {@link Date} property and its text in the pattern given by the {@code format}
 * converter argument, a {@link SimpleDateFormat} pattern. It uses the current locale and
 * time zone, {@link Locales#getCurrent()} and {@link TimeZones#getCurrent()}. On save, it
 * keeps the date of the current property value and replaces only its time of day.
 * <p>For example:
 * <pre>{@code
 * <textbox value="@bind(vm.time) @converter('formattedTime', format='HH:mm:ss')"/>
 * }</pre>
 * @author JamesChu
 * @since 8.0.0
 */
public class FormattedTimeConverter implements Converter, Serializable {

	private static final long serialVersionUID = 3505731684878632094L;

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
	 * Parses text into a time of day. For a property binding, the result is the current
	 * property value (a {@link Date} or a {@code Long} of milliseconds; today if it is
	 * neither) with its time of day replaced by the parsed one.
	 * @param val the text, or {@code null}
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code format}
	 * converter argument
	 * @return the resulting date, or {@code null} if {@code val} is {@code null}
	 * @throws NullPointerException if the {@code format} argument is missing
	 * @throws org.zkoss.zk.ui.UiException if the text cannot be parsed
	 */
	@SuppressForbidden
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		final String format = (String) ctx.getConverterArg("format");
		if (format == null)
			throw new NullPointerException("format attribute not found");
		final String dateStr = (String) val;

		try {
			Date newDate = dateStr == null ? null : getLocalizedSimpleDateFormat(format).parse(dateStr);
			if (newDate != null) {
				Calendar cal = Calendar.getInstance();
				cal.setTimeZone(TimeZones.getCurrent());
				cal.setTime(newDate);

				Binding b = ctx.getBinding();
				if (b instanceof PropertyBinding) {
					int h = cal.get(Calendar.HOUR_OF_DAY), m = cal.get(Calendar.MINUTE), s = cal.get(Calendar.SECOND),
							ms = cal.get(Calendar.MILLISECOND);

					Object value = ctx.getBinder().getEvaluatorX().getValue(ctx, comp,
							((PropertyBinding) b).getProperty());
					Date oldDate = new Date();
					if (value instanceof Date)
						oldDate = (Date) value;
					else if (value instanceof Long) {
						cal.setTimeInMillis((Long) value);
						oldDate = cal.getTime();
					}
					cal.setTime(oldDate);
					cal.set(Calendar.HOUR_OF_DAY, h);
					cal.set(Calendar.MINUTE, m);
					cal.set(Calendar.SECOND, s);
					cal.set(Calendar.MILLISECOND, ms);
					newDate = cal.getTime();
				}
			}
			return newDate;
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
