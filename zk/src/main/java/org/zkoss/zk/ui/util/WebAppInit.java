/* WebAppInit.java

	Purpose:
		
	Description:
		
	History:
		Wed Jun 21 19:13:09     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.util;

import org.zkoss.zk.ui.WebApp;

/**
 * Used to initialize a ZK application when it is created.
 *
 * <p>Notice that, when {@link #init} was called, {@link WebApp} has been
 * created. In other words, it is too late to change the implementation
 * class of UiEngine via {@link Configuration}.
 * Rather, use {@link org.zkoss.zk.ui.sys.WebAppCtrl#setUiFactory}
 * and other methods instead.
 *
 * <p>How this interface is used.
 * <ol>
 * <li>First, you specify a class that implements this interface
 * in WEB-INF/zk.xml as a listener.
 * </li>
 * <li>Then, every time a ZK application is created, an instance of
 * the specified class is instantiated and {@link #init} is called.</li>
 * </ol>
 * 
 * @author tomyeh
 */
public interface WebAppInit {
	/** Called when a ZK application is created and initialized.
	 *
	 * <p>You could
	 * retrieve the servlet context by {@link WebApp#getServletContext}</p>
	 *
	 * @param wapp the ZK application that has been created
	 * @throws Exception if the initialization fails. It is wrapped in a
	 * {@link org.zkoss.zk.ui.UiException} and propagated, so the application fails
	 * to start.
	 */
	public void init(WebApp wapp) throws Exception;
}
