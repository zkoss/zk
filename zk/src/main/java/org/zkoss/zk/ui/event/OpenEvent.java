/* OpenEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul  8 17:00:03     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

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
 * Represents an event caused by the user opening or closing
 * something, such as a popup or a tree node, at the client.
 *
 * <p>Note: do not confuse it with {@link Events#ON_CLOSE}, which is sent when
 * the user clicks a close button. That is a request asking the server
 * to close a window, a tab or the like. If the server ignores the event,
 * nothing happens at the client. By default, the component is
 * detached when it receives that event.
 *
 * <p>On the other hand, {@link Events#ON_OPEN} (with {@link OpenEvent}) is
 * a notification, telling the server that the client has
 * opened or closed something.
 * The server cannot prevent the client from opening or closing.
 * 
 * @author tomyeh
 */
public class OpenEvent extends Event {
	private final boolean _open;
	private final Component _ref;
	private final Object _val;

	/** Converts an AU request to an open event.
	 * @param request the AU request sent from the client
	 * @return the open event converted from the request
	 * @since 5.0.0
	 */
	public static final OpenEvent getOpenEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new OpenEvent(request.getCommand(), request.getComponent(), AuRequests.getBoolean(data, "open"),
				request.getDesktop().getComponentByUuidIfAny((String) data.get("reference")), data.get("value"));
	}

	/** Constructs an onOpen event.
	 * @param name the event name, usually {@link Events#ON_OPEN}
	 * @param target the component being opened or closed
	 * @param open whether the new status is open
	 */
	public OpenEvent(String name, Component target, boolean open) {
		this(name, target, open, null, null);
	}

	/** Constructs an onOpen event for a context menu, a tooltip or a popup.
	 *
	 * @param name the event name, usually {@link Events#ON_OPEN}
	 * @param target the component being opened
	 * @param open whether the new status is open
	 * @param ref the component that causes target to be opened.
	 */
	public OpenEvent(String name, Component target, boolean open, Component ref) {
		this(name, target, open, ref, null);
	}

	/** Constructs an onOpen event.
	 * @param name the event name, usually {@link Events#ON_OPEN}
	 * @param target the component being opened or closed
	 * @param open whether the new status is open
	 * @param ref the component that causes target to be opened, or null
	 * @param value the current value of the target component if applicable.
	 * @see #getValue
	 * @since 3.5.0
	 */
	public OpenEvent(String name, Component target, boolean open, Component ref, Object value) {
		super(name, target);
		_open = open;
		_ref = ref;
		_val = value;
	}

	/** Returns the reference component that causes {@link #getTarget}
	 * to be opened.
	 *
	 * <p>It is null if the open event is not caused by opening
	 * a context menu, a tooltip or a popup.
	 * Note: the onOpen event is also sent when the context menu
	 * (tooltip or popup) is closed, and this method returns null in that case.
	 * Thus, test {@link #isOpen} or {@link #getReference}
	 * before using the returned value:
	 * {@code if (event.isOpen()) doSome(event.getReference());}
	 * @return the reference component, or null if not applicable
	 */
	public Component getReference() {
		return _ref;
	}

	/** Returns whether the target is opened (true) or closed (false).
	 * @return true if the target is opened, false if it is closed
	 */
	public boolean isOpen() {
		return _open;
	}

	/** Returns the value of the target component
	 * when the onOpen event is sent, or null if not applicable.
	 *
	 * <p>Note: combobox, bandbox and other combo-type inputs don't
	 * send the onChange event when the dropdown is opened (onOpen).
	 * Thus, to do something that depends on the value,
	 * use the value returned by this method.
	 * Furthermore, for combobox and bandbox, the returned value is
	 * a non-null String.
	 *
	 * @return the value of the target component, or null if not applicable
	 * @since 3.5.0
	 */
	public Object getValue() {
		return _val;
	}
}
