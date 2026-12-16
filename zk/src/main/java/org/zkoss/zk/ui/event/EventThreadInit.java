/* EventThreadInit.java

	Purpose:
		
	Description:
		
	History:
		Thu Jul 28 19:17:40     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.ui.Component;

/**
 * A listener to initialize the thread that processes an event, before the event is processed.
 *
 * <p>How this interface is used:
 * <ol>
 * <li>First, you specify a class that implements this interface
 * in WEB-INF/zk.xml as a listener ({@code <listener><listener-class>}).
 * </li>
 * <li>Then, every time the engine (in the servlet thread) is about to process
 * an event, it creates a new instance of the specified class, invokes
 * {@link #prepare}, and then passes it to the event processing thread.</li>
 * <li>After the event processing thread is resumed, it invokes {@link #init}
 * to do the initialization.</li>
 * </ol>
 *
 * <p>In other words, {@link #prepare} is called in the servlet thread, while
 * {@link #init} is called in the event processing thread.
 * Therefore, the typical use is to retrieve thread-relevant information in
 * {@link #prepare}, and then
 * apply it in the event processing thread when {@link #init} is called.
 * If the event processing thread is disabled (the default; see
 * {@link org.zkoss.zk.ui.util.Configuration#isEventThreadEnabled}),
 * both are called in the servlet thread.
 *
 * @author tomyeh
 */
public interface EventThreadInit {
	/** Prepares the initialization in the servlet thread.
	 *
	 * <p>It is invoked in the servlet thread (and before {@link #init}).
	 * Thus, you can NOT manipulate the desktop in this method.
	 *
	 * <p>If this method throws an exception, it aborts the execution
	 * and shows an error message to the end user (unless the error is cleaned
	 * up by {@link EventThreadCleanup#cleanup}).
	 * Note: if the event processing thread is enabled,
	 * {@link EventThreadCleanup#cleanup} is not called if an exception is
	 * thrown in this method. If it is disabled (the default),
	 * {@link EventThreadCleanup#cleanup} is called with the exception in its
	 * {@code errs} list and can remove it to suppress the error.
	 *
	 * <p>Besides throwing an exception, you can prevent an event
	 * from being processed by returning false in {@link #init}.
	 * The event is then ignored silently.
	 * @param comp the component that the event targets
	 * @param event the event to process
	 * @exception Exception to abort the execution
	 */
	public void prepare(Component comp, Event event) throws Exception;

	/** Initializes the event processing thread before processing the event.
	 *
	 * <p>The simplest form is
	 * {@code boolean init(Component c, Event e) {return true;}}
	 *
	 * <p>Unlike {@link #prepare}, it is invoked in the event processing
	 * thread (and after {@link #prepare}).
	 * Thus, you can manipulate the desktop in this method such as
	 * creating a component.
	 *
	 * <p>To prevent an event from being processed, return
	 * false in this method.
	 * For example, you might create a highlighted window and return false
	 * to keep the user from proceeding when the system is too busy.
	 *
	 * <p>If the use of the event thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#isEventThreadEnabled}
	 * returns false), this method is also invoked in the servlet thread.
	 *
	 * <p>If this method throws an exception, it aborts the execution
	 * and shows an error message to the end user (unless the error is cleaned
	 * up by {@link org.zkoss.zk.ui.event.EventThreadCleanup#cleanup}).
	 *
	 * @param comp the component that the event targets
	 * @param event the event to process
	 * @exception Exception to abort the execution
	 * @return whether it is initialized successfully.
	 * If false is returned, the event is ignored, i.e., no event
	 * handler/listener will be invoked.
	 */
	public boolean init(Component comp, Event event) throws Exception;
}
