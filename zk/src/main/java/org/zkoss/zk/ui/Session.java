/* Session.java

	Purpose:
		
	Description:
		
	History:
		Mon May 30 21:29:17     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.Map;

import org.zkoss.zk.ui.ext.Scope;

/**
 * A user session. In HTTP, it wraps the servlet session
 * ({@link #getNativeSession}), and its attributes are stored in that session.
 *
 * <p>To get the current session, use {@link Sessions#getCurrent},
 * or {@link Desktop#getSession}.
 *
 * <p>A session might have multiple desktops ({@link Desktop}), while a desktop
 * belongs to exactly one session.
 * A desktop might have multiple pages ({@link Page}), and a page might have many
 * components ({@link Component}), while a component belongs to exactly one page.
 *
 * @author tomyeh
 */
public interface Session extends Scope {
	/** Returns the device type that this session belongs to.
	 *
	 * <p>A device type identifies the type of a client. For example, "ajax"
	 * represents the Web browsers with Ajax support, and it is the device type
	 * of all ZUL components.
	 *
	 * <p>All desktops of the same session must belong to the same
	 * device type.
	 *
	 * <p>The session's device type is determined by the first desktop's
	 * device type.
	 *
	 * @return the device type, such as "ajax"
	 * @since 2.4.1
	 */
	public String getDeviceType();

	/** Returns the value of the specified custom attribute of this session,
	 * or null if not found.
	 */
	public Object getAttribute(String name);

	/** Sets the value of the specified custom attribute of this session.
	 * @return the previous value if any (since ZK 5)
	 */
	public Object setAttribute(String name, Object value);

	/** Removes the specified custom attribute of this session.
	 * @return the previous value if any (since ZK 5)
	 */
	public Object removeAttribute(String name);

	/** Returns a map of custom attributes associated with this session.
	 */
	public Map<String, Object> getAttributes();

	/** Returns the Web application that this session belongs to.
	 * @return the Web application
	 */
	public WebApp getWebApp();

	/** Invalidates this session and unbinds any objects bound to it.
	 *
	 * <p>Note: you usually have to ask the client to redirect to another page
	 * (or reload the same page) by use of {@link Executions#sendRedirect}.
	 *
	 * <p>The session is not invalidated immediately. Rather, it is
	 * invalidated after the current request is processed.
	 */
	public void invalidate();

	/** Sets the time, in seconds, between client requests before
	 * the servlet container invalidates this session.
	 * A negative time indicates the session should never time out.
	 *
	 * @param interval the time in seconds
	 * @see #getMaxInactiveInterval
	 * @see org.zkoss.zk.ui.util.Configuration#setTimerKeepAlive
	 * @see org.zkoss.zk.ui.util.Configuration#setSessionMaxInactiveInterval
	 */
	public void setMaxInactiveInterval(int interval);

	/** Returns the time, in seconds, between client requests before
	 * the servlet container invalidates this session.
	 * A negative time indicates the session should never time out.
	 *
	 * <p>Default: the session timeout of the servlet container, unless
	 * {@link org.zkoss.zk.ui.util.Configuration#setSessionMaxInactiveInterval}
	 * is specified.
	 *
	 * @return the time in seconds; negative if the session never times out
	 * @see org.zkoss.zk.ui.util.Configuration#isTimerKeepAlive
	 * @see org.zkoss.zk.ui.util.Configuration#getSessionMaxInactiveInterval
	 * @since 3.0.0
	 */
	public int getMaxInactiveInterval();

	/** Returns the native session, or null if not available.
	 * The returned object depends on the type of client.
	 * If HTTP, the object is an instance of {@code javax.servlet.http.HttpSession}.
	 * If portlet, the object is an instance of {@code javax.portlet.PortletSession}.
	 * @return the native session, or null if not available
	 */
	public Object getNativeSession();
}
