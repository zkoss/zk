/* Section.java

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
 * The {@code <section>} element: a generic standalone section of the document, usually with a
 * heading.
 *
 * @author jameschu
 */
public class Section extends AbstractTag {
	/**
	 * Creates a {@code <section>} element.
	 */
	public Section() {
		super("section");
	}
}
