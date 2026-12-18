/* CheckEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri Jun 17 00:28:22     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event caused by the user checking or unchecking a component,
 * such as a checkbox, at the client.
 * 
 * @author tomyeh
 */
public class CheckEvent extends Event {
	private final Boolean _checked;

	/** Converts an AU request to a check event.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 * @since 5.0.0
	 */
	public static final CheckEvent getCheckEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new CheckEvent(request.getCommand(), request.getComponent(), (Boolean) data.get(""));
	}

	/** Constructs a check-relevant event.
	 * @param name the event name, usually {@link Events#ON_CHECK}
	 * @param target the component that is checked or unchecked
	 * @param checked whether it is checked.
	 */
	public CheckEvent(String name, Component target, boolean checked) {
		super(name, target);
		_checked = checked;
	}

	/** Constructs a check-relevant event with a nullable state.
	 * @param name the event name, usually {@link Events#ON_CHECK}
	 * @param target the component that is checked or unchecked
	 * @param checked whether it is checked, or null for the indeterminate state.
	 * @since 9.0.0
	 */
	public CheckEvent(String name, Component target, Boolean checked) {
		super(name, target);
		_checked = checked;
	}

	/** Returns whether the state is checked.
	 * It returns false for the indeterminate state ({@link #getState} is null).
	 * @return true if checked; false if unchecked or indeterminate
	 */
	public final boolean isChecked() {
		return (_checked == null) ? false : _checked;
	}

	/** Returns the new state: {@code Boolean.TRUE} if checked, {@code Boolean.FALSE}
	 * if unchecked, or null if indeterminate (sent by a checkbox in the tristate mold).
	 * @return TRUE if checked, FALSE if unchecked, or null if indeterminate
	 */
	public final Boolean getState() {
		return _checked;
	}
}
