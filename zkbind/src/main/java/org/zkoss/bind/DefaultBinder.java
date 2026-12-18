/* DefaultBinder.java

	Purpose:
		
	Description:
		
	History:
		2011/12/21 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind;

import java.util.Map;

import org.zkoss.bind.impl.BinderImpl;
import org.zkoss.bind.impl.BinderUtil;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.EventQueues;

/**
 * A binder for adding bindings in Java code through the {@link Binder} API, rather than by
 * annotations in a ZUL page.
 *
 * <p>After creating an instance, call {@link #init(Component, Object, Map)} first, then add
 * the bindings with {@link #addCommandBinding(Component, String, String, java.util.Map)},
 * {@link #addPropertyLoadBindings(Component, String, String, String[], String[], java.util.Map, String, java.util.Map)}
 * and the other {@code add...Binding} methods, and finally call
 * {@link #loadComponent(Component, boolean)} to load the bindings for the first time.
 * @author dennischen
 * @since 6.0.0
 */
public class DefaultBinder extends BinderImpl {
	private static final long serialVersionUID = 1463169907348730644L;

	/**
	 * Creates a binder that uses the default event queue name and scope.
	 */
	public DefaultBinder() {
		this(null, null);
	}

	/**
	 * Creates a binder that uses the given event queue for global commands and change
	 * notifications. Binders that share a queue name and scope receive each other's global
	 * commands and notifications.
	 * @param qname the event queue name, or {@code null} or empty for the default name
	 * @param qscope the event queue scope, such as {@link EventQueues#DESKTOP}, or
	 * {@code null} or blank for the default scope, {@link EventQueues#DESKTOP}
	 */
	public DefaultBinder(String qname, String qscope) {
		super(qname, qscope);
	}

	public void init(Component comp, Object vm, Map<String, Object> initArgs) {
		super.init(comp, vm, initArgs);
		BinderUtil.markHandling(comp, this);
	}
}
