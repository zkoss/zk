/** DefaultJSONBindingParamConverter.java.

	Purpose:
		
	Description:
		
	History:
		9:52:47 AM Mar 12, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter.sys;

import java.io.Serializable;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.impl.ParamCall;
import org.zkoss.json.JSONValue;
import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.Component;

/**
 * The default converter of a binding parameter exchanged with the client as JSON.
 * It is looked up by the name {@code jsonBindingParam}.
 * @author jumperchen
 * @since 8.0.0
 */
public class DefaultJSONBindingParamConverter implements Converter, Serializable {

	/**
	 * Converts a value to its JSON text.
	 * @param val the value
	 * @param component the component
	 * @param ctx the bind context
	 * @return the JSON text of {@code val}
	 */
	public Object coerceToUi(Object val, Component component, BindContext ctx) {
		return JSONValue.toJSONString(val);
	}

	/**
	 * Coerces the JSON value to the type of the parameter being resolved.
	 * The type is read from the attribute {@code ParamCall.BINDING_PARAM_CALL_TYPE}
	 * of the bind context, which the binder sets while resolving a parameter.
	 * @param val the JSON value
	 * @param component the component
	 * @param ctx the bind context
	 * @return the value coerced to the parameter type
	 * @throws ClassCastException if the value cannot be coerced
	 */
	public Object coerceToBean(Object val, Component component, BindContext ctx) {
		return Classes.coerce((Class) ctx.getAttribute(ParamCall.BINDING_PARAM_CALL_TYPE), val);
	}

}
