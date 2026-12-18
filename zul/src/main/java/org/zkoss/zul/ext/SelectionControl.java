/* SelectionControl.java

	Purpose:
		
	Description:
		
	History:
		4:36 PM 8/3/15, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul.ext;

import java.io.Serializable;

/**
 * Indicates a selection control for {@link Selectable}
 * @author jumperchen
 * @since 8.0.0
 */
public interface SelectionControl<E> extends Serializable {
	/**
	 * Returns whether the element can be selected.
	 * @param e the element to test
	 * @return whether the element can be selected
	 */
	public boolean isSelectable(E e);

	/**
	 * Sets to select all elements or deselect all elements.
	 * @param selectAll true to select all elements, false to deselect all of them
	 */
	public void setSelectAll(boolean selectAll);

	/**
	 * Returns whether all elements are selected
	 * @return whether all elements are selected
	 */
	public boolean isSelectAll();
}
