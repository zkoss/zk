/* ListModel.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 17 17:44:08     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collections;
import java.util.List;

import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.ext.Selectable;

/**
 * The data model of components that show a list of elements, such as
 * {@link Listbox}, {@link Grid}, {@link Combobox} and {@link Selectbox}.
 * The component reads the elements by index and listens to the model's
 * {@link org.zkoss.zul.event.ListDataEvent}s to update itself when the data
 * changes.
 *
 * <p>Besides this interface, a model usually implements:
 * <ul>
 * <li>{@link Selectable}, to keep the selection. {@link Listbox},
 * {@link Combobox} and {@link Selectbox} throw a
 * {@link org.zkoss.zk.ui.UiException} when they are given a model that does
 * not implement it.</li>
 * <li>{@link org.zkoss.zul.ext.Sortable}, to let a listbox or grid sort the
 * data when the user clicks a sortable column header.</li>
 * </ul>
 *
 * <p>Extend {@link AbstractListModel} to get {@link Selectable}, plus the
 * listener and paging support, or use one of the ready-made models, which also
 * implement {@link org.zkoss.zul.ext.Sortable}: {@link ListModelList},
 * {@link ListModelArray}, {@link ListModelSet}, {@link ListModelMap} and
 * {@link SimpleListModel}.
 *
 * <pre>{@code
 * ListModelList<String> model = new ListModelList<>(List.of("Apple", "Orange"));
 * listbox.setModel(model);
 * model.add("Banana"); // the listbox shows the new element
 * }</pre>
 *
 * @author tomyeh
 * @see Grid
 * @see Listbox
 * @see ListitemRenderer
 * @see org.zkoss.zul.ext.Sortable
 * @see Selectable
 */
public interface ListModel<E> {
	/** Returns the element at the specified index.
	 *
	 * @param index the index, from 0 to {@link #getSize} - 1
	 * @return the element at the index
	 */
	public E getElementAt(int index);

	/** Returns the number of elements in the list.
	 * @return the number of elements
	 */
	public int getSize();

	/** Adds a listener that is notified each time the data of this model
	 * changes. Components add their own listener when the model is assigned
	 * to them.
	 *
	 * @param l the listener to add
	 */
	public void addListDataListener(ListDataListener l);

	/** Removes a listener added by {@link #addListDataListener}.
	 *
	 * @param l the listener to remove
	 */
	public void removeListDataListener(ListDataListener l);

	/**
	 * Returns the listeners added to this model.
	 *
	 * <p>The default implementation returns an empty list;
	 * {@link AbstractListModel} returns its registered listeners.
	 * @return the listeners added to this model; an empty list by default
	 * @since 10.0.0
	 */
	public default List<ListDataListener> getListDataListeners() {
		return Collections.emptyList();
	}
}
