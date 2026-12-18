/* BindUtils.java

	Purpose:
		
	Description:
		
	History:
		2012/1/31 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.util.Map;

import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.proxy.ViewModelProxyObject;
import org.zkoss.bind.sys.BinderCtrl;
import org.zkoss.lang.Strings;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventQueue;
import org.zkoss.zk.ui.event.EventQueues;

/**
 * Utilities for posting global commands and change notifications to binders from Java code,
 * for example from a view model, a composer or an event listener, when the change does not
 * go through a command with {@link org.zkoss.bind.annotation.NotifyChange &#64;NotifyChange}.
 *
 * <p>A global command or notification reaches the binders that listen to the given event
 * queue; with the default queue name and scope, those of the current desktop that use the
 * default queue. With the desktop scope, the default, the methods must be called in an
 * execution. They do nothing if no binder has
 * created the queue yet.
 *
 * <p>For example, a command posts a global command that the
 * {@link org.zkoss.bind.annotation.GlobalCommand &#64;GlobalCommand} method
 * {@code globalCmdOuter(@BindingParam("arg1") int arg1)} of a view model handles, and
 * reloads every binding of a map that it changed:
 * <pre>{@code
 * Map<String, Object> args = new HashMap<>();
 * args.put("arg1", 1);
 * BindUtils.postGlobalCommand(null, null, "globalCmdOuter", args);
 *
 * msgMap.put("msg", msgMap.get("msg") + 1);
 * BindUtils.postNotifyChange(null, null, msgMap, ".");
 * }</pre>
 * @author dennis
 *
 */
public class BindUtils {

	/**
	 * Posts a global command to the given event queue, so the binders that listen to it
	 * execute their {@link org.zkoss.bind.annotation.GlobalCommand &#64;GlobalCommand} methods
	 * of that name.
	 * @param queueName the queue name, or {@code null} for the default queue name
	 * @param queueScope the queue scope, or {@code null} for the default scope,
	 * {@link EventQueues#DESKTOP}
	 * @param cmdName the global command name; must not be empty
	 * @param args the arguments, which a command method receives through
	 * {@link BindingParam &#64;BindingParam}; or {@code null}
	 * @throws IllegalArgumentException if {@code cmdName} is empty
	 */
	public static void postGlobalCommand(String queueName, String queueScope, String cmdName,
			Map<String, Object> args) {
		final EventQueue<Event> que = EventQueues.lookup(queueName == null ? BinderCtrl.DEFAULT_QUEUE_NAME : queueName,
				queueScope == null ? BinderCtrl.DEFAULT_QUEUE_SCOPE : queueScope, false);
		if (Strings.isEmpty(cmdName))
			throw new IllegalArgumentException("cmdName is empty");
		if (que != null) {
			que.publish(new GlobalCommandEvent(null, cmdName, args));
		}
	}

	/**
	 * Notifies the binders of the default event queue that a property of a bean has changed,
	 * so the bindings that depend on it are reloaded. A shortcut of
	 * {@link #postNotifyChange(String, String, Object, String)} with the default queue name
	 * and scope.
	 * @param bean the bean whose property has changed
	 * @param property the name of the changed property; must not be empty
	 * @throws IllegalArgumentException if {@code property} is empty
	 * @see #postNotifyChange(String, String, Object, String)
	 * @since 9.5.0
	 */
	public static void postNotifyChange(Object bean, String property) {
		postNotifyChange(null, null, bean, property);
	}

	/**
	 * Notifies the binders of the given event queue that a property of a bean has changed,
	 * so the bindings that depend on it are reloaded.
	 * @param queueName the queue name, or {@code null} for the default queue name
	 * @param queueScope the queue scope, or {@code null} for the default scope,
	 * {@link EventQueues#DESKTOP}
	 * @param bean the bean whose property has changed
	 * @param property the name of the changed property, {@code "*"} for all its properties,
	 * or {@code "."} for the bean itself; must not be empty
	 * @throws IllegalArgumentException if {@code property} is empty
	 */
	public static void postNotifyChange(String queueName, String queueScope, Object bean, String property) {
		final EventQueue<Event> que = EventQueues.lookup(queueName == null ? BinderCtrl.DEFAULT_QUEUE_NAME : queueName,
				queueScope == null ? BinderCtrl.DEFAULT_QUEUE_SCOPE : queueScope, false);
		if (Strings.isEmpty(property))
			throw new IllegalArgumentException("property is empty");
		if (que != null) {
			que.publish(new PropertyChangeEvent(null, bean, property));
		}
	}

	/**
	 * Notifies the binders of the default event queue that some properties of a bean have
	 * changed. A shortcut of {@link #postNotifyChange(String, String, Object, String...)} with
	 * the default queue name and scope.
	 * @param bean the bean whose properties have changed
	 * @param properties the names of the changed properties; none may be empty
	 * @throws IllegalArgumentException if a property name is empty
	 * @see #postNotifyChange(String, String, Object, String...)
	 * @since 9.5.0
	 */
	public static void postNotifyChange(Object bean, String... properties) {
		postNotifyChange(null, null, bean, properties);
	}

	/**
	 * Notifies the binders of the given event queue that some properties of a bean have
	 * changed, by calling {@link #postNotifyChange(String, String, Object, String)} for each
	 * property.
	 * @param queueName the queue name, or {@code null} for the default queue name
	 * @param queueScope the queue scope, or {@code null} for the default scope,
	 * {@link EventQueues#DESKTOP}
	 * @param bean the bean whose properties have changed
	 * @param properties the names of the changed properties; none may be empty
	 * @throws IllegalArgumentException if a property name is empty
	 * @see #postNotifyChange(String, String, Object, String)
	 * @since 8.5.2
	 */
	public static void postNotifyChange(String queueName, String queueScope, Object bean, String... properties) {
		for (String property : properties) {
			postNotifyChange(queueName, queueScope, bean, property);
		}
	}

	/**
	 * Returns the class of a view model; for a view model proxy, the class of the proxied
	 * view model.
	 * @param viewModel the view model, or its proxy; must not be {@code null}
	 * @return the class of the view model
	 */
	public static Class<?> getViewModelClass(Object viewModel) {
		if (viewModel instanceof ViewModelProxyObject)
			return ((ViewModelProxyObject) viewModel).getOriginClass();
		return viewModel.getClass();
	}
}