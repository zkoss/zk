/* Title.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 10:50:43     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.sys.HtmlPageRenders;

/**
 * The {@code <title>} element: the title of the document, shown in the browser's title bar or tab.
 * <p>It must be placed inside {@link Head}.
 *
 * @author tomyeh
 */
public class Title extends AbstractTag {
	/**
	 * Creates a {@code <title>} element.
	 */
	public Title() {
		super("title");
	}

	/**
	 * Returns {@code true}.
	 */
	protected boolean shallHideId() {
		return true;
	}

	/**
	 * Renders this component.
	 * @throws UnsupportedOperationException if the page is not rendered as HTML, such as in an Ajax
	 * update; a {@link Title} must be placed in {@link Head}
	 */
	public void redraw(java.io.Writer out) throws java.io.IOException {
		if (!HtmlPageRenders.isDirectContent(null))
			throw new UnsupportedOperationException("Parent of title must be head");

		super.redraw(out);
		out.write('\n');
	}
}
