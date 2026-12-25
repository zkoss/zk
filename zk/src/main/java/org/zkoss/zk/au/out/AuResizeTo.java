/* AuResizeTo.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 28 15:57:13     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;

/**
 * A response to ask the client to resize the desktop (a.k.a., the browser window)
 * to specified size (in pixel).
 *
 * <p>data[0]: x<br/>
 * data[1]: y
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuResizeTo extends AuResponse {
	/**
	 * Constructs a response to resize the browser window to the size.
	 * Browsers might ignore the request.
	 * @param x the width of the window (in pixels)
	 * @param y the height of the window (in pixels)
	 */
	public AuResizeTo(int x, int y) {
		super("resizeTo", new Integer[] { Integer.valueOf(x), Integer.valueOf(y) });
	}
}
