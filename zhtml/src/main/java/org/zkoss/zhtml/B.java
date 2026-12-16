/* B.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:19:04     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <b>} element: text drawn to the reader's attention without extra importance, usually
 * rendered bold.
 *
 * @author tomyeh
 */
public class B extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <b>} element.
	 */
	public B() {
		super("b");
	}
}
