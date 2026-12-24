/* ObjectBooleanConverter.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 11:43:00 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter;

import java.io.Serializable;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.sys.Binding;
import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;

/**
 * The built-in converter, named {@code 'objectBoolean'}, that converts between a
 * {@link Boolean} property and two objects of a component attribute, given by the
 * {@code true} and {@code false} converter arguments.
 * @author henrichen
 * @since 6.0.0
 */
public class ObjectBooleanConverter implements Converter, Serializable {
	private static final long serialVersionUID = 1463169907348730644L;

	/**
	 * Returns whether the given object equals the {@code true} argument.
	 * @param val the object to check
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code true}
	 * converter argument
	 * @return {@link Boolean#TRUE} if {@code val} equals the {@code true} argument (both
	 * {@code null} included), {@link Boolean#FALSE} otherwise
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		final Object trueObj = ctx.getConverterArg("true");
		return Boolean.valueOf(Objects.equals(val, trueObj));
	}

	/**
	 * Returns the {@code true} argument if the given value is {@code true}, or the
	 * {@code false} argument if it is {@code false} or {@code null}.
	 * @param val the {@link Boolean} value
	 * @param comp the associated component
	 * @param ctx the bind context, which provides the {@link Binding} and the {@code true} and
	 * {@code false} converter arguments
	 * @return the {@code true} or the {@code false} argument
	 */
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		final Object trueObj = ctx.getConverterArg("true");
		final Object falseObj = ctx.getConverterArg("false");
		final Boolean b = (Boolean) val;
		return b != null && b.booleanValue() ? trueObj : falseObj;
	}
}
