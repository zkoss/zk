/* AuRemove.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct 13 11:23:40     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Page;

/**
 * A response to remove the specified component at the client.
 * <p>data[0]: the uuid of the component being removed
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class AuRemove extends AuResponse {

	/** Removes the widget of the page at the client.
	 * @param page the page to remove. It cannot be null.
	 */
	public AuRemove(Page page) {
		this(page.getUuid());
	}

	/** Removes a component by its UUID.
	 * Use the UUID that the widget has at the client, which is the original
	 * one if the component's UUID was changed in the same execution.
	 * @param uuid the UUID of the widget to remove
	 */
	public AuRemove(String uuid) {
		super("rm", uuid);
	}
}
