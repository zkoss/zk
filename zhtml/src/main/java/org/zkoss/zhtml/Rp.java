/* Rp.java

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
 * The {@code <rp>} element: the fallback parentheses shown around a ruby annotation by browsers
 * that do not support {@link Ruby}.
 *
 * @author jameschu
 */
public class Rp extends AbstractTag {
	/** Constructs a {@code <rp>} element. */
	public Rp() {
		super("rp");
	}
}
