/* EventThreadSuspend.java

	Purpose:
		
	Description:
		
	History:
		Tue May  2 20:53:27     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.ui.Component;

/**
 * A listener notified when an event processing thread is about to be suspended,
 * and after it has been suspended.
 *
 * <p>It is called only if the event processing thread is enabled
 * ({@link org.zkoss.zk.ui.util.Configuration#isEventThreadEnabled}, disabled by default),
 * since only an event processing thread can be suspended.
 *
 * <p>How this interface is used:
 * <ol>
 * <li>First, you specify a class that implements this interface
 * in WEB-INF/zk.xml as a listener ({@code <listener><listener-class>}).
 * </li>
 * <li>Then, an instance of the specified class is constructed and
 * {@link #beforeSuspend}
 * is invoked before the thread is suspended.
 * If {@link #beforeSuspend} throws an exception, the thread is not
 * suspended.</li>
 * </ol>
 * 
 * @author tomyeh
 */
public interface EventThreadSuspend {
	/** Called before the event processing thread is suspended.
	 * It is called in the context of the event processing thread.
	 *
	 * <p>To disable the suspend/resume feature, or
	 * to limit the number of suspended threads, throw
	 * an exception to prevent the event thread from being suspended.
	 *
	 * @param comp the component that the event targets
	 * @param evt the event being processed
	 * @param obj the object that {@link org.zkoss.zk.ui.Executions#wait}
	 * is called with.
	 * @exception Exception to prevent the thread from being suspended.
	 */
	public void beforeSuspend(Component comp, Event evt, Object obj) throws Exception;

	/** Called in the servlet thread after the event processing thread has been
	 * suspended.
	 *
	 * <p>Unlike {@link #beforeSuspend}, any exception thrown by this method
	 * is simply logged and ignored.
	 * @param comp the component that the event targets
	 * @param evt the event being processed by the suspended thread
	 * @exception Exception any error, which is logged and ignored
	 */
	public void afterSuspend(Component comp, Event evt) throws Exception;
}
