/* PortletHttpSession.java

	Purpose:
		
	Description:
		
	History:
		Tue Jan 17 10:46:06     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.portlet;

import javax.portlet.PortletSession;
import javax.servlet.http.HttpSession;

/**
 * A facade of PortletSession for implementing HttpSession.
 *
 * <p>Note: all attributes set and get thru this class are in
 * the application scope (PortletSession.APPLICATION_SCOPE).
 * The deprecated value methods, such as {@link #putValue}, do nothing or
 * return null.
 *
 * @author tomyeh
 */
public class PortletHttpSession implements HttpSession {
	private final PortletSession _sess;

	/** Returns an instance of HttpSession that represents the specified
	 * portlet session, or the session itself if it is an HttpSession.
	 * @param sess the portlet session to wrap
	 * @return the HTTP session facade
	 * @throws IllegalArgumentException if sess is null
	 */
	public static HttpSession getInstance(PortletSession sess) {
		if (sess instanceof HttpSession)
			return (HttpSession) sess;
		return new PortletHttpSession(sess);
	}

	private PortletHttpSession(PortletSession sess) {
		if (sess == null)
			throw new IllegalArgumentException("null");
		_sess = sess;
	}

	/** Returns the portlet session being wrapped by this object.
	 * @return the wrapped portlet session
	 * @since 3.0.5
	 */
	public PortletSession getPortletSess() {
		return _sess;
	}

	public Object getAttribute(String name) {
		return _sess.getAttribute(name, PortletSession.APPLICATION_SCOPE);
	}

	public java.util.Enumeration getAttributeNames() {
		return _sess.getAttributeNames(PortletSession.APPLICATION_SCOPE);
	}

	public long getCreationTime() {
		return _sess.getCreationTime();
	}

	public String getId() {
		return _sess.getId();
	}

	public long getLastAccessedTime() {
		return _sess.getLastAccessedTime();
	}

	public int getMaxInactiveInterval() {
		return _sess.getMaxInactiveInterval();
	}

	public javax.servlet.ServletContext getServletContext() {
		return PortletServletContext.getInstance(_sess.getPortletContext());
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public javax.servlet.http.HttpSessionContext getSessionContext() {
		return null;
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public Object getValue(String name) {
		return null;
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public String[] getValueNames() {
		return null;
	}

	public void invalidate() {
		_sess.invalidate();
	}

	public boolean isNew() {
		return _sess.isNew();
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public void putValue(String name, Object value) {
	}

	public void removeAttribute(String name) {
		_sess.removeAttribute(name, PortletSession.APPLICATION_SCOPE);
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public void removeValue(String name) {
	}

	public void setAttribute(String name, Object value) {
		_sess.setAttribute(name, value, PortletSession.APPLICATION_SCOPE);
	}

	public void setMaxInactiveInterval(int interval) {
		_sess.setMaxInactiveInterval(interval);
	}

	public int hashCode() {
		return _sess.hashCode();
	}

	public boolean equals(Object o) {
		if (this == o)
			return true;
		PortletSession val = o instanceof PortletSession ? (PortletSession) o
				: o instanceof PortletHttpSession ? ((PortletHttpSession) o)._sess : null;
		return val != null && val.equals(_sess);
	}
}
