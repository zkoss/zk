/* URIEvent.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug  7 09:19:15     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;

/**
 * The URI update event used with {@code onURIChange},
 * sent when the user changes the URI associated with a component.
 * Currently it is supported only by the ZUL
 * iframe component (and only if the iframe contains a ZK page).
 *
 * <p>A typical use of this event is to support better bookmarking
 * for a page containing an iframe.
 *
 * <p>Unlike {@link BookmarkEvent}, this event is sent to the component
 * (iframe) directly.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public class URIEvent extends Event {
	private final String _uri;

	/** Converts an AU request to a URI event.
	 * If the URI starts with the context path, the context path is removed.
	 * @param request the AU request sent from the client
	 * @return the URI event, with the context path removed from the URI
	 * if it starts with it
	 * @since 5.0.0
	 */
	public static final URIEvent getURIEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		String uri = (String) data.get("");
		int urilen = uri.length();
		if (urilen > 0 && uri.charAt(0) == '/') {
			//Convert URL to URI if starting with the context path
			String ctx = Executions.getCurrent().getContextPath();
			int ctxlen = ctx != null ? ctx.length() : 0;
			if (ctxlen > 0 && !"/".equals(ctx)) {
				if (ctx.charAt(0) != '/') { //just in case
					ctx = '/' + ctx;
					++ctxlen;
				}
				if (uri.startsWith(ctx) && (urilen == ctxlen || uri.charAt(ctxlen) == '/'))
					uri = uri.substring(ctxlen);
			}
		}

		return new URIEvent(request.getCommand(), request.getComponent(), uri);
	}

	/** Constructs a URI update event.
	 * @param name the event name, usually {@link Events#ON_URI_CHANGE}
	 * @param target the component to receive the event.
	 * @param uri the URI; null is treated as an empty string. Note: it doesn't
	 * include the context path unless it starts with a protocol (such as {@code http://}).
	 */
	public URIEvent(String name, Component target, String uri) {
		super(name, target);
		_uri = uri != null ? uri : "";
	}

	/** Returns the URI (never null).
	 * Notice that it does not include the context path, unless
	 * it starts with a protocol (such as {@code http://}).
	 * @return the URI, never null
	 */
	public String getURI() {
		return _uri;
	}
}
