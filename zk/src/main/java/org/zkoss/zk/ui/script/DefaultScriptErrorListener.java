/* DefaultScriptErrorListener.java
	Purpose:

	Description:

	History:
		Tue June 29 18:09:07 CST 2021, Created by jameschu

Copyright (C) 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.script;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.ScriptErrorEvent;

/**
 * The default event listener for handling client JavaScript errors.
 * It is registered with each page for the onScriptError event through the library
 * property <code>org.zkoss.ui.script.ScriptErrorListener.class</code>
 * (set in ZK's config.xml), and it only logs the error message and stack
 * trace at the error level.
 * To handle the errors differently, set that library property to another
 * class that implements {@link EventListener}.
 * @author jameschu
 */
public class DefaultScriptErrorListener implements EventListener<ScriptErrorEvent>, java.io.Serializable {
	private static final long serialVersionUID = 20210629180907L;
	private static final Logger log = LoggerFactory.getLogger(DefaultScriptErrorListener.class);

	/**
	 * Logs the message and the stack trace carried by the event.
	 * @param event the event of a JavaScript error reported by the client
	 * @throws Exception never thrown by this implementation
	 */
	@Override
	public void onEvent(ScriptErrorEvent event) throws Exception {
		log.error("Clients.evalJavascript error! message: " + event.getMessage() + ", stack: " + event.getStack());
	}
}
