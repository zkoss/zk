/* GlobalCommandEvent.java

	Purpose:
		
	Description:
		
	History:
		2012/1/31 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.util.Map;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;

/**
 * The event, named {@code onGlobalCommand}, that carries a global command to the binders
 * listening to an event queue, which then execute their
 * {@link org.zkoss.bind.annotation.GlobalCommand &#64;GlobalCommand} methods of that name.
 * A global-command binding and
 * {@link BindUtils#postGlobalCommand(String, String, String, Map)} publish it.
 * @author dennis
 * @since 6.0.1
 */
public class GlobalCommandEvent extends Event {
	private static final long serialVersionUID = 201109091736L;
	String _command;
	Map<String, Object> _args;
	Event _evt;

	/**
	 * Creates the event with no trigger event.
	 * @param comp the target component, or {@code null}
	 * @param command the global command name
	 * @param args the arguments of the command, or {@code null}
	 */
	public GlobalCommandEvent(Component comp, String command, Map<String, Object> args) {
		this(comp, command, args, null);
	}

	/**
	 * Creates the event.
	 * @param comp the target component, or {@code null}
	 * @param command the global command name
	 * @param args the arguments of the command, or {@code null}
	 * @param evt the event that triggered the global command, or {@code null}
	 */
	public GlobalCommandEvent(Component comp, String command, Map<String, Object> args, Event evt) {
		super("onGlobalCommand", comp);
		this._command = command;
		this._args = args;
		this._evt = evt;
	}

	/**
	 * Returns the global command name.
	 * @return the command name
	 */
	public String getCommand() {
		return _command;
	}

	/**
	 * Returns the arguments of the global command.
	 * @return the arguments, or {@code null} if none
	 */
	public Map<String, Object> getArgs() {
		return _args;
	}

	/**
	 * Returns the event that triggered the global command, such as the {@code onClick} of a
	 * global-command binding.
	 * @return the trigger event, or {@code null} if none, as when the command is posted by
	 * {@link BindUtils#postGlobalCommand(String, String, String, Map)}
	 * @since 9.6.4
	 */
	public Event getTriggerEvent() {
		return _evt;
	}
}
