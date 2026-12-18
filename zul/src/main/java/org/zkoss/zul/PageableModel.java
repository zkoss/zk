/* PageableModel.java

	Purpose:

	Description:

	History:
			Fri Mar 16 17:15:11 CST 2018, Created by charlesqiu

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.event.PagingListener;
import org.zkoss.zul.ext.Pageable;

/**
 * A model that keeps its own paging state ({@link Pageable}) and tells the
 * components that use it when that state changes.
 *
 * <p>When a {@link Grid}, {@link Listbox} or {@link Tree} in the
 * {@code paging} mold uses a {@code PageableModel}, it registers a
 * {@link PagingListener} with {@link #addPagingEventListener} and removes it
 * when the model is replaced or the component leaves its page. The model
 * then notifies the listeners with a {@link PagingEvent} named
 * {@link #INTERNAL_EVENT} whenever its page size or active page is changed
 * through {@link Pageable#setPageSize} or {@link Pageable#setActivePage},
 * and the component applies the new values to its paging controller. In the
 * other direction, the component updates the model's page size and active
 * page when the user changes the page.
 *
 * <p>{@link AbstractListModel} and {@link AbstractTreeModel} implement this
 * interface.
 *
 * @author charlesqiu
 * @see PagingEvent
 * @since 8.5.2
 */
public interface PageableModel extends Pageable {
	/** The name of the {@link PagingEvent} a model sends to its paging
	 * listeners. A component uses it to tell a page change made in the model
	 * from one made by the user through the paging controller.
	 */
	String INTERNAL_EVENT = "internalModelEvent";


	/** Returns the total number of items to page through.
	 * @return the total number of items
	 * @since 10.0.0
	 */
	int getTotalSize();

	/**
	 * Adds a listener to be notified when the page size or the active page
	 * of this model changes.
	 *
	 * @param listener the listener to add
	 */
	void addPagingEventListener(PagingListener listener);

	/**
	 * Removes a listener added by {@link #addPagingEventListener}.
	 *
	 * @param listener the listener to remove
	 */
	void removePagingEventListener(PagingListener listener);
}
