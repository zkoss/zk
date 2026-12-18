/* ErrorMessageConverter.java

	Purpose:
		
	Description:
		
	History:
		2012/2/21 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter.sys;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.lang.Strings;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.Clients;

/**
 * An internal converter that shows an error message on a component.
 * It loads nothing to the component's attribute: it only shows or clears the
 * wrong-value message of the component.
 * @author dennis
 * @since 6.0.1
 */
public class ErrorMessageConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Shows the message as the wrong-value message of the component, or clears the
	 * message of the component if it is null or empty.
	 * @param val the message, converted by {@code toString()}
	 * @param component the component to show the message on
	 * @param ctx the bind context
	 * @return {@link #IGNORED_VALUE}
	 */
	public Object coerceToUi(Object val, Component component, BindContext ctx) {
		final String msg = val == null ? null : val.toString();
		if (Strings.isEmpty(msg)) {
			Clients.clearWrongValue(component);
		} else {
			Clients.wrongValue(component, msg);
		}
		return IGNORED_VALUE;
	}

	/**
	 * Returns the value as is.
	 * @param val the value of the component attribute
	 * @param component the component
	 * @param ctx the bind context
	 * @return {@code val}
	 */
	public Object coerceToBean(Object val, Component component, BindContext ctx) {
		return val;
	}

}
