/* Div.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec 30 17:49:49     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zul.impl.XulElement;

/**
 * A block container rendered as an HTML {@code <div>} element.
 *
 * <p>It has the same effect as
 * {@code <h:div xmlns:h="http://www.w3.org/1999/xhtml">}.
 * Unlike {@link Window} and {@link Idspace}, a div is not an ID space
 * ({@link org.zkoss.zk.ui.IdSpace}), so the IDs of its children must be unique
 * in the ID space that contains the div.
 *
 * @author tomyeh
 */
public class Div extends XulElement {
}
