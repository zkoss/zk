/* SwipeEvent.java

	Purpose:
		
	Description:
		
	History:
		Jul 25, 2012 10:02:15 AM , Created by vincentjian

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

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
 * Represents an event sent when the user swipes on a component, with
 * the displacement, duration and direction of the swipe.
 * @author vincentjian
 * @since 6.5.0
 */
public class SwipeEvent extends Event {
	private int _swipeX, _swipeY, _swipeTime;
	private String _swipeDir;

	/** Converts an AU request to a swipe event.
	 * @param request the AU request sent from the client
	 * @return the swipe event; its direction is an empty string if the request has none
	 */
	public static final SwipeEvent getSwipeEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		Object dir = data.get("dir");
		String swipeDir = dir == null ? "" : (String) dir;

		return new SwipeEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "dispX", 0),
				AuRequests.getInt(data, "dispY", 0), AuRequests.getInt(data, "dispT", 0), swipeDir);
	}

	/** Constructs a swipe event.
	 * @param name the event name, usually {@link Events#ON_SWIPE}
	 * @param target the component being swiped
	 * @param swipeX the horizontal displacement of the swipe, in pixels
	 * @param swipeY the vertical displacement of the swipe, in pixels
	 * @param swipeTime the duration of the swipe, in milliseconds
	 * @param swipeDir the direction of the swipe: "left", "right", "up" or "down"
	 */
	public SwipeEvent(String name, Component target, int swipeX, int swipeY, int swipeTime, String swipeDir) {
		super(name, target);
		_swipeX = swipeX;
		_swipeY = swipeY;
		_swipeTime = swipeTime;
		_swipeDir = swipeDir;
	}

	/**
	 * Returns the horizontal swipe displacement relevant to the component.
	 * @return the horizontal displacement, in pixels
	 */
	public int getSwipeX() {
		return _swipeX;
	}

	/**
	 * Returns the vertical swipe displacement relevant to the component.
	 * @return the vertical displacement, in pixels
	 */
	public int getSwipeY() {
		return _swipeY;
	}

	/**
	 * Returns the swipe duration, in milliseconds.
	 * @return the duration, in milliseconds
	 */
	public int getSwipeDuration() {
		return _swipeTime;
	}

	/**
	 * Returns the swipe direction: "left", "right", "up" or "down";
	 * an empty string if not available.
	 * @return the direction, or an empty string if not available
	 */
	public String getSwipeDirection() {
		return _swipeDir;
	}
}
