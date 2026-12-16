/* ScriptErrorEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 2 12:00:24 CST 2021, Created by jameschu

Copyright (C) 2017 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;

/**
 * A script error event used with {@code onScriptError}, sent when the JavaScript
 * code evaluated by {@link org.zkoss.zk.ui.util.Clients#evalJavaScript} throws an error
 * at the client, so the error can be handled at the server.
 *
 * <p>It is sent only if the library property
 * {@link org.zkoss.zk.ui.sys.Attributes#CLIENT_SCRIPT_ERROR_LISTENER_CLASS} names
 * an {@link EventListener} class; ZK adds an instance of that class to each page
 * as the listener of this event. The target of the event is an internal placeholder
 * component that is not attached to any page.
 *
 * @author jameschu
 * @since 9.6.0
 */
public class ScriptErrorEvent extends Event {
	private final String _message;
	private final String _stack;
	private static Component _dummyTarget;

	/** Constructs a script error event.
	 * @param name the event name, usually {@link Events#ON_SCRIPT_ERROR}
	 * @param target the target component
	 * @param message the error message
	 * @param stack the stack trace of the error at the client
	 */
	public ScriptErrorEvent(String name, Component target, String message, String stack) {
		super(name, target);
		this._message = message;
		this._stack = stack;
	}

	private static Component initDummyTarget() {
		if (_dummyTarget == null)
			_dummyTarget = new AbstractComponent();
		return _dummyTarget;
	}

	/**
	 * Converts an AU request to a script error event.
	 * @param request the AU request sent from the client
	 * @return the script error event converted from the request
	 */
	public static final ScriptErrorEvent getScriptErrorEvent(AuRequest request) {
		Map<String, Object> data = request.getData();
		return new ScriptErrorEvent(request.getCommand(), initDummyTarget(), (String) data.get("message"), (String) data.get("stack"));
	}

	/** Returns the JavaScript stack trace of the error.
	 * @return the stack trace of the error
	 */
	public String getStack() {
		return _stack;
	}

	/** Returns the JavaScript error message.
	 * @return the error message
	 */
	public String getMessage() {
		return _message;
	}
}
