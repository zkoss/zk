/* AuMoveTo.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 28 16:12:26     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;

/**
 * A response to ask the client to move the desktop (a.k.a., the browser window)
 * to specified location (in pixel).
 *
 * <p>data[0]: x<br/>
 * data[1]: y
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuMoveTo extends AuResponse {
	/**
	 * Constructs a response to move the browser window to the location.
	 * Browsers might ignore the request.
	 * @param x the left of the window (in pixels)
	 * @param y the top of the window (in pixels)
	 */
	public AuMoveTo(int x, int y) {
		super("moveTo", new Integer[] { Integer.valueOf(x), Integer.valueOf(y) });
	}
}
