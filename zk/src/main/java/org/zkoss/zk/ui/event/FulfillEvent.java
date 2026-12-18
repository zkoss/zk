/* FulfillEvent.java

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
 * Represents the event sent when a fulfill condition has been applied, i.e.,
 * the deferred children of a component have been created.
 * The fulfill condition is added by use of {@link org.zkoss.zk.ui.metainfo.ComponentInfo#setFulfill}.
 *
 * @author tomyeh
 * @since 3.0.8
 */
public class FulfillEvent extends Event {
	private final Event _origin;

	/** Constructs a fulfill event.
	 *
	 * @param name the event name, usually {@link Events#ON_FULFILL}
	 * @param target the component whose fulfill condition was applied
	 * @param origin the original event that causes this fulfill event.
	 */
	public FulfillEvent(String name, Component target, Event origin) {
		super(name, target);
		_origin = origin;
	}

	/** Constructs a fulfill event with data.
	 *
	 * @param name the event name, usually {@link Events#ON_FULFILL}
	 * @param target the component whose fulfill condition was applied
	 * @param origin the original event that causes this fulfill event.
	 * @param data the event data returned by {@link #getData}
	 * @since 3.0.6
	 */
	public FulfillEvent(String name, Component target, Event origin, Object data) {
		super(name, target, data);
		_origin = origin;
	}

	/** Returns the original event that triggered the fulfill condition.
	 * @return the original event that triggered the fulfill condition
	 */
	public Event getOrigin() {
		return _origin;
	}
}
