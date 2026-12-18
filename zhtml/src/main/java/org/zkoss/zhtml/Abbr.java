/* Abbr.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:17:28     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <abbr>} element: an abbreviation or acronym; the {@code title} attribute can give its
 * expansion.
 *
 * @author tomyeh
 */
public class Abbr extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <abbr>} element.
	 */
	public Abbr() {
		super("abbr");
	}
}
