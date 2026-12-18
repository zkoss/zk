/* Space.java

	Purpose:
		
	Description:
		
	History:
		Sat Jan 14 00:40:57     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.WrongValueException;

/**
 * A {@link Separator} whose orient defaults to "vertical", so it adds horizontal
 * space between the components before and after it on the same line.
 *
 * <p>In other words, {@code <space/>} is equivalent to
 * {@code <separator orient="vertical"/>}.
 *
 * @author tomyeh
 */
public class Space extends Separator {
	/**
	 * Constructs a space whose orient is "vertical".
	 */
	public Space() {
		try {
			setOrient("vertical");
		} catch (WrongValueException ex) {
			throw new InternalError(); //impossible
		}
	}
}
