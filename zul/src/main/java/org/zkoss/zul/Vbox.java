/* Vbox.java

	Purpose:
		
	Description:
		
	History:
		Mon Jun 20 22:17:09     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;

/**
 * A vbox.
 * <p>Default {@link #getZclass}: z-vbox.(since 3.5.0)
 *
 * <p>Note: when use {@link #setHflex(String)} or {@link #setVflex(String)} in some
 * cases, it will not work well, because the vbox is made by HTML Table element,
 * which will increase its size according to its content. If so, please use Vlayout
 * component instead.
 * @author tomyeh
 * @deprecated As of release 10.3.0, use {@link Vlayout} instead.
 */
@Deprecated
public class Vbox extends Box {
	/**
	 * @deprecated As of release 10.3.0, use {@link Vlayout} instead.
	 */
	@Deprecated
	public Vbox() {
	}

	/** Constructor a vertical box by assigning an array of children.
	 *
	 * @param children an array of children to be added
	 * @since 2.4.0
	 */
	public Vbox(Component[] children) {
		super(children);
	}
}
