/* Event.java

	Purpose:
		
	Description:
		
	History:
		Sat Jun 11 10:41:14     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Collection;
import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * An event sent to a component: the base class of all ZK events.
 *
 * <p>An event has a name (such as {@code onClick}), a target component and optional data.
 * It is delivered to the event handlers and listeners of its target
 * ({@link Component#addEventListener}), or to all root components if
 * the target is null. Applications create one to send, post or echo their
 * own events with {@link Events}, or to publish them to an {@link EventQueue}.
 *
 * @author tomyeh
 * @see Component
 * @see Events
 */
public class Event implements java.io.Serializable {
	private final String _name;
	private final Component _target;
	private final Object _data;
	private boolean _propagatable = true;

	/** Creates an instance of {@link Event} based on the specified AU request.
	 *
	 * <p>The command of the request becomes the event name, and the component
	 * of the request the target. The data of the request becomes the event data:
	 * null if the data map is empty; the value of the {@code ""} key if it is the
	 * only key (converted to an array if it is a collection); otherwise the whole map.
	 * @param request the AU request sent from the client
	 * @return the event created from the request
	 */
	public static Event getEvent(AuRequest request) {
		final String name = request.getCommand();
		final Component comp = request.getComponent();
		final Map<String, Object> data = request.getData();
		//ZK-1847 should check whether data is empty or not
		if (data.isEmpty()) {
			return new Event(name, comp);
		} else if (data.containsKey("") && data.size() == 1) {
			//ZK-1812 extract value of ""-key, only if there is nothing else in the map 
			final Object extractedData = data.get("");
			if (extractedData == null)
				return new Event(name, comp);
			if (extractedData instanceof Collection)
				return new Event(name, comp, ((Collection<?>) extractedData).toArray());
			return new Event(name, comp, extractedData);
		}
		return new Event(name, comp, data);
	}

	/** Constructs an event without a target.
	 * @param name the name of the event (never null)
	 * @exception NullPointerException if name is null
	 * @since 5.0.0
	 */
	public Event(String name) {
		this(name, null);
	}

	/** Constructs an event without data.
	 * @param name the name of the event (never null)
	 * @param target the component to receive this event,
	 * or null to indicate broadcasting the event to all root components.
	 * @exception NullPointerException if name is null
	 */
	public Event(String name, Component target) {
		if (name == null)
			throw new NullPointerException();
		_name = name;
		_target = target;
		_data = null;
	}

	/** Constructs an event.
	 * @param name the name of the event (never null)
	 * @param target the component to receive this event,
	 * or null to indicate broadcasting the event to all root components.
	 * @param data arbitrary data, returned by {@link #getData}, or null
	 * @exception NullPointerException if name is null
	 */
	public Event(String name, Component target, Object data) {
		if (name == null)
			throw new NullPointerException();
		_name = name;
		_target = target;
		_data = data;
	}

	/** Returns the event name.
	 * @return the event name (never null)
	 */
	public final String getName() {
		return _name;
	}

	/** Returns the target component that receives this event,
	 * or null if it is broadcast to all root components.
	 * @return the target component, or null if the event is broadcast
	 */
	public final Component getTarget() {
		return _target;
	}

	/** Returns the page of the target component, or null if the event
	 * is broadcast or the target is not attached to a page.
	 * @return the page of the target component, or null if there is none
	 */
	public final Page getPage() {
		return _target != null ? _target.getPage() : null;
	}

	/** Returns the data that accompanies this event, or null if not available.
	 * @return the event data, or null if not available
	 */
	public Object getData() {
		return _data;
	}

	/** Returns whether this event is propagatable.
	 * <p>Default: true.
	 * <p>It becomes false once {@link #stopPropagation} is called.
	 * While true, the event is passed on to the remaining event listeners
	 * ({@link EventListener}) registered by {@link Component#addEventListener}
	 * and {@link Page#addEventListener}.
	 * @return true if the event is still propagatable
	 */
	public boolean isPropagatable() {
		return _propagatable;
	}

	/** Stops the propagation of this event: the remaining event handlers
	 * and listeners are not invoked.
	 * @see #isPropagatable
	 */
	public void stopPropagation() {
		_propagatable = false;
	}

	public String toString() {
		final String clsnm = getClass().getName();
		final int j = clsnm.lastIndexOf('.');
		return "[" + clsnm.substring(j + 1) + ' ' + _name + ' ' + _target + ']';
	}
}
