/* DynamicMedia.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 22 08:59:10     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext.render;

import org.zkoss.util.media.Media;

/**
 * Implemented by the object returned by {@link org.zkoss.zk.ui.sys.ComponentCtrl#getExtraCtrl},
 * if a component might have viewable parts other than HTML (WML, XAML
 * or any client language). A typical example is an image and an audio.
 *
 * <h2>How it works:</h2>
 *
 * <ol>
 * <li>DynamicMedia component first invoke {@link org.zkoss.zk.ui.Desktop#getDynamicMediaURI}
 * to retrieve a URI and generate proper HTML (or any client language).</li>
 * <li>Then, client will send a request to the URI</li>
 * <li> {@link org.zkoss.zk.au.http.DHtmlUpdateServlet} interprets it
 * and call {@link #getMedia} to retrieve the media and return it the client</li>
 * </ol>
 *
 * @author tomyeh
 */
public interface DynamicMedia {
	/** Retrieve the view in {@link Media} format.
	 *
	 * <p>Unlike other methods, you cannot post event, create, remove,
	 * invalidate or do any smart updates in this method.
	 * In other words, READ ONLY.
	 *
	 * @param pathInfo the extra info passed to 
	 * {@link org.zkoss.zk.au.http.DHtmlUpdateServlet}.
	 * It is what you passed to
	 * {@link org.zkoss.zk.ui.Desktop#getDynamicMediaURI}.
	 * It is never null. It must start with "/" or be empty.
	 * If no path info was passed to that method, the servlet passes "/"
	 * followed by an internal token of the URI instead.
	 * @return the media, or null if it is not available, in which case the
	 * servlet responds with the HTTP status 410 (gone)
	 */
	public Media getMedia(String pathInfo);
}
