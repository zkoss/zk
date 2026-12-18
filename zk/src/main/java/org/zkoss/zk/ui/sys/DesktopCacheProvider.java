/* DesktopCacheProvider.java

	Purpose:
		
	Description:
		
	History:
		Tue Apr 18 10:54:20     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.WebApp;

/**
 * Used to retrieve a desktop cache ({@link DesktopCache}).
 *
 * @author tomyeh
 */
public interface DesktopCacheProvider {
	/** Returns a desktop cache of the specified session.
	 *
	 * <p>The implementation might ignore session and use a global cache
	 * instead. Moreover, it might implement a cache supporting clustering.
	 *
	 * @param session the session whose desktop cache is requested
	 * @return the desktop cache
	 */
	public DesktopCache getDesktopCache(Session session);

	/** Called when a session is destroyed.
	 * If the provider is session-based, it has to remove relevant desktops.
	 * If not, it might ignore this method.
	 *
	 * <p>Application shall never access this method.
	 * @param session the destroyed session
	 */
	public void sessionDestroyed(Session session);

	/** Notification that the session is about to be passivated
	 * (a.k.a., serialized).
	 *
	 * <p>It is called when {@link org.zkoss.zk.ui.sys.WebAppCtrl#sessionWillPassivate} is called.
	 * @param sess the session being passivated
	 */
	public void sessionWillPassivate(Session sess);

	/** Notification that the session has just been activated
	 * (a.k.a., deserialized).
	 *
	 * <p>It is called when {@link org.zkoss.zk.ui.sys.WebAppCtrl#sessionDidActivate} is called.
	 * @param sess the session that was activated
	 */
	public void sessionDidActivate(Session sess);

	/** Starts the provider.
	 * @param wapp the Web application this provider serves
	 */
	public void start(WebApp wapp);

	/** Stops the provider.
	 * @param wapp the Web application this provider served
	 */
	public void stop(WebApp wapp);
}
