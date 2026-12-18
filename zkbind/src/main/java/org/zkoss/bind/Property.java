/* Property.java

	Purpose:
		
	Description:
		
	History:
		Jul 26, 2011 5:00:34 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * A property of a base object in a binding, such as {@code firstName} of {@code vm.person}
 * in {@code @bind(vm.person.firstName)}, together with a value, such as the value being
 * saved or validated.
 * @author henrichen
 * @since 6.0.0
 */
public interface Property {
	/**
	 * Returns the base object of this property.
	 * @return the base object
	 */
	public Object getBase();

	/**
	 * Returns the value of this property.
	 * @return the value
	 */
	public Object getValue();

	/**
	 * Returns the name of this property.
	 * @return the property name
	 */
	public String getProperty();
}
