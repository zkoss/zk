/* FormatedNumberConverter.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 11:22:20 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.sys.Binding;
import org.zkoss.util.Locales;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;

/**
 * The built-in converter, named {@code 'formattedNumber'} (or the older
 * {@code 'formatedNumber'}), that converts between a {@link Number} property and its text in
 * the pattern given by the {@code format} converter argument, a {@link DecimalFormat}
 * pattern. It uses the current locale, {@link Locales#getCurrent()}.
 * <p>For example:
 * <pre>{@code
 * <label value="@load(vm.price) @converter('formattedNumber', format='###,##0.00')"/>
 * }</pre>
 * @author henrichen
 * @since 6.0.0
 */
public class FormatedNumberConverter implements Converter, Serializable {
	private static final long serialVersionUID = 1463169907348730644L;

	/**
	 * Formats a {@link Number} into text.
	 * @param val the number, or {@code null}
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code format}
	 * converter argument
	 * @return the formatted text, or {@code null} if {@code val} is {@code null}
	 * @throws NullPointerException if the {@code format} argument is missing
	 */
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		//user sets format in annotation of binding or args when calling binder.addPropertyBinding()  
		final String formatPtn = (String) ctx.getConverterArg("format");
		if (formatPtn == null)
			throw new NullPointerException("format attribute not found");
		return val == null ? null : getLocalizedDecimalFormat(formatPtn).format((Number) val);
	}

	/**
	 * Parses text into a {@link Number}, as {@link DecimalFormat#parse(String)} does.
	 * @param val the text, or {@code null}
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code format}
	 * converter argument
	 * @return the parsed number, or {@code null} if {@code val} is {@code null}
	 * @throws NullPointerException if the {@code format} argument is missing
	 * @throws org.zkoss.zk.ui.UiException if the text cannot be parsed
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		final String format = (String) ctx.getConverterArg("format");
		if (format == null)
			throw new NullPointerException("format attribute not found");
		try {
			return val == null ? null : getLocalizedDecimalFormat(format).parse((String) val);
		} catch (ParseException e) {
			throw UiException.Aide.wrap(e);
		}
	}

	private static DecimalFormat getLocalizedDecimalFormat(String pattern) {
		final DecimalFormat df = (DecimalFormat) NumberFormat.getInstance(Locales.getCurrent());
		df.applyPattern(pattern);
		return df;
	}
}
