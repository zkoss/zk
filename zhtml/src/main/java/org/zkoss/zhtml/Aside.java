/* Aside.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:19:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <aside>} element: content only indirectly related to the main content, such as a
 * sidebar.
 *
 * @author jameschu
 */
public class Aside extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <aside>} element.
	 */
	public Aside() {
		super("aside");
	}
}
