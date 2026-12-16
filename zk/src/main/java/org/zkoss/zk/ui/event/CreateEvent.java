/* CreateEvent.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 23 20:41:25     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Collections;
import java.util.Map;

import org.zkoss.zk.ui.Component;

/**
 * The onCreate event, sent to a component when it and all its children
 * have been created and initialized from a ZUML page.
 * {@link org.zkoss.zk.ui.sys.UiEngine} posts this event to every component it
 * creates from a ZUML page, after its composers' doAfterCompose has run, whether or
 * not the component listens to it, so a listener added later, such as by a parent's
 * composer, still receives it.
 *
 * @author tomyeh
 */
public class CreateEvent extends Event {
	private final Map<?, ?> _args;

	/** Constructs a create event.
	 * @param name the event name, usually {@link Events#ON_CREATE}
	 * @param target the component that has been created
	 * @param args the arguments of the execution ({@link org.zkoss.zk.ui.Execution#getArg})
	 * when the component was created; null is treated as an empty map
	 */
	public CreateEvent(String name, Component target, Map<?, ?> args) {
		super(name, target);
		_args = args != null ? args : Collections.EMPTY_MAP;
	}

	/** Returns the arguments ({@link org.zkoss.zk.ui.Execution#getArg}) passed when
	 * the component was created (never null).
	 * <p>Note: when onCreate listeners are called, {@link org.zkoss.zk.ui.Execution#getArg}
	 * is no longer available, so use this method instead.
	 * @return the arguments passed when the component was created (never null)
	 */
	public Map<?, ?> getArg() {
		return _args;
	}
}
