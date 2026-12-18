/* AfterSizeEvent.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Mar 13, 2013 2:46:41 PM , Created by Vincent
}}IS_NOTE

Copyright (C) 2013 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event sent when a component is first sized at the client, and again
 * whenever a later client-side resize changes its size, with the new size of the component.
 * @author Vincent
 * @since 6.5.2
 */
public class AfterSizeEvent extends Event {

	private static final long serialVersionUID = 20130313144641L;
	private final int _width, _height;

	/** Constructs an AfterSizeEvent.
	 * @param name the event name, usually {@link Events#ON_AFTER_SIZE}
	 * @param target the component whose size is reported
	 * @param width the new offsetWidth of the component, in pixels
	 * @param height the new offsetHeight of the component, in pixels
	 */
	public AfterSizeEvent(String name, Component target, int width, int height) {
		super(name, target);
		_width = width;
		_height = height;
	}

	/**
	 * Converts an AU request to an AfterSizeEvent.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 */
	public static AfterSizeEvent getAfterSizeEvent(AuRequest request) {
		Map<String, Object> data = request.getData();
		return new AfterSizeEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "width", 0),
				AuRequests.getInt(data, "height", 0));
	}

	/**
	 * Returns the width of the component when this event was sent.
	 * @return the offsetWidth of the component, in pixels
	 */
	public int getWidth() {
		return _width;
	}

	/**
	 * Returns the height of the component when this event was sent.
	 * @return the offsetHeight of the component, in pixels
	 */
	public int getHeight() {
		return _height;
	}
}
