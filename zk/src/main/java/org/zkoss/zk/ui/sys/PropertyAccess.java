/* PropertyAccess.java

	Purpose:
		
	Description:
		
	History:
		12:43 PM 9/9/15, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.sys;

import java.io.Serializable;

import org.zkoss.zk.ui.Component;

/**
 * A property access interface to speed up Java reflection performance.
 * A component returns an instance from {@link ComponentCtrl#getPropertyAccess},
 * and ZUL property assignment and data binding use it, when present, instead
 * of reflection.
 *
 * @param <T> the type of the property value
 * @author jumperchen
 * @since 8.0.0
 */
public interface PropertyAccess<T> extends Serializable {
	/** Sets the property value of the given component.
	 *
	 * @param cmp the component to assign the property to
	 * @param value the value to assign
	 */
	public void setValue(Component cmp, T value);

	/** Returns the type of the property value.
	 * ZUL property assignment and data binding coerce the value to this type
	 * before calling {@link #setValue}.
	 *
	 * @return the type of the property value
	 */
	public Class<T> getType();

	/** Returns the property value of the given component.
	 *
	 * @param cmp the component to read the property from
	 * @return the property value
	 */
	public T getValue(Component cmp);
}
