/* MoveEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug 12 08:34:35     2005, Created by tomyeh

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
 * Represents an event caused by the user moving a component at the client.
 *
 * @author tomyeh
 */
public class MoveEvent extends Event {
	private final String _left, _top;
	private final int _keys;

	/** Indicates whether the Alt key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int ALT_KEY = MouseEvent.ALT_KEY;
	/** Indicates whether the Ctrl key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int CTRL_KEY = MouseEvent.CTRL_KEY;
	/** Indicates whether the Shift key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int SHIFT_KEY = MouseEvent.SHIFT_KEY;

	/** Converts an AU request to a move event.
	 * @param request the AU request sent from the client
	 * @return the move event converted from the request
	 * @since 5.0.0
	 */
	public static final MoveEvent getMoveEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new MoveEvent(request.getCommand(), request.getComponent(), (String) data.get("left"),
				(String) data.get("top"), AuRequests.parseKeys(data));
	}

	/** Constructs a move event.
	 * @param name the event name, usually {@link Events#ON_MOVE}
	 * @param target the moved component
	 * @param left the new left position, such as "10px"
	 * @param top the new top position, such as "10px"
	 * @param keys the pressed keys; see {@link #getKeys}
	 */
	public MoveEvent(String name, Component target, String left, String top, int keys) {
		super(name, target);
		_left = left;
		_top = top;
		_keys = keys;
	}

	/** Returns the left position of the component after it is moved.
	 * @return the new left position of the component
	 */
	public final String getLeft() {
		return _left;
	}

	/** Returns the top position of the component after it is moved.
	 * @return the new top position of the component
	 */
	public final String getTop() {
		return _top;
	}

	/** Returns what keys were pressed when the component was moved, or 0 if
	 * none of them was pressed.
	 * It is a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}; it may also contain the other bits of {@link MouseEvent#getKeys},
	 * such as {@link MouseEvent#META_KEY}.
	 * @return the pressed keys, a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 *         and {@link #ALT_KEY} (it may also contain other bits of
	 *         {@link MouseEvent#getKeys}),
	 *         or 0 if none of them was pressed
	 */
	public final int getKeys() {
		return _keys;
	}
}
