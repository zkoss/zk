/* RequestInfo.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Wed Apr 19 14:02:14     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import org.zkoss.util.resource.Locator;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.WebApp;

/**
 * The request information used with {@link org.zkoss.zk.ui.sys.UiFactory}.
 *
 * @author tomyeh
 */
public interface RequestInfo {
	/** Returns the Web application; never null.
	 *
	 * @return the Web application
	 */
	public WebApp getWebApp();

	/** Returns the session, or null if not available.
	 *
	 * @return the session, or null if not available
	 */
	public Session getSession();

	/** Returns the desktop, or null if not created yet.
	 * In other words, it returns null if
	 * {@link org.zkoss.zk.ui.sys.UiFactory#newDesktop} is called.
	 *
	 * @return the desktop, or null if not created yet
	 */
	public Desktop getDesktop();

	/** Returns the native request. For HTTP, it is
	 * javax.servlet.http.HttpServletRequest.
	 *
	 * @return the native request, or null if not available
	 */
	public Object getNativeRequest();

	/** Returns the locator used to retrieve resources, such as
	 * taglib and zscript files, or null if {@link #getWebApp} will be used
	 * as the locator.
	 *
	 * @return the locator, or null if {@link #getWebApp} is used as the locator
	 * @see #setLocator
	 */
	public Locator getLocator();

	/** Sets the locator used to retrieve resources, such as
	 * taglib and zscript files.
	 *
	 * @param locator the locator used to locate taglib and other resources.
	 * If null, {@link #getWebApp} is used.
	 * @see #getLocator
	 */
	public void setLocator(Locator locator);
}
