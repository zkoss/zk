/* EventListener.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 22 16:06:46     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

/**
 * An event listener that is notified when an event occurs, once it is
 * registered with {@link org.zkoss.zk.ui.Component#addEventListener}.
 *
 * <p>If an event listener also implements {@link Deferrable}
 * and {@link Deferrable#isDeferrable} returns true, the event
 * for the listener is NOT sent to the server immediately when it
 * is fired at the client. Such a listener is called a deferrable event listener.
 * It improves performance, since the deferred events are
 * packed together and sent to the server at once. It is usually used
 * for event listeners that maintain the application state, rather
 * than generate visual responses.
 *
 * <p>By default (i.e., if {@link Deferrable} is not implemented), the event
 * listener is not deferrable. It is then called an ASAP event listener.
 *
 * <p>By default, the event listener is invoked after the event handler declared
 * in a ZUML page (i.e., the onXxx attribute).
 * To invoke a listener before the ZUML event handler,
 * register it with a priority of 1000 or higher
 * (with {@link org.zkoss.zk.ui.Component#addEventListener(int, String, EventListener)}).
 * @author tomyeh
 * @see Deferrable
 * @see SerializableEventListener
 */
public interface EventListener<T extends Event> {
	/** Notifies this listener that an event occurs.
	 * To receive events, register the listener first with
	 * {@link org.zkoss.zk.ui.Component#addEventListener} or
	 * {@link org.zkoss.zk.ui.Page#addEventListener}.
	 *
	 * <p>To forward the event to another component,
	 * use {@link Events#sendEvent}.
	 * @param event the event that occurs
	 * @exception Exception if any error occurs while handling the event
	 */
	public void onEvent(T event) throws Exception;
}
