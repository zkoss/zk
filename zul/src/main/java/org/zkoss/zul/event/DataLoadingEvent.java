/* DataLoadingEvent.java
{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Oct 29, 2009 12:44:00 PM, Created by henrichen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;

/**
 * Represents the onDataLoading event, which asks for a chunk of the data of a
 * component with a live-data model, such as {@link org.zkoss.zul.Listbox}
 * and {@link org.zkoss.zul.Grid}.
 * 
 * @author henrichen
 * @since 5.0.0
 */
public class DataLoadingEvent extends Event {
	private final int _offset;
	private final int _limit;

	/** Converts an AU request to a data loading event.
	 * <p>The offset defaults to 0 and the limit to 20 if the request does not
	 * carry them. The limit of the returned event is the requested one plus
	 * <code>preload</code>.
	 * @param request the AU request
	 * @param preload the number of additional items to load
	 * @return the data loading event
	 */
	public static final DataLoadingEvent getDataLoadingEvent(AuRequest request, int preload) {
		final Map<String, Object> data = request.getData();
		return new DataLoadingEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "offset", 0),
				AuRequests.getInt(data, "limit", 20) + preload);
	}

	/** Constructs a data loading event.
	 * @param name the event name
	 * @param comp the event target
	 * @param offset the offset of the data chunk to be loaded
	 * @param limit the limit of the data chunk to be loaded
	 */
	public DataLoadingEvent(String name, Component comp, int offset, int limit) {
		super(name, comp);
		_offset = offset;
		_limit = limit;
	}

	/** Returns the offset of the data chunk to be loaded.
	 * @return the offset of the data chunk to be loaded.
	 */
	public int getOffset() {
		return _offset;
	}

	/**
	 * Returns the limit (the number of items) of the data chunk to be loaded.
	 * @return the limit of the data chunk to be loaded, including the preload
	 * if the event was created by {@link #getDataLoadingEvent}
	 */
	public int getLimit() {
		return _limit;
	}
}
