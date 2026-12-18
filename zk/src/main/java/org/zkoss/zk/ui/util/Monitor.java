/* Monitor.java

	Purpose:
		
	Description:
		
	History:
		Tue Mar 14 23:25:45     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.util;

import java.util.List;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Session;

/**
 * A listener to monitor the status of ZK engine.
 * It is usually used to accumulate the statistic data about the number
 * of sessions, desktops and updates.
 *
 * <p>There is at most one monitor in a Web application. It is specified as a
 * listener in WEB-INF/zk.xml. An exception thrown by any method of it is
 * logged and otherwise ignored.
 *
 * @author tomyeh
 */
public interface Monitor {
	/** Called when a new session is created, after {@link SessionInit}
	 * listeners have been called.
	 * @param sess the session being created
	 */
	public void sessionCreated(Session sess);

	/** Called when a session is being destroyed, after {@link SessionCleanup}
	 * listeners have been called.
	 * @param sess the session being destroyed
	 */
	public void sessionDestroyed(Session sess);

	/** Called when a desktop is created, after {@link DesktopInit}
	 * listeners have been called.
	 * It is not called if the request that creates the desktop is voided,
	 * such as by a redirect or a forward.
	 *
	 * @param desktop the desktop being created
	 */
	public void desktopCreated(Desktop desktop);

	/** Called when a desktop is being destroyed, after {@link DesktopCleanup}
	 * listeners have been called.
	 *
	 * @param desktop the desktop being destroyed
	 */
	public void desktopDestroyed(Desktop desktop);

	/** Called when an asynchronous update is received (and not yet processed).
	 *
	 * @param desktop the desktop that the update is sent to
	 * @param requests a list of {@link AuRequest} that
	 * are being processed.
	 */
	public void beforeUpdate(Desktop desktop, List<AuRequest> requests);

	/** Called when an asynchronous update has been processed, no matter
	 * whether it succeeded.
	 *
	 * @param desktop the desktop that the update is sent to
	 */
	public void afterUpdate(Desktop desktop);
}
