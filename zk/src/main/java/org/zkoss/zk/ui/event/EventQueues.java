/* EventQueues.java

	Purpose:
		
	Description:
		
	History:
		Fri May  2 15:30:36     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.event.impl.EventQueueProvider;
import org.zkoss.zk.ui.event.impl.EventQueueProviderImpl;

/**
 * Utilities to look up and remove event queues ({@link EventQueue}).
 *
 * <p>An event queue is a named channel through which components, composers and view
 * models that do not refer to each other communicate: one side publishes events
 * ({@link EventQueue#publish}), and every subscribed listener ({@link EventQueue#subscribe})
 * receives them. The scope of a queue decides who shares it:
 * <ul>
 * <li>{@link #DESKTOP}: the same desktop (the default of {@link #lookup(String)});</li>
 * <li>{@link #GROUP}: the desktops of the same browser window, such as iframes (ZK EE);</li>
 * <li>{@link #SESSION}: all desktops of the same session;</li>
 * <li>{@link #APPLICATION}: all desktops of the same Web application.</li>
 * </ul>
 *
 * <p>For example, the composer of an included page publishes an event, and the
 * composer of the including page subscribes to the same desktop-scoped queue:
 * <pre><code>
 * // the subscriber
 * EventQueue&lt;Event&gt; queue = EventQueues.lookup("testq", EventQueues.DESKTOP, true);
 * queue.subscribe(event -&gt; updateIncludeSrc());
 *
 * // the publisher
 * &#64;Listen("onClick=#inBtn")
 * public void inBtnClick() {
 *     EventQueues.lookup("testq", EventQueues.DESKTOP, true).publish(new Event("test"));
 * }
 * </code></pre>
 * <p>Looking up the queue with {@link #APPLICATION} instead, as in
 * {@code EventQueues.lookup(name, EventQueues.APPLICATION, true)}, delivers the events to
 * the subscribers of every desktop of the application, through server push.
 *
 * <h2>Customization</h2>
 *
 * <p>The implementation of {@link EventQueue}, and even the scopes,
 * are customizable. To customize, specify the name of a class implementing
 * {@link EventQueueProvider} in the library property called
 * {@code org.zkoss.zk.ui.event.EventQueueProvider.class}.
 * For example, you can use JMS to let the queue communicate
 * with applications running in other JVMs.
 * @author tomyeh
 * @since 5.0.0
 */
public class EventQueues {
	/** Represents the event queue in the desktop scope.
	 * In other words, the events published to this kind of queue
	 * are delivered only within the same desktop.
	 */
	public static final String DESKTOP = "desktop";
	/** Represents the event queue in the group scope: a group of desktops that belong
	 * to the same browser window. Such a group is formed if iframes or framesets are used.
	 * <p>Unlike {@link #APPLICATION} and {@link #SESSION}, it does NOT require
	 * server push, so there is no such overhead.
	 * However, it cannot communicate with desktops in other top-level
	 * browser windows or tabs. Since ZK cannot detect whether two desktops
	 * (of the same session) belong to the same top-level browser window, the developer
	 * has to ensure it.
	 * <p>Some portal containers, such as Liferay, also form a group of desktops
	 * (they all belong to the same browser window). Notice that
	 * {@code org.zkoss.zkmax.zul.Portallayout} is a component, and it doesn't create
	 * another desktop, unless an iframe is used as its content.
	 * <p>Note: this feature requires ZK EE.
	 * @since 5.0.4
	 */
	public static final String GROUP = "group";
	/** Represents the event queue in the application scope.
	 * In other words, the events published to this kind of queue
	 * are delivered to every subscribed desktop of the same application.
	 * <p>Notice that subscribing to it enables server push
	 * ({@link org.zkoss.zk.ui.sys.ServerPush}) for the subscribing desktop.
	 * <p>Note: the application scope is not shared in a cluster: as the
	 * {@code javax.servlet.ServletContext} documentation states, a context is local to
	 * one JVM. To share information between servers in a distributed environment,
	 * put it in the session scope.
	 */
	public static final String APPLICATION = "application";
	/** Represents the event queue in the session scope.
	 * In other words, the events published to this kind of queue
	 * are delivered to every subscribed desktop of the same session.
	 * <p>Notice that subscribing to it enables server push
	 * ({@link org.zkoss.zk.ui.sys.ServerPush}) for the subscribing desktop.
	 */
	public static final String SESSION = "session";

	/** Returns the event queue with the specified name in the
	 * specified scope.
	 *
	 * <p>There are several kinds of event scopes: {@link #DESKTOP},
	 * {@link #GROUP}, {@link #SESSION}, and {@link #APPLICATION}.
	 *
	 * <p>If the {@link #DESKTOP} scope is specified, the event queue is
	 * associated with the desktop of the current execution.
	 * And, the event queue is gone if the desktop is removed,
	 * or removed manually by {@link #remove}.
	 *
	 * <p>If the {@link #SESSION} or {@link #GROUP} scope is specified,
	 * the event queue is associated with the current session.
	 * And, the event queue is gone if the session is invalidated,
	 * or removed manually by {@link #remove}.
	 *
	 * <p>If the {@link #APPLICATION} scope is specified, the event queue is
	 * associated with the application, and remains until the application
	 * stops or removed manually by {@link #remove}.
	 *
	 * <p>When an execution subscribes to an event queue of {@link #SESSION}
	 * or {@link #APPLICATION}, server push is enabled automatically.
	 * On the other hand, {@link #DESKTOP} and {@link #GROUP} do NOT
	 * require server push (except for an asynchronous listener, see
	 * {@link EventQueue#subscribe(EventListener, boolean)}): they use
	 * AU requests for communication.
	 *
	 * <p>Note: with the built-in providers, the {@link #DESKTOP} and {@link #GROUP}
	 * scopes can be looked up only in an activated execution,
	 * i.e., {@link org.zkoss.zk.ui.Executions#getCurrent} not null,
	 * and the {@link #SESSION} scope only when the current session is available.
	 * To look up a session or application queue without them, use
	 * {@link #lookup(String, Session, boolean)} or {@link #lookup(String, WebApp, boolean)}
	 * instead.
	 *
	 * @param <T> the type of the events handled by the event queue
	 * @param name the queue name.
	 * @param scope the scope of the event queue. Currently,
	 * it supports {@link #DESKTOP}, {@link #GROUP},
	 * {@link #SESSION}, and {@link #APPLICATION}.
	 * Note: {@link #GROUP} requires ZK EE.
	 * @param autoCreate whether to create the event queue if not found.
	 * @return the event queue with the associated name, or null if
	 * not found and autoCreate is false
	 * @see #lookup(String, Session, boolean)
	 * @see #lookup(String, WebApp, boolean)
	 * @exception IllegalStateException if the scope is {@link #DESKTOP} or {@link #GROUP}
	 * and there is no activated execution, or the scope is {@link #SESSION}
	 * and the current session is not available
	 * @exception UnsupportedOperationException if the scope is not supported
	 */
	public static <T extends Event> EventQueue<T> lookup(String name, String scope, boolean autoCreate) {
		return getProvider().lookup(name, scope, autoCreate);
	}

	/** Returns the event queue with the specified name in the
	 * given session (i.e., the session scope).
	 * <p>Unlike {@link #lookup(String, String, boolean)}, this method
	 * can be called without an activated execution.
	 * @param <T> the type of the events handled by the event queue
	 * @param name the queue name
	 * @param sess the session where the event queue is located (i.e.,
	 * the session scope)
	 * @param autoCreate whether to create the event queue if not found
	 * @return the event queue, or null if not found and autoCreate is false
	 * @see #lookup(String, String, boolean)
	 * @see #lookup(String, WebApp, boolean)
	 * @since 5.0.2
	 */
	public static <T extends Event> EventQueue<T> lookup(String name, Session sess, boolean autoCreate) {
		return getProvider().lookup(name, sess, autoCreate);
	}

	/** Returns the event queue with the specified name in the
	 * given application (i.e., the application scope).
	 * <p>Unlike {@link #lookup(String, String, boolean)}, this method
	 * can be called without an activated execution.
	 * @param <T> the type of the events handled by the event queue
	 * @param name the queue name
	 * @param wapp the Web application where the event queue is located (i.e.,
	 * the application scope)
	 * @param autoCreate whether to create the event queue if not found
	 * @return the event queue, or null if not found and autoCreate is false
	 * @see #lookup(String, String, boolean)
	 * @see #lookup(String, Session, boolean)
	 * @since 5.0.2
	 */
	public static <T extends Event> EventQueue<T> lookup(String name, WebApp wapp, boolean autoCreate) {
		return getProvider().lookup(name, wapp, autoCreate);
	}

	/** Returns the desktop-level event queue with the specified name in the current
	 * desktop.
	 * It is a shortcut of {@code lookup(name, DESKTOP, autoCreate)}.
	 * @param <T> the type of the events handled by the event queue
	 * @param name the queue name
	 * @param autoCreate whether to create the event queue if not found
	 * @return the event queue, or null if not found and autoCreate is false
	 */
	public static <T extends Event> EventQueue<T> lookup(String name, boolean autoCreate) {
		return lookup(name, DESKTOP, autoCreate);
	}

	/** Returns the desktop-level event queue with the specified name in the current
	 * desktop, creating it if it does not exist.
	 * It is a shortcut of {@code lookup(name, DESKTOP, true)}.
	 * @param <T> the type of the events handled by the event queue
	 * @param name the queue name
	 * @return the desktop-level event queue with the name, created if not found
	 */
	public static <T extends Event> EventQueue<T> lookup(String name) {
		return lookup(name, DESKTOP, true);
	}

	/** Tests if the specified event queue has been created.
	 * @param name the queue name
	 * @param scope the scope of the event queue; see {@link #lookup(String, String, boolean)}
	 * @return true if the event queue has been created
	 */
	public static boolean exists(String name, String scope) {
		return lookup(name, scope, false) != null;
	}

	/** Tests if the specified event queue has been created
	 * in the current desktop.
	 * It is a shortcut of {@code exists(name, DESKTOP)}.
	 * @param name the queue name
	 * @return true if the event queue has been created in the current desktop
	 */
	public static boolean exists(String name) {
		return lookup(name, false) != null;
	}

	/** Removes the event queue from the current desktop.
	 * It is the same as {@code remove(name, DESKTOP)}.
	 * @param name the queue name.
	 * @return true if it is removed successfully
	 */
	public static boolean remove(String name) {
		return remove(name, DESKTOP);
	}

	/** Removes the event queue of the specified scope.
	 * It must be called in an activated execution.
	 * @param name the queue name.
	 * @param scope the scope of the event queue. Currently,
	 * it supports {@link #DESKTOP}, {@link #GROUP},
	 * {@link #SESSION}, and {@link #APPLICATION}.
	 * Note: {@link #GROUP} requires ZK EE.
	 * @return true if it is removed successfully
	 */
	public static boolean remove(String name, String scope) {
		return getProvider().remove(name, scope);
	}

	/** Removes the event queue of the specified session.
	 * <p>Unlike {@link #remove(String, String)}, this method
	 * can be called without an activated execution.
	 * @param name the queue name.
	 * @param sess the session where the event queue is located (i.e.,
	 * the session scope)
	 * @return true if it is removed successfully
	 * @since 5.0.4
	 */
	public static boolean remove(String name, Session sess) {
		return getProvider().remove(name, sess);
	}

	/** Removes the event queue of the specified application.
	 * <p>Unlike {@link #remove(String, String)}, this method
	 * can be called without an activated execution.
	 * @param name the queue name.
	 * @param wapp the Web application where the event queue is located (i.e.,
	 * the application scope)
	 * @return true if it is removed successfully
	 * @since 5.0.4
	 */
	public static boolean remove(String name, WebApp wapp) {
		return getProvider().remove(name, wapp);
	}

	private static EventQueueProvider getProvider() {
		return ProviderHolder.INSTANCE;
	}

	// The JVM guarantees that the ProviderHolder class will be loaded and initialized
	// in a thread-safe way the first time it is used. This ensures that EventQueueProvider
	// is instantiated only once and in a thread-safe manner. Refer to
	// https://en.wikipedia.org/wiki/Initialization-on-demand_holder_idiom
	private static class ProviderHolder {
		private static final EventQueueProvider INSTANCE = initializeProvider();

		private static EventQueueProvider initializeProvider() {
			EventQueueProvider provider = null;
			String clsnm = Library.getProperty(
					"org.zkoss.zk.ui.event.EventQueueProvider.class");
			if (clsnm == null)
				clsnm = Library.getProperty(
						"org.zkoss.zkmax.ui.EventQueueProvider.class");
			//backward compatible
			if (clsnm != null)
				try {
					final Object o = Classes.newInstanceByThread(clsnm);
					//try zkex first
					if (!(o instanceof EventQueueProvider))
						throw new UiException(
								o.getClass().getName() + " must implement "
										+ EventQueueProvider.class.getName());
					provider = (EventQueueProvider) o;
				} catch (UiException ex) {
					throw ex;
				} catch (Throwable ex) {
					throw UiException.Aide.wrap(ex, "Unable to load " + clsnm);
				}
			if (provider == null)
				provider = new EventQueueProviderImpl();
			return provider;
		}
	}

}
