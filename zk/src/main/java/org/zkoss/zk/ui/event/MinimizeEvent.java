/* MinimizeEvent.java

	Purpose:
		
	Description:
		
	History:
		Jun 23, 2008 5:23:13 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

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
 * Represents an event caused by the user minimizing or restoring a component,
 * such as a window or a panel, at the client.
 *
 * @author jumperchen
 * @since 3.5.0
 */
public class MinimizeEvent extends Event {
	private final String _width, _height, _left, _top;
	private final boolean _minimized;

	/** Converts an AU request to a minimize event.
	 * @param request the AU request sent from the client
	 * @return the minimize event converted from the request
	 * @since 5.0.0
	 */
	public static final MinimizeEvent getMinimizeEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new MinimizeEvent(request.getCommand(), request.getComponent(), (String) data.get("left"),
				(String) data.get("top"), (String) data.get("width"), (String) data.get("height"),
				AuRequests.getBoolean(data, "minimized"));
	}

	/** Constructs a minimize event.
	 * @param name the event name, usually {@link Events#ON_MINIMIZE}
	 * @param target the component being minimized or restored
	 * @param left the original left position of the component
	 * @param top the original top position of the component
	 * @param width the original width of the component
	 * @param height the original height of the component
	 * @param minimized whether the component is minimized (false means restored)
	 */
	public MinimizeEvent(String name, Component target, String left, String top, String width, String height,
			boolean minimized) {
		super(name, target);
		_left = left;
		_top = top;
		_width = width;
		_height = height;
		_minimized = minimized;
	}

	/** Returns the width of the component, which is its original width.
	 * @return the original width of the component
	 */
	public final String getWidth() {
		return _width;
	}

	/** Returns the height of the component, which is its original height.
	 * @return the original height of the component
	 */
	public final String getHeight() {
		return _height;
	}

	/** Returns the left of the component, which is its original left.
	 * @return the original left of the component
	 */
	public final String getLeft() {
		return _left;
	}

	/** Returns the top of the component, which is its original top.
	 * @return the original top of the component
	 */
	public final String getTop() {
		return _top;
	}

	/** Returns whether the component is minimized; false means it is restored.
	 * @return true if the component is minimized, false if it is restored
	 */
	public final boolean isMinimized() {
		return _minimized;
	}
}
