/* Body.java

	Purpose:

	Description:

	History:
		Tue Dec 13 10:50:07     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import java.io.StringWriter;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;

/**
 * The {@code <body>} element: the content of the document.
 * <p>Its parent must be {@link Html}.
 *
 * @author tomyeh
 */
public class Body extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <body>} element.
	 */
	public Body() {
		super("body");
	}

	/**
	 * Invalidates this component so that it is redrawn later.
	 * @throws UnsupportedOperationException if called during an Ajax update of the page: the
	 * {@code <body>} element can be rendered only when the page is loaded
	 */
	public void invalidate() {
		final Execution exec = Executions.getCurrent();
		if (exec != null && exec.isAsyncUpdate(getPage()))
			throw new UnsupportedOperationException("body.invalidate() not allowed");
		super.invalidate();
	}

	/**
	 * Renders this component. When the page is rendered as HTML, the CSS and JavaScript
	 * declarations ZK needs are inserted right after the start tag, unless they have already been
	 * generated, such as by {@link Head}; the message for browsers without JavaScript, if any, is
	 * inserted before the end tag.
	 */
	public void redraw(java.io.Writer out) throws java.io.IOException {
		final StringWriter bufout = new StringWriter();
		super.redraw(bufout);

		final StringBuffer buf = bufout.getBuffer();
		final Execution exec = Executions.getCurrent();
		if (exec != null)
			Utils.addAllZkTags(exec, getPage(), buf, "body");

		out.write(buf.toString());
		out.write('\n');
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if the new parent is neither {@code null} nor an {@link Html}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Html))
			throw new UiException("Body's parent must be Html, not " + parent);
		super.beforeParentChanged(parent);
	}
}
