/* UriConverter.java

	Purpose:
		
	Description:
		
	History:
		Jun 23, 2011 12:18:59 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter;

import java.io.Serializable;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.zk.ui.Component;

/**
 * The built-in converter, named {@code 'uri'}, that loads a URI built from a {@link String}
 * property: the {@code prefix} converter argument, the property value and the
 * {@code postfix} converter argument; both arguments are optional. It supports loading
 * only.
 * @author henrichen
 * @since 6.0.0
 */
public class UriConverter implements Converter, Serializable {
	private static final long serialVersionUID = 1463169907348730644L;

	/**
	 * Returns the {@code prefix} argument, the given value and the {@code postfix} argument,
	 * concatenated; a {@code null} value is appended as {@code "null"}.
	 * @param val the {@link String} value
	 * @param component the associated component
	 * @param ctx the bind context, which provides the {@code prefix} and {@code postfix}
	 * converter arguments
	 * @return the URI
	 */
	public Object coerceToUi(Object val, Component component, BindContext ctx) {
		final String uri = (String) val;
		final String prefix = (String) ctx.getConverterArg("prefix");
		final String postfix = (String) ctx.getConverterArg("postfix");
		final StringBuilder sb = new StringBuilder();
		if (prefix != null)
			sb.append(prefix);
		sb.append(uri);
		if (postfix != null)
			sb.append(postfix);
		return sb.toString();
	}

	/**
	 * Not meant to be called, since this converter supports loading only; it always returns
	 * {@code null}.
	 * @param val the value of the component attribute
	 * @param component the associated component
	 * @param ctx the bind context
	 * @return {@code null}
	 */
	public Object coerceToBean(Object val, Component component, BindContext ctx) {
		// Never called
		return null;
	}

}
