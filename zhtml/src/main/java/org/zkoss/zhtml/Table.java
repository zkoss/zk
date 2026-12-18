/* Table.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:54:05     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <table>} element: tabular data in rows ({@link Tr}) and cells ({@link Td},
 * {@link Th}).
 *
 * @author tomyeh
 */
public class Table extends AbstractTag {
	/**
	 * Creates a {@code <table>} element.
	 */
	public Table() {
		super("table");
	}
}
