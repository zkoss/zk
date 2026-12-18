/* AuOuter.java

	Purpose:
		
	Description:
		
	History:
		Wed Oct  1 17:18:05     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.json.JavaScriptValue;
import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * A response to ask client to 'outer' the widgets and all its
 * descendants of the associate specified component or page.
 *
 * <p>data[0]: the component or UUID of page to outer<br/>
 * data[1]: the new content
 *
 * @author tomyeh
 * @since 5.0.0
 */
public class AuOuter extends AuResponse {
	/**
	 * Constructs a response to replace the widget of the component.
	 * @param comp the component to outer
	 * @param content the new content, i.e., the output of the component
	 */
	public AuOuter(Component comp, String content) {
		super("outer", comp, new Object[] { comp, new JavaScriptValue(content) });
	}

	/**
	 * Constructs a response to replace the widget of the page.
	 * @param page the page to outer. It cannot be null.
	 * @param content the new content, i.e., the output of the page
	 */
	public AuOuter(Page page, String content) {
		super("outer", page, new Object[] { page.getUuid(), new JavaScriptValue(content) });
	}
}
