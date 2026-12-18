/* HttpSessionListener23.java

	Purpose:
		
	Description:
		
	History:
		Tue Jan  5 15:48:14 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.http;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextAttributeEvent;
import javax.servlet.ServletContextAttributeListener;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionEvent;

import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.Sessions;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.sys.Attributes;

/**
 * The listener that connects the lifecycle of the Web application and of the
 * HTTP sessions with ZK. It:
 * <ul>
 * <li>creates the {@link WebManager} (with the update URI {@code /zkau}) when the
 * servlet context is initialized, if there is none yet, and destroys it when the
 * context is destroyed, if it created it;</li>
 * <li>drops the ZK session and all desktops of it when an HTTP session is destroyed,
 * unless the HTTP session is being renewed (the session attribute
 * {@link Attributes#RENEW_NATIVE_SESSION} is set);</li>
 * <li>notifies the scope listeners of the session and of the Web application
 * when an attribute of the HTTP session or of the servlet context is added, removed or
 * replaced. The attributes whose names start with {@code javax.zkoss} or
 * {@code org.zkoss} are ignored.</li>
 * </ul>
 *
 * <p>With this listener, there is no way to detect the modification of
 * the request attributes. Use {@link HttpSessionListener}, which also notifies
 * the scope listeners of the execution, if you need it.
 *
 * <p>It is declared in {@code web.xml}:
 * <pre>{@code
 * <listener>
 *   <listener-class>org.zkoss.zk.ui.http.HttpSessionListener23</listener-class>
 * </listener>
 * }</pre>
 * @author tomyeh
 * @since 5.0.0
 */
public class HttpSessionListener23 implements javax.servlet.http.HttpSessionListener, HttpSessionAttributeListener,
		ServletContextAttributeListener, ServletContextListener {
	private WebManager _webman;
	private boolean _webmanCreated;

	public void sessionCreated(HttpSessionEvent evt) {
	}

	public void sessionDestroyed(HttpSessionEvent evt) {
		//Note: Session Fixation Protection (such as Spring Security)
		//might invalidate HTTP session and restore with a new one.
		//Thus, we use an attribute to denote this case and avoid the callback
		final HttpSession hsess = evt.getSession();
		if (hsess.getAttribute(Attributes.RENEW_NATIVE_SESSION) == null)
			WebManager.sessionDestroyed(hsess);
	}

	public void attributeAdded(HttpSessionBindingEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Session sess = Sessions.getCurrent(false);
			if (sess instanceof SimpleSession && evt.getSession().equals(sess.getNativeSession()))
				((SimpleSession) sess).getScopeListeners().notifyAdded(name, evt.getValue());
		}
	}

	public void attributeAdded(ServletContextAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final WebApp wapp = WebManager.getWebAppIfAny(evt.getServletContext());
			if (wapp instanceof SimpleWebApp)
				((SimpleWebApp) wapp).getScopeListeners().notifyAdded(name, evt.getValue());
		}
	}

	public void attributeRemoved(HttpSessionBindingEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Session sess = Sessions.getCurrent(false);
			if (sess instanceof SimpleSession && evt.getSession().equals(sess.getNativeSession()))
				((SimpleSession) sess).getScopeListeners().notifyRemoved(name);
		}
	}

	public void attributeRemoved(ServletContextAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final WebApp wapp = WebManager.getWebAppIfAny(evt.getServletContext());
			if (wapp instanceof SimpleWebApp)
				((SimpleWebApp) wapp).getScopeListeners().notifyRemoved(name);
		}
	}

	public void attributeReplaced(HttpSessionBindingEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final Session sess = Sessions.getCurrent(false);
			if (sess instanceof SimpleSession && evt.getSession().equals(sess.getNativeSession()))
				((SimpleSession) sess).getScopeListeners().notifyReplaced(name, evt.getValue());
		}
	}

	public void attributeReplaced(ServletContextAttributeEvent evt) {
		final String name = evt.getName();
		if (!shallIgnore(name)) {
			final WebApp wapp = WebManager.getWebAppIfAny(evt.getServletContext());
			if (wapp instanceof SimpleWebApp)
				((SimpleWebApp) wapp).getScopeListeners().notifyReplaced(name, evt.getValue());
		}
	}

	static boolean shallIgnore(String name) {
		return name.startsWith("javax.zkoss") || name.startsWith("org.zkoss");
	}

	public void contextDestroyed(ServletContextEvent arg0) {
		if (_webman != null) {
			if (_webmanCreated)
				_webman.destroy();
			_webman = null;
		}
	}

	public void contextInitialized(ServletContextEvent event) {
		/*
		 * From latest servlet specification:
		 * All ServletContextListeners are notified of context initialization
		 * before any filters or servlets in the web application are initialized.
		 * 
		 * The servlet specification of Version 2.3 only provide the description
		 * "Notification that the web application is ready to process requests.",
		 * the order of initialization of listeners and servlets
		 * may not guaranteed in older servlet version.
		 * 
		 * @since 6.0.1
		 */
		final ServletContext ctx = event.getServletContext();
		if (WebManager.getWebManagerIfAny(ctx) == null) {
			_webman = new WebManager(ctx, "/zkau");
			_webmanCreated = true;
		}
	}
}
