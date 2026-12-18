/* Deferrable.java

	Purpose:
		
	Description:
		
	History:
		Fri May  4 15:55:53     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

/**
 * Implemented by an {@link EventListener} to denote whether the event
 * for the listener can be deferred.
 *
 * <p>By default (without implementing {@link Deferrable}), the event is
 * sent to the server immediately when it is triggered at the client.
 *
 * <p>To make a listener deferrable, implement {@link Deferrable}
 * and return true from {@link #isDeferrable}.
 * Then, the event is not sent until another non-deferrable
 * event is about to be sent to the server.
 *
 * <p>Deferrable events improve performance by minimizing
 * the traffic between the clients and the server.
 * They are usually used
 * for event listeners that maintain the application state, rather
 * than generate visual responses.
 *
 * @author tomyeh
 * @see EventListener
 */
public interface Deferrable {
	/** Returns whether the event can be deferred for this listener.
	 * Returning false is the same as not implementing this
	 * interface at all.
	 * @return true if the event can be deferred
	 */
	public boolean isDeferrable();
}
