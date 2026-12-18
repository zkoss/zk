/* AuAppendChild.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct 13 11:33:16     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import org.zkoss.json.JavaScriptValue;
import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * A response to append the widgets, rendered from the given contents, as the
 * last children of the specified component or page at the client.
 *
 * <p>data[0]: the uuid of the component/page as the parent<br>
 * data[1], data[2]...: the contents, each is the output of a component
 * (a JavaScript snippet that creates widgets, sent as is)
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuAppendChild extends AuResponse {
	/**
	 * Constructs a response that depends on the parent component.
	 * @param comp the component to become the parent (never null).
	 * @param contents a collection of contents (in String objects).
	 * Each content is the output of a component.
	 * @since 5.0.7
	 */
	public AuAppendChild(Component comp, Collection<String> contents) {
		super("addChd", comp, toArray(comp.getUuid(), contents));
	}

	/**
	 * Constructs a response that depends on the parent page.
	 * @param page the page to become the parent (never null).
	 * @param contents a collection of contents (in String objects).
	 * Each content is the output of a component or a page.
	 * @since 5.0.7
	 */
	public AuAppendChild(Page page, Collection<String> contents) {
		super("addChd", page, toArray(page.getUuid(), contents));
	}

	static Object[] toArray(String uuid, Collection<String> contents) {
		final List<Object> list = new LinkedList<Object>();
		list.add(uuid);
		stringToJS(contents, list);
		return list.toArray(new Object[list.size()]);
	}

	private static void stringToJS(Collection<String> contents, Collection<Object> result) {
		for (String content : contents)
			result.add(new JavaScriptValue(content));
	}
}
