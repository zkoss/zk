/* EventQueue.java

	Purpose:
		
	Description:
		
	History:
		Fri May  2 15:35:25     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

/**
 * An event queue: a many-to-many channel to publish events and to subscribe
 * event listeners ({@link EventListener}).
 * Use {@link EventQueues} to look up a queue by name and scope.
 *
 * <h2 id="async_sync">Asynchronous and Synchronous Event Listeners</h2>
 *
 * <p>There are two kinds of event listeners: synchronous and asynchronous.
 * A synchronous listener works the same as a normal event listener
 * (a listener registered to a component with {@link org.zkoss.zk.ui.Component#addEventListener}).
 * Synchronous listeners are executed one by one: no two event listeners of the same desktop
 * run at the same time.
 * In addition, a synchronous listener is invoked in an execution (i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} never null),
 * so it can manipulate the components of the current execution.
 * <p>On the other hand, an asynchronous listener is executed asynchronously
 * in another thread.
 * It can <i>not</i> access the components of any desktop, and
 * there is no current execution ({@link org.zkoss.zk.ui.Executions#getCurrent} is null).
 * However, it makes the application more responsive when
 * executing a long operation. A typical use is to execute the long operation
 * in an asynchronous listener, so that other events can be processed
 * concurrently.
 * @author tomyeh
 * @since 5.0.0
 */
public interface EventQueue<T extends Event> {
	/** Publishes an event to the queue.
	 *
	 * <p>If the scope of the event queue is desktop or group,
	 * this method must be called within an activated execution
	 * (i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} not null),
	 * or in an asynchronous listener (see {@link EventQueue}).
	 *
	 * <p>On the other hand, if the scope is session or application,
	 * it can be called without a current execution, such as in a working thread.
	 *
	 * @param event the event to publish.<br>
	 * Notice that all subscribers receive the event, whatever
	 * the event's name and target are.<br>
	 * You can publish an anonymous event by
	 * {@code publish(new Event("", null, data))}.
	 * @exception IllegalStateException if this is a {@link EventQueues#DESKTOP}
	 * or {@link EventQueues#GROUP} event queue, and this method is called
	 * neither within an activated execution nor in an asynchronous listener,
	 * such as in a working thread that the application starts.
	 */
	public void publish(T event);

	/** Subscribes a synchronous listener to this queue.
	 * It is the same as {@code subscribe(listener, false)}
	 * ({@link #subscribe(EventListener,boolean)}).
	 *
	 * <p>Note: this method must be called within an activated execution
	 * (i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} not null),
	 * whatever the scope of the event queue is.
	 *
	 * <p>Note: the listener can access the component associated with the event
	 * ({@link Event#getTarget}) only if this is a {@link EventQueues#DESKTOP}
	 * event queue.
	 *
	 * <p>An event listener can be subscribed multiple times, and
	 * it is then invoked multiple times when an event is published.
	 *
	 * <p>Even if this is a {@link EventQueues#GROUP}, {@link EventQueues#SESSION},
	 * or {@link EventQueues#APPLICATION} event queue,
	 * the listener is subscribed for the current desktop only, i.e.,
	 * it can access only the components of the subscribing desktop.
	 * To use the same listener to manipulate multiple desktops,
	 * subscribe it in each of them when the corresponding
	 * execution is available.
	 * @param listener the synchronous listener
	 * @see #subscribe(EventListener,EventListener)
	 * @see #subscribe(EventListener,boolean)
	 */
	public void subscribe(EventListener<T> listener);

	/** Subscribes an asynchronous listener with a callback to this event queue.
	 * The asynchronous listener is executed in a working thread,
	 * and the callback listener is then invoked like a normal (synchronous) listener.
	 * Refer to <a href="#async_sync">Asynchronous and Synchronous Event Listeners</a> for details.
	 * <p>For example, to run a long operation without blocking other events,
	 * and to show the result when it is done:
	 * <pre>{@code
	 * final String queueName = "workingQueue" + UUID.randomUUID();
	 * final EventQueue<Event> eventQueue = EventQueues.lookup(queueName);
	 * eventQueue.subscribe(event -> Threads.sleep(2000), // asynchronous: the long operation
	 *     event -> { // callback: runs in an execution, so it can update components
	 *         status.setValue("finished");
	 *         Clients.clearBusy();
	 *         EventQueues.remove(queueName);
	 *     });
	 * status.setValue("started");
	 * Clients.showBusy("please wait for 2 seconds");
	 * eventQueue.publish(new Event("onStart")); // kick off the long operation
	 * }</pre>
	 *
	 * <p>Notice that, though an asynchronous listener cannot access
	 * the desktop and has no current execution, it can invoke
	 * {@link #publish} to publish events. Refer to
	 * the example in {@link #subscribe(EventListener,boolean)}.
	 *
	 * @param listener the asynchronous listener to invoke when an event
	 * is received
	 * @param callback the callback listener, which is invoked after
	 * the asynchronous listener has been invoked.
	 * Unlike the asynchronous listener, the callback listener works
	 * like a normal listener: it can access the current execution
	 * and update the desktop.<br>
	 * <b>Version Difference</b>: since 5.0.8, the event argument is the same
	 * as the one passed to {@code listener}. In prior versions,
	 * it is always null for the callback listener.
	 * @see #subscribe(EventListener)
	 * @see #subscribe(EventListener,boolean)
	 */
	public void subscribe(EventListener<T> listener, EventListener<T> callback);

	/** Subscribes a synchronous or asynchronous listener to this event queue.
	 * A synchronous listener works the same as a normal event listener,
	 * while an asynchronous listener is executed asynchronously in a working thread.
	 * Refer to <a href="#async_sync">Asynchronous and Synchronous Event Listeners</a> for details.
	 * <p>Synchronous listeners are used the same way as normal event listeners.
	 * The following example uses an asynchronous listener to execute a long operation,
	 * and a synchronous listener to update the desktop; they communicate
	 * through events published to the same queue.
	 * (Alternatively, use a callback; see
	 * {@link #subscribe(EventListener,EventListener)}.)
	 * <pre>{@code
	 * final String queueName = "workingQueue" + UUID.randomUUID();
	 * final EventQueue<Event> eventQueue = EventQueues.lookup(queueName);
	 * eventQueue.subscribe(event -> { // asynchronous: no execution, no component access
	 *     if ("onStart".equals(event.getName())) {
	 *         Threads.sleep(2000); // the long operation
	 *         eventQueue.publish(new Event("onFinish")); // notify it is done
	 *     }
	 * }, true);
	 * eventQueue.subscribe(event -> { // synchronous: updates the components
	 *     if ("onFinish".equals(event.getName())) {
	 *         status.setValue("finished");
	 *         Clients.clearBusy();
	 *         EventQueues.remove(queueName);
	 *     }
	 * });
	 * Clients.showBusy("please wait for 2 seconds");
	 * eventQueue.publish(new Event("onStart")); // kick off the long operation
	 * }</pre>
	 * <p>An asynchronous event listener requires server push
	 * ({@link org.zkoss.zk.ui.sys.ServerPush}), which is enabled automatically.
	 * <p>To show a busy message that covers only a portion of the desktop,
	 * use {@link org.zkoss.zk.ui.util.Clients#showBusy(org.zkoss.zk.ui.Component,String)}.
	 * <p>Note: this method must be called within an activated execution,
	 * i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} not null.
	 * <p>An event listener can be subscribed multiple times, and
	 * it is then invoked multiple times when an event is published.
	 *
	 * <p>Even if this is an application-level or session-level event queue,
	 * the listener is subscribed for the current desktop only.
	 * To use the same listener for multiple desktops,
	 * subscribe it in each of them when the corresponding
	 * execution is available.
	 * @param listener the listener
	 * @param async whether the listener is asynchronous
	 * @see #subscribe(EventListener)
	 * @see #subscribe(EventListener, EventListener)
	 */
	public void subscribe(EventListener<T> listener, boolean async);

	/** Unsubscribes a listener from the queue.
	 *
	 * <p>Note: this method must be called within an activated execution,
	 * i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} not null.
	 *
	 * <p>Notice that this method unsubscribes only the listener
	 * subscribed for the current desktop. It doesn't check the listeners
	 * of other desktops, even if this is an application-level or
	 * session-level event queue.
	 *
	 * @param listener the listener to unsubscribe
	 * @return true if the listener was subscribed.
	 */
	public boolean unsubscribe(EventListener<T> listener);

	/** Returns whether an event listener is subscribed.
	 * <p>Notice that this method checks only the listeners
	 * subscribed for the current desktop. It doesn't check the listeners
	 * of other desktops, even if this is an application-level or
	 * session-level event queue.
	 * @param listener the listener to check
	 * @return true if the listener is subscribed for the current desktop
	 */
	public boolean isSubscribed(EventListener<T> listener);

	/** Closes the event queue.
	 * Once closed, the application cannot use any of its methods.
	 * <p>Don't call this method directly; it is called internally.
	 * Use {@link EventQueues#remove} instead.
	 */
	public void close();

	/** Returns whether this event queue is closed.
	 * @return true if this event queue is closed
	 * @see #close
	 * @since 5.0.6
	 */
	public boolean isClose();
}
