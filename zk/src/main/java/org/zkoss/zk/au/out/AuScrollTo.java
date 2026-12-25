/* AuScrollTo.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 28 15:40:08     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;

/**
 * A response to ask the client to scroll the desktop (a.k.a., the browser window)
 * to specified location (in pixel).
 *
 * <p>data[0]: x<br/>
 * data[1]: y
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuScrollTo extends AuResponse {
	/**
	 * Constructs a response to scroll the browser window to the location.
	 * @param x the horizontal position to scroll to (in pixels)
	 * @param y the vertical position to scroll to (in pixels)
	 */
	public AuScrollTo(int x, int y) {
		super("scrollTo", new Integer[] { Integer.valueOf(x), Integer.valueOf(y) });
	}
}
