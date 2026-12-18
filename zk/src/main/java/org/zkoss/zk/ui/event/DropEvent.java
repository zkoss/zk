/* DropEvent.java

	Purpose:
		
	Description:
		
	History:
		Mon Feb 27 00:08:50     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.lang.Library;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;

/**
 * Represents an event caused by the user dragging a component and dropping it
 * onto another.
 *
 * <p>The component being dragged can be retrieved by {@link #getDragged}.
 * The component that received the dragged component is {@link #getTarget}.
 * 
 * @author tomyeh
 */
public class DropEvent extends MouseEvent {
	private final Component _dragged;

	/** Converts an AU request to a drop event.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 * @since 5.0.0
	 */
	public static DropEvent getDropEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		final int keys = AuRequests.parseKeys(data);
		String draggedUuid = (String) data.get("dragged");
		Desktop desktop = request.getDesktop();
		Component dragged = "true".equals(Library.getProperty("org.zkoss.zul.drop.allowNullDragged"))
				? desktop.getComponentByUuidIfAny(draggedUuid) : desktop.getComponentByUuid(draggedUuid);
		return new DropEvent(request.getCommand(), request.getComponent(), dragged,
				AuRequests.getInt(data, "x", 0),
				AuRequests.getInt(data, "y", 0), AuRequests.getInt(data, "pageX", 0),
				AuRequests.getInt(data, "pageY", 0), keys);
	}

	/** Constructs a drop event.
	 * @param name the event name, usually {@link Events#ON_DROP}
	 * @param target the component that receives the dragged component
	 * @param dragged the component being dragged and dropped onto {@link #getTarget}.
	 * @param x the horizontal coordinate of the mouse pointer relative to the target
	 * @param y the vertical coordinate of the mouse pointer relative to the target
	 * @param pageX the horizontal coordinate of the mouse pointer relative to the document
	 * @param pageY the vertical coordinate of the mouse pointer relative to the document
	 * @param keys the pressed keys and mouse button; see {@link MouseEvent#getKeys}
	 * @since 5.0.0
	 */
	public DropEvent(String name, Component target, Component dragged, int x, int y, int pageX, int pageY, int keys) {
		super(name, target, x, y, pageX, pageY, keys);
		_dragged = dragged;
	}

	/** Returns the component being dragged and dropped onto {@link #getTarget}.
	 * <p>It is null if the dragged component no longer exists and the library property
	 * {@code org.zkoss.zul.drop.allowNullDragged} is {@code true}.
	 * @return the component being dragged, or null if it no longer exists and
	 *	{@code org.zkoss.zul.drop.allowNullDragged} is {@code true}
	 */
	public final Component getDragged() {
		return _dragged;
	}

	/** Inherited from {@link MouseEvent}, but not applicable to {@link DropEvent}.
	 * It always returns null.
	 */
	public String getArea() {
		return null;
	}
}
