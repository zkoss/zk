/* Datalist.java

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
 * The {@code <datalist>} element: a set of {@link Option} elements suggested for an {@link Input}
 * whose {@code list} attribute refers to it.
 *
 * @author jameschu
 */
public class Datalist extends AbstractTag {
	/**
	 * Constructs a {@code <datalist>} element.
	 */
	public Datalist() {
		super("datalist");
	}
}
