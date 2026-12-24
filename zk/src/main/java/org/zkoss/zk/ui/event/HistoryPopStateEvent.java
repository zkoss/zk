/* HistoryPopStateEvent.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul 26 11:22:24 CST 2017, Created by rudyhuang

Copyright (C) 2017 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;

/** The history pop state event used with {@code onHistoryPopState},
 * sent when the browser fires {@code popstate} while it stays on the same desktop,
 * such as when the user presses BACK or FORWARD to move between history entries.
 * It reports the state of the entry moved to, as given to
 * {@link org.zkoss.zk.ui.Desktop#pushHistoryState} or
 * {@link org.zkoss.zk.ui.Desktop#replaceHistoryState}, or null;
 * calling those two methods does not send this event.
 *
 * <p>All root components of all pages of the desktop
 * receive this event.
 *
 * @author rudyhuang
 * @since 8.5.0
 */
public class HistoryPopStateEvent extends Event {
	private final Object _state;
	private final String _url;

	/**
	 * Converts an AU request to a history pop state event.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 */
	public static HistoryPopStateEvent getHistoryPopStateEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new HistoryPopStateEvent(
				request.getCommand(),
				data.get("state"),
				(String) data.get("url")
		);
	}

	/** Constructs a history pop state event without a URL.
	 * It is broadcast to all root components.
	 * @param name the event name, usually {@link Events#ON_HISTORY_POP_STATE}
	 * @param state the state object of the history entry
	 */
	public HistoryPopStateEvent(String name, Object state) {
		this(name, state, null);
	}

	/** Constructs a history pop state event.
	 * It is broadcast to all root components.
	 * @param name the event name, usually {@link Events#ON_HISTORY_POP_STATE}
	 * @param state the state object of the history entry
	 * @param url the URL of the history entry, or null
	 */
	public HistoryPopStateEvent(String name, Object state, String url) {
		super(name);
		this._state = state;
		this._url = url;
	}

	/**
	 * Returns the state object of the history entry.
	 * @return the state object.
	 */
	public Object getState() {
		return _state;
	}

	/**
	 * Returns the URL of the history entry.
	 * @return the URL, or null if not available.
	 */
	public String getUrl() {
		return _url;
	}
}
