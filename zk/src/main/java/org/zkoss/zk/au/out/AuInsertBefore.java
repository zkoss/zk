/* AuInsertBefore.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct 13 11:30:18     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import java.util.Collection;

import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.ext.Native;
import org.zkoss.zk.ui.sys.StubsComponent;

/**
 * A response to insert the widgets, rendered from the given contents, before
 * the specified component at the client.
 * <p>data[0]: the uuid of the component before which the widgets will be inserted<br>
 * data[1], data[2]...: the contents, each is the output of a component
 * (a JavaScript snippet that creates widgets, sent as is)
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuInsertBefore extends AuResponse {
	/**
	 * Constructs a response to insert the contents before the anchor component.
	 * @param anchor the reference where the component will be added before.
	 * @param contents a collection of contents (in String objects).
	 * Each content is the output of a component.
	 * @throws UiException if the anchor is a native or stubs component.
	 * @since 5.0.7
	 */
	public AuInsertBefore(Component anchor, Collection<String> contents) {
		super("addBfr", anchor, toArray(anchor, contents));
	}

	private static Object[] toArray(Component anchor, Collection<String> contents) {
		if (anchor instanceof Native || anchor instanceof StubsComponent)
			throw new UiException("Adding a component before native or stubs not allowed: " + anchor);

		return AuAppendChild.toArray(anchor.getUuid(), contents);
	}
}
