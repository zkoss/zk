/* Address.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:17:46     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <address>} element: contact information for the nearest {@code <article>} or
 * {@code <body>}.
 *
 * @author tomyeh
 */
public class Address extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <address>} element.
	 */
	public Address() {
		super("address");
	}
}
