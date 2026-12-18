/* ChildrenBindingConverter.java

	Purpose:
		
	Description:
		
	History:
		2012/2/29 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.converter.sys;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.util.Maps;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.ListModelArray;

/**
 * Converts the value bound to the children of a component (the items of a
 * template) to a List. The conversion is for loading only.
 * @author dennis
 * @since 6.5.2
 */
public class ChildrenBindingConverter implements Converter, Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Converts a collection-like value to a List.
	 * <ul>
	 * <li>null and a List are returned as is.</li>
	 * <li>Another Collection is copied to a new list; a Map to a list of its
	 * entries.</li>
	 * <li>A ListModelArray, an Object[] or the constants of an Enum class are returned
	 * as a fixed-size list backed by the array.</li>
	 * <li>Any other value becomes the only element of a new list.</li>
	 * </ul>
	 * @param val the bean value
	 * @param component the component of the binding
	 * @param ctx the bind context
	 * @return the list, or null if {@code val} is null
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component component, BindContext ctx) {
		if (val == null || val instanceof List) {
			return val;
		}
		Collection<Object> data;
		if (val instanceof Collection) {
			data = new ArrayList<Object>((Collection) val);
		} else if (val instanceof Map) { // ZK-2483: support Map in template children binding.
			data = new ArrayList<Object>(Maps.transferToSerializableEntrySet(((Map<?, ?>) val).entrySet()));
		} else if (val instanceof ListModelArray<?>) { // ZK-2545: support ListModelArray in template children binding.
			data = Arrays.asList(((ListModelArray<?>) val).getInnerArray());
		} else if (val instanceof Object[]) {
			data = Arrays.asList((Object[]) val);
		} else if ((val instanceof Class) && Enum.class.isAssignableFrom((Class) val)) {
			data = Arrays.asList(((Class) val).getEnumConstants());
		} else {
			data = new ArrayList<Object>();
			data.add(val);
		}
		return data;
	}

	/**
	 * Returns the value as is, since a children binding is never saved.
	 * @param val the value of the component attribute
	 * @param component the component
	 * @param ctx the bind context
	 * @return {@code val}
	 */
	public Object coerceToBean(Object val, Component component, BindContext ctx) {
		//no save binding in children binding
		return val;
	}

}
