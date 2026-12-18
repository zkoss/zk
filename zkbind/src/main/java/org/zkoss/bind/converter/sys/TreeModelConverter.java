/* TreeModelConverter.java

	Purpose:
		
	Description:
		
	History:
		2012/1/13 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter.sys;

import java.io.Serializable;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.bind.xel.zel.BindELContext;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.TreeModel;

/**
 * The {@link org.zkoss.bind.Converter} implementation of the tree model. It
 * returns the value as is in both directions.
 * @author dennis
 *
 */
public class TreeModelConverter implements Converter, Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Returns the value as is. A {@link TreeModel} is also registered for the
	 * component, so that the item variable of a template can be resolved.
	 * @param val the bean value
	 * @param component the component
	 * @param ctx the bind context
	 * @return {@code val}
	 */
	public Object coerceToUi(Object val, Component component, BindContext ctx) {
		if (val instanceof TreeModel) {
			BindELContext.addModel(component, val); //ZK-758. @see AbstractRenderer#addItemReference
		}
		return val;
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
