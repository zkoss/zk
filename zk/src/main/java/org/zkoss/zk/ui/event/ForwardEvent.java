/* ForwardEvent.java

	Purpose:
		
	Description:
		
	History:
		Sun Aug 19 13:38:09     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.ui.Component;

/**
 * Represents an event forwarded by a forward condition: the original event
 * ({@link #getOrigin}) is wrapped and sent to the forward target under the target event
 * name, which defaults to the name of the original event.
 * A forward condition is added with {@link Component#addForward}, or with the
 * {@code forward} attribute in ZUML.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class ForwardEvent extends Event {
	private final Event _origin;

	/** Constructs a forward event.
	 *
	 * @param name the name of the forward event
	 * @param target the component that receives the forward event
	 * @param origin the original event that causes this forward event.
	 */
	public ForwardEvent(String name, Component target, Event origin) {
		super(name, target);
		_origin = origin;
	}

	/** Constructs a forward event with data.
	 *
	 * @param name the name of the forward event
	 * @param target the component that receives the forward event
	 * @param origin the original event that causes this forward event.
	 * @param data the event data returned by {@link #getData}
	 * @since 3.0.6
	 */
	public ForwardEvent(String name, Component target, Event origin, Object data) {
		super(name, target, data);
		_origin = origin;
	}

	/** Returns the original event.
	 * <p>Notice that it may be another forward event, if the event was forwarded
	 * more than once; use {@link Events#getRealOrigin} to get the real (non-forward) origin.
	 * @return the original event
	 */
	public Event getOrigin() {
		return _origin;
	}
}
