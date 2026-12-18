/* Head.java

	Purpose:

	Description:

	History:
		Tue Dec 13 10:49:25     2005, Created by tomyeh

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
 * The {@code <head>} element: the metadata of the document, such as its {@link Title},
 * {@link Meta}, {@link Link}, {@link Style} and {@link Script} elements.
 * <p>Its parent must be {@link Html}.
 *
 * @author tomyeh
 */
public class Head extends AbstractTag {
	/**
	 * Constructs a {@code <head>} element.
	 */
	public Head() {
		super("head");
	}

	/**
	 * Returns {@code true}.
	 */
	protected boolean shallHideId() {
		return true;
	}

	/**
	 * Renders this component. When the page is rendered as HTML, the CSS and JavaScript
	 * declarations ZK needs are inserted right after the start tag, unless they have already been
	 * generated, such as by a {@link Zkhead}.
	 */
	public void redraw(java.io.Writer out) throws java.io.IOException {
		final StringWriter bufout = new StringWriter();
		super.redraw(bufout);
		final StringBuffer buf = bufout.getBuffer();

		final Execution exec = Executions.getCurrent();
		if (exec != null)
			Utils.addHeaderZkTags(exec, getPage(), buf, "head");

		out.write(buf.toString());
		out.write('\n');
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if the new parent is neither {@code null} nor an {@link Html}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Html))
			throw new UiException("Head's parent must be Html, not " + parent);
		super.beforeParentChanged(parent);
	}
}
