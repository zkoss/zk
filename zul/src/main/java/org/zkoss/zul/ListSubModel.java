/* ListSubModel.java


 Purpose:
 
 Description:
 
 History:
 Jan 2, 2008 11:28:13 AM , Created by jumperchen


 Copyright (C) 2007 Potix Corporation. All Rights Reserved.

 {{IS_RIGHT
 This program is distributed under LGPL Version 2.1 in the hope that
 it will be useful, but WITHOUT ANY WARRANTY.
 }}IS_RIGHT
 */
package org.zkoss.zul;

/**
 * An optional interface a {@link ListModel} implements to provide a subset
 * of its data that matches what the user types, typically for
 * auto-completion.
 *
 * <p>When the model of a {@link Combobox} implements this interface, the
 * combobox shows only the elements of the model returned by
 * {@link #getSubModel}, which it calls again with the text whenever the user
 * changes it. Some EE components, such as Chosenbox and Searchbox, use it
 * the same way.
 *
 * <p>{@link SimpleListModel} implements this interface;
 * {@link ListModels#toListSubModel(ListModel)} wraps any list model.
 * Because the shown items are a subset, the index of a combobox item is not
 * the index of its data in this model.
 *
 * @author jumperchen
 * @since 3.0.2
 */
public interface ListSubModel<E> {
	/** Returns a list model holding the elements of this model that match
	 * the given value.
	 *
	 * @param value the value to match. The built-in components pass the text
	 * the user typed, which may be empty.
	 * @param nRows the suggested maximum number of elements to return.
	 * A negative value means the implementation decides; the built-in
	 * components pass -1.
	 * @return the matching elements; must not be null
	 * @since 3.0.2
	 */
	public ListModel<E> getSubModel(Object value, int nRows);
}
