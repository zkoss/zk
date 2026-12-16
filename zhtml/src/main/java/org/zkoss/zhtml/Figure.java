/* Figure.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:29:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <figure>} element: self-contained content, such as an image or a code listing,
 * optionally captioned by a {@link Figcaption}.
 *
 * @author jameschu
 */
public class Figure extends AbstractTag {
	/**
	 * Constructs a {@code <figure>} element.
	 */
	public Figure() {
		super("figure");
	}
}
