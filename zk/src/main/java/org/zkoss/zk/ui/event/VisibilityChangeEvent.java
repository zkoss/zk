/* VisibilityChangeEvent.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		2012/11/21 PM 5:22:32 , Created by Vincent
}}IS_NOTE

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;

/**
 * The event sent when the visibility state of the browser page or tab changes,
 * as reported by the <a href="https://www.w3.org/TR/page-visibility/">Page Visibility API</a>.
 *
 * <p>
 * The client sends this event only if a component listens to it. It is posted
 * to every root component, so listen to it on a root component, such as with
 * an onVisibilityChange attribute in ZUML or an event listener.
 * 
 * @author Vincent
 * @since 6.5.1
 */
public class VisibilityChangeEvent extends Event {

	private static final long serialVersionUID = 20121121172232L;
	private final boolean _hidden;
	private final String _visibleState;

	/**
	 * Constructs an event to hold the current page's visibility state.
	 *
	 * <p>Note: {@link #getTarget} returns null, which means it is a broadcast
	 * event.
	 * @param name the event name, usually {@link Events#ON_VISIBILITY_CHANGE}
	 * @param hidden whether the page is hidden
	 * @param visibleState the visibility state, such as "visible" or "hidden"
	 */
	public VisibilityChangeEvent(String name, boolean hidden, String visibleState) {
		super(name, null);
		_hidden = hidden;
		_visibleState = visibleState;
	}

	/**
	 * Converts an AU request to a visibility change event.
	 * @param request the AU request sent from the client
	 * @return the visibility change event
	 */
	public static final VisibilityChangeEvent getVisibilityChangeEvent(AuRequest request) {
		Map<String, Object> data = request.getData();
		return new VisibilityChangeEvent(request.getCommand(), (Boolean) data.get("hidden"),
				(String) data.get("visibilityState"));
	}

	/**
	 * Returns the current page's visibility state ({@code document.visibilityState}),
	 * such as "visible" or "hidden".
	 * <p>
	 * Refer to the <a href="https://www.w3.org/TR/page-visibility/">Page
	 * Visibility API</a> for more information.
	 * @return the visibility state, such as "visible" or "hidden"
	 */
	public String getVisibilityState() {
		return _visibleState;
	}

	/**
	 * Returns whether the current page is hidden ({@code document.hidden}).
	 * <p>
	 * Refer to the <a href="https://www.w3.org/TR/page-visibility/">Page
	 * Visibility API</a> for more information.
	 * @return true if the page is hidden
	 */
	public boolean isHidden() {
		return _hidden;
	}
}
