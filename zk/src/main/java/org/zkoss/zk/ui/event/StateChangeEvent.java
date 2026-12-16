/* StateChangeEvent.java

		Purpose:

		Description:

		History:
				Thu May 27 11:07:59 CST 2021, Created by leon

Copyright (C) 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event sent when the state of a component changes, such as when
 * an audio starts or stops playing. The meaning of the state depends on the component;
 * for example, {@link org.zkoss.zul.Audio#PLAY} or {@link org.zkoss.zul.Audio#STOP}.
 *
 * @author leon
 * @since 9.6.0
 */
public class StateChangeEvent extends Event {

	private int _state;

	/**
	 * Constructs the state change event.
	 *
	 * @param name the event name, usually {@link Events#ON_STATE_CHANGE}
	 * @param target the component whose state changed
	 * @param state the new state (never null)
	 */
	public StateChangeEvent(String name, Component target, Integer state) {
		super(name, target, state);
		_state = state;
	}

	/**
	 * Converts an AU request to a state change event.
	 * @param request the AU request sent from the client
	 * @return the state change event converted from the request
	 * @since 10.0.0
	 */
	public static StateChangeEvent getStateChangeEvent(AuRequest request) {
		return new StateChangeEvent(request.getCommand(),
				request.getComponent(),
				(Integer) request.getData().get("state"));
	}

	/**
	 * Returns the new state of the component.
	 *
	 * @return the new state; its values depend on the component.
	 */
	public int getState() {
		return _state;
	}
}
