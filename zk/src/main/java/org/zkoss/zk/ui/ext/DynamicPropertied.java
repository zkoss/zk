/* DynamicPropertied.java

	Purpose:
		
	Description:
		
	History:
		Mon Oct  3 22:03:28     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

import java.util.Map;

import org.zkoss.zk.ui.WrongValueException;

/**
 * Represents a component that supports a range of properties.
 * It is used to simplify the design of a component, such that
 * developers need to implement member functions (setter and getter)
 * for each property it supports.
 *
 * @author tomyeh
 */
public interface DynamicPropertied {
	/** Returns whether a dynamic property is defined.
	 * What qualifies a name as defined is up to the implementation.
	 * @param name the property name
	 * @return true if the property is defined
	 */
	public boolean hasDynamicProperty(String name);

	/** Returns the property value of the specified name.
	 * @param name the property name
	 * @return the property value, or null if not found
	 */
	public Object getDynamicProperty(String name);

	/** Sets a property with the specified name and value.
	 *
	 * <p>If a component supports only String-type values, it could
	 * use org.zkoss.lang.Objects.toString() to convert the value
	 * to a String instance.
	 *
	 * @param name the property name
	 * @param value the property value
	 * @throws WrongValueException if the name or value is not acceptable
	 * (the implementation decides which are)
	 */
	public void setDynamicProperty(String name, Object value) throws WrongValueException;

	/**
	 * Returns all available dynamic properties.
	 * <p>Default: returns null, i.e., the implementation does not expose them.
	 * @return the dynamic properties (a map of name and value pairs), or null
	 * if none is available
	 * @since 10.0.0
	 */
	public default Map<String, Object> getDynamicProperties() {
		return null;
	}
}
