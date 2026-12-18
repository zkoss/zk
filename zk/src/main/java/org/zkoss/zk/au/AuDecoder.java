/* AuDecoder.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 20 19:48:15 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.au;

import java.util.List;

import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.WebApp;

/**
 * Used to decode the custom format of the AU requests.
 * By default, the AU request is sent in the JSON format.
 * If you prefer to use another format, you have to do as follows.
 * <ul>
 *  <li>Implement this interface to decode the custom format.
 *   The implementation needs a public no-argument constructor, and one
 *   instance is created for each {@link org.zkoss.zk.ui.WebApp}.</li>
 *  <li>Register the implementation with the <code>au-decoder-class</code>
 *   element under <code>system-config</code> in <code>WEB-INF/zk.xml</code>
 *   (see {@link org.zkoss.zk.ui.util.Configuration#setAuDecoderClass}).</li>
 *  <li>Override the client-side function
 *   <code>zAu.encode(int, zk.Event, zk.Desktop)</code>
 *   to encode to the custom format.</li>
 * </ul>
 * @author tomyeh
 * @since 5.0.4
 */
public interface AuDecoder {
	/** Returns the desktop ID.
	 * The servlet answers an incomplete request (HTTP status 467) if
	 * it is null, and answers a session timeout if the desktop is not found.
	 * @param request the request. For HTTP, it is HttpServletRequest.
	 * @return the desktop ID, or null if the request carries none
	 */
	public String getDesktopId(Object request);

	/** Returns the first command.
	 * It is called if a desktop is not found, to tell whether the first command
	 * is <code>rmDesktop</code>, in which case the desktop is not recovered.
	 * @param request the request. For HTTP, it is HttpServletRequest.
	 * @return the first command, or null if there is none
	 */
	public String getFirstCommand(Object request);

	/** Returns a list of {@link AuRequest} by decoding the request.
	 * It is called after the desktop is found. If it throws an exception,
	 * the server answers the request with HTTP status 400.
	 * An empty list is answered with HTTP status 400, too.
	 * @param request the request. For HTTP, it is HttpServletRequest.
	 * @param desktop the desktop that the requests are sent to
	 * @return the decoded requests, in the order they shall be processed
	 */
	public List<AuRequest> decode(Object request, Desktop desktop);

	/** Returns if the request is ignorable when an error occurs.
	 * If true is returned, the request is simply ignored.
	 * Otherwise, an error message, depending on the configuration,
	 * is sent to the client.
	 * <p>It is called when the desktop of the request is gone (such as
	 * a session timeout).
	 * @param request the request. For HTTP, it is HttpServletRequest.
	 * @param wapp the Web application
	 * @return whether the request is ignorable
	 */
	public boolean isIgnorable(Object request, WebApp wapp);
}
