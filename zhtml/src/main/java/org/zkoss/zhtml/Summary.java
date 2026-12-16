/* Summary.java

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
 * The {@code <summary>} element: the label of its parent {@link Details}; clicking it opens or
 * closes the details.
 *
 * @author jameschu
 */
public class Summary extends AbstractTag {
	/**
	 * Creates a {@code <summary>} element.
	 */
	public Summary() {
		super("summary");
	}
}
