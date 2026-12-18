/* ScriptManager.java

	Purpose:
		
	Description:
		
	History:
		Tue Oct 15 10:24:33 TST 2013, Created by RaymondChao

Copyright (C) 2013 Potix Corporation. All Rights Reserved.


{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.http;

import javax.servlet.ServletRequest;

/**
 * A manager to manage the script of WPD: it decides whether a script of
 * a WPD file is ignored (not loaded) for a request.
 * The implementation is specified in the library property
 * {@code org.zkoss.zk.ui.http.ScriptManager.class};
 * see {@link WpdExtendlet#getScriptManager}.
 * It has a no-argument constructor, and is called for each request, so it must be
 * thread-safe. The default one, {@link ScriptManagerImpl}, ignores nothing.
 *
 * @author RaymondChao
 * @since 7.0.0
 */
public interface ScriptManager {
	/** Check whether the script should be loaded or ignored.
	 * It is called only for a script with the {@code browser} attribute in the
	 * WPD file, and only if the script is not excluded by the browser check.
	 * @param request the client request information.
	 * @param jspath the javascript's path
	 * @return true if it should be ignored.
	 */
	public boolean isScriptIgnored(ServletRequest request, String jspath);
}
