/* Caption.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:59:34     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <caption>} element: the title of a {@link Table}.
 *
 * @author tomyeh
 */
public class Caption extends AbstractTag {
	/**
	 * Constructs a {@code <caption>} element.
	 */
	public Caption() {
		super("caption");
	}

	/**
	 * Creates a caption that contains a {@link Text} of the given label.
	 * @param label the caption text
	 */
	public Caption(String label) {
		this();
		new Text(label).setParent(this);
	}
}
