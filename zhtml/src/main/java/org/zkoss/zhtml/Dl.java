/* Dl.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:00:41     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <dl>} element: a description list of terms ({@link Dt}) and their descriptions
 * ({@link Dd}).
 *
 * @author tomyeh
 */
public class Dl extends AbstractTag {
	/**
	 * Constructs a {@code <dl>} element.
	 */
	public Dl() {
		super("dl");
	}
}
