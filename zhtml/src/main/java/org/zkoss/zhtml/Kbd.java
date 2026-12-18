/* Kbd.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:21:53     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <kbd>} element: text that represents user input, such as keyboard keys.
 *
 * @author tomyeh
 */
public class Kbd extends AbstractTag {
	/**
	 * Constructs the {@code <kbd>} element.
	 */
	public Kbd() {
		super("kbd");
	}
}
