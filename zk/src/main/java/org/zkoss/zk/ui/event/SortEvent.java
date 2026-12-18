/* SortEvent.java

{{IS_NOTE
 Purpose:
  
 Description:
  
 History:
  Aug 4, 2011 9:15:59 AM , Created by simonpai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event that requests sorting, grouping or ungrouping data, such as when
 * the user clicks a sortable column header; used with {@link Events#ON_SORT},
 * {@link Events#ON_GROUP} and {@link Events#ON_UNGROUP}.
 * @author simonpai
 * @since 5.0.8
 */
public class SortEvent extends Event {

	private final boolean _ascending;

	/**
	 * Converts an AU request to a sort event.
	 * @param request the AU request sent from the client
	 * @return the sort event converted from the request
	 */
	public static SortEvent getSortEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new SortEvent(request.getCommand(), request.getComponent(), AuRequests.getBoolean(data, ""));
	}

	/**
	 * Constructs a sort event.
	 * @param name the event name, such as {@link Events#ON_SORT}
	 * @param target the component that requests the sorting, such as a column
	 * @param ascending whether to sort in ascending order.
	 */
	public SortEvent(String name, Component target, boolean ascending) {
		super(name, target);
		_ascending = ascending;
	}

	/**
	 * Returns whether the request is to sort in ascending order.
	 * @return true if the request is for ascending order
	 * (for onSort and onGroup), false for descending
	 */
	public final boolean isAscending() {
		return _ascending;
	}

}
