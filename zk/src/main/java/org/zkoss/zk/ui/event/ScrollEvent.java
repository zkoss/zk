/* ScrollEvent.java

	Purpose:
		
	Description:
		
	History:
		Sun Oct  2 21:30:36     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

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
 * Represents an event caused by the user scrolling, or having scrolled,
 * a component at the client.
 * 
 * @author tomyeh
 */
public class ScrollEvent extends Event {
	private final int _pos;
	private final double _dPos;
	private boolean _outBound;

	/** Converts an AU request to a scroll event.
	 * @param request the AU request sent from the client
	 * @return the scroll event converted from the request
	 * @since 5.0.0
	 */
	public static final ScrollEvent getScrollEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		Object decimal = data.get("decimal");
		int pos;
		double dPos = 0;

		if (decimal != null) {
			dPos = AuRequests.getDouble(data, "decimal", 0);
			pos = (int) dPos;
		} else {
			pos = AuRequests.getInt(data, "", 0);
			dPos = pos;
		}
		Object outBound = data.get("outBound");
		if (outBound != null)
			return new ScrollEvent(request.getCommand(), request.getComponent(), dPos, (Boolean) outBound);
		else
			return new ScrollEvent(request.getCommand(), request.getComponent(), dPos);
	}

	/** Constructs a scroll-relevant event.
	 * @param name the event name, such as {@link Events#ON_SCROLL}
	 * @param target the scrolled component
	 * @param pos the new position
	 */
	public ScrollEvent(String name, Component target, int pos) {
		super(name, target);
		_pos = pos;
		_dPos = pos;
	}

	/** Constructs a scroll-relevant event with a decimal position.
	 * @param name the event name, such as {@link Events#ON_SCROLL}
	 * @param target the scrolled component
	 * @param pos the new position; {@link #getPos} returns it truncated to an integer
	 * @since 7.0.1
	 */
	public ScrollEvent(String name, Component target, double pos) {
		super(name, target);
		_pos = (int) pos;
		_dPos = pos;
	}

	/** Constructs a scroll-relevant event.
	 * @param name the event name, such as {@link Events#ON_SCROLL}
	 * @param target the scrolled component
	 * @param pos the new position
	 * @param outBound whether the position is outside the boundary (only used on tablet/mobile devices)
	 */
	public ScrollEvent(String name, Component target, int pos, boolean outBound) {
		super(name, target);
		_pos = pos;
		_dPos = pos;
		_outBound = outBound;
	}

	/** Constructs a scroll-relevant event with a decimal position.
	 * @param name the event name, such as {@link Events#ON_SCROLL}
	 * @param target the scrolled component
	 * @param dPos the new position; {@link #getPos} returns it truncated to an integer
	 * @param outBound whether the position is outside the boundary (only used on tablet/mobile devices)
	 * @since 7.0.1
	 */
	public ScrollEvent(String name, Component target, double dPos, boolean outBound) {
		super(name, target);
		_pos = (int) dPos;
		_dPos = dPos;
		_outBound = outBound;
	}

	/** Returns the position, truncated to an integer.
	 * @return the position, truncated to an integer
	 * @see #getPosInDouble
	 */
	public final int getPos() {
		return _pos;
	}

	/** Returns the position, including its decimal part.
	 * @return the position, including its decimal part
	 * @see #getPos
	 * @since 7.0.1
	 */
	public final double getPosInDouble() {
		return _dPos;
	}

	/** Returns whether the scroll position is outside the boundary, on a tablet/mobile device.
	 * @return true if the position is outside the boundary
	 * @since 6.5.0
	 */
	public boolean isOutOfBound() {
		return _outBound;
	}
}
