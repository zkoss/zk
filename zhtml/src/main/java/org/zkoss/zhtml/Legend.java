/* Legend.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:03:14     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <legend>} element: the caption of the content of its parent {@link Fieldset}.
 *
 * @author tomyeh
 */
public class Legend extends AbstractTag {
	/**
	 * Constructs the {@code <legend>} element.
	 */
	public Legend() {
		super("legend");
	}
}
