/* HttpSessionListener.java

	Purpose:
		
	Description:
		
	History:
		Mon Nov 21 19:22:15     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.http;

import javax.servlet.ServletRequestAttributeEvent;
import javax.servlet.ServletRequestAttributeListener;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;

/**
 * The listener that connects the lifecycle of the Web application and of the
 * HTTP sessions with ZK, such as cleaning up the desktops that a session owns.
 * It extends {@link HttpSessionListener23} (whose documentation lists what it does)
 * with the detection of the modification of the request attributes: it notifies
 * the scope listeners of the current execution when an attribute of
 * its request is added, removed or replaced. The attributes whose names start
 * with {@code javax.zkoss} or {@code org.zkoss} are ignored.
 *
 * <p>It is declared in {@code web.xml}:
 * <pre>{@code
 * <listener>
 *   <listener-class>org.zkoss.zk.ui.http.HttpSessionListener</listener-class>
 * </listener>
 * }</pre>
 * @author tomyeh
 */
public class HttpSessionListener extends HttpSessionListener23 implements ServletRequestAttributeListener {
	public void attributeAdded(ServletRequestAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Execution exec = Executions.getCurrent();
			if (exec instanceof ExecutionImpl && evt.getServletRequest().equals(exec.getNativeRequest()))
				((ExecutionImpl) exec).getScopeListeners().notifyAdded(name, evt.getValue());
		}
	}

	public void attributeRemoved(ServletRequestAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Execution exec = Executions.getCurrent();
			if (exec instanceof ExecutionImpl && evt.getServletRequest().equals(exec.getNativeRequest()))
				((ExecutionImpl) exec).getScopeListeners().notifyRemoved(name);
		}
	}

	public void attributeReplaced(ServletRequestAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Execution exec = Executions.getCurrent();
			if (exec instanceof ExecutionImpl && evt.getServletRequest().equals(exec.getNativeRequest()))
				((ExecutionImpl) exec).getScopeListeners().notifyReplaced(name, evt.getValue());
		}
	}
}
