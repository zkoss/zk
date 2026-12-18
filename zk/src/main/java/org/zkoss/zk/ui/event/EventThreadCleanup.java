/* EventThreadCleanup.java

	Purpose:
		
	Description:
		
	History:
		Mon Mar  6 23:18:09     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.List;

import org.zkoss.zk.ui.Component;

/**
 * A listener to clean up the thread that processed an event, after the event is processed.
 *
 * <p>How this interface is used:
 * <ol>
 * <li>First, you specify a class that implements this interface
 * in WEB-INF/zk.xml as a listener ({@code <listener><listener-class>}).
 * </li>
 * <li>Then, an instance of the specified class is constructed and {@link #cleanup}
 * is invoked when the event processing thread has processed an event,
 * and then {@link #complete} of the same instance is called in the servlet
 * thread.</li>
 * </ol>
 *
 * <p>Thus, the typical use is to clean up unclosed transactions
 * when {@link #cleanup} is called.
 * 
 * @author tomyeh
 */
public interface EventThreadCleanup {
	/** Cleans up the event processing thread.
	 * It is called after the event processing thread has processed an event.
	 *
	 * <p>If this method throws an exception and errs is empty, the exception is
	 * propagated back to the servlet thread and then reported to the user.
	 *
	 * <p>Note: {@link #cleanup} is called first in the event processing thread,
	 * and then {@link #complete} is called in the servlet thread.
	 * Note: {@link #complete} of an {@link EventThreadCleanup} instance is called
	 * only if {@link #cleanup} called against the same instance
	 * didn't throw any exception.
	 *
	 * <p>If the use of the event thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#isEventThreadEnabled}
	 * returns false), this method is also invoked in the servlet thread.
	 *
	 * @param comp the component that the event targets
	 * @param evt the event that was processed
	 * @param errs a list of exceptions (java.lang.Throwable) if any exception
	 * occurred before this method is called, or null if no exception at all.
	 * Note: you can manipulate the list directly to add or clean up exceptions.
	 * For example, if the errors have been handled, you can call errs.clear()
	 * so that no error message is displayed at the client.
	 * @exception Exception if the cleanup fails
	 */
	public void cleanup(Component comp, Event evt, List<Throwable> errs) throws Exception;

	/** Called in the servlet thread to clean up.
	 * It is called after {@link #cleanup} is called.
	 *
	 * <p>Note: {@link #cleanup} is called first in the event processing thread,
	 * and then {@link #complete} is called in the servlet thread.
	 * @param comp the component that the event targets
	 * @param evt the event that was processed
	 * @exception Exception if the cleanup fails
	 */
	public void complete(Component comp, Event evt) throws Exception;
}
