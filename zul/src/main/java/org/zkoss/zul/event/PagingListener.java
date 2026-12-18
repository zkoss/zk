/* PagingListener.java

	Purpose:
		
	Description:
		
	History:
		Wed Sep 23 18:05:15 2015, Created by Christopher

Copyright (C) 2015 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.event;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.CloneableEventListener;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.SerializableEventListener;

/**
 * A serializable and cloneable listener of {@link PagingEvent}, added to a
 * paging component with addEventListener or to a
 * {@link org.zkoss.zul.PageableModel} with addPagingEventListener.
 *
 * @author Christopher
 * @see PagingEvent
 * @see SerializableEventListener
 * @see CloneableEventListener
 * @since 8.0.0
 */
public interface PagingListener extends SerializableEventListener<Event>, CloneableEventListener<Event> {
	/** Called when a paging event happens.
	 * @param event the event, which is a {@link PagingEvent} when the model fires it
	 * @throws Exception any exception the implementation raises
	 */
	public abstract void onEvent(Event event) throws Exception;

	/** Called when the component holding this listener is going to be cloned.
	 * @param comp the cloned component (not the original one)
	 * @return the listener to be used by the cloned component: this listener to
	 * share it, another listener for an independent one, or null to drop it
	 */
	public abstract Object willClone(Component comp);
}
