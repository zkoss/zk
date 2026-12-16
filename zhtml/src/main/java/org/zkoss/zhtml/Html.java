/* Html.java

	Purpose:

	Description:

	History:
		Tue Dec 13 10:44:36     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import java.io.StringWriter;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zhtml.impl.PageRenderer;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <html>} element: the root of an HTML document.
 * <p>It must be the root component: it cannot have a parent.
 *
 * @author tomyeh
 */
public class Html extends AbstractTag {
	/**
	 * Constructs the {@code <html>} element.
	 */
	public Html() {
		super("html");
	}

	/**
	 * Returns the {@code xmlns} attribute, the XML namespace of the document.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getXmlns() {
		return (String) getDynamicProperty("xmlns");
	}

	/**
	 * Sets the {@code xmlns} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param xmlns the value, or {@code null} to remove the attribute
	 * @see #getXmlns
	 * @since 8.0.3
	 */
	public void setXmlns(String xmlns) throws WrongValueException {
		setDynamicProperty("xmlns", xmlns);
	}
	/**
	 * Invalidates this component so that it is redrawn later.
	 * @throws UnsupportedOperationException if called during an Ajax update of the page: the
	 * {@code <html>} element can be rendered only when the page is loaded
	 */
	public void invalidate() {
		final Execution exec = Executions.getCurrent();
		if (exec != null && exec.isAsyncUpdate(getPage()))
			throw new UnsupportedOperationException("html.invalidate() not allowed");
		super.invalidate();
	}

	/**
	 * Renders this component. When the page is rendered as HTML, the CSS and JavaScript
	 * declarations ZK needs are inserted right after the start tag, unless they have already been
	 * generated, such as by {@link Head}; the message for browsers without JavaScript, if any, is
	 * inserted before the end tag.
	 */
	public void redraw(java.io.Writer out) throws java.io.IOException {
		final Execution exec = Executions.getCurrent();
		final StringWriter bufout = new StringWriter();
		final Page page = getPage();
		final java.lang.Object ret = PageRenderer.beforeRenderHtml(exec, page, bufout);
		super.redraw(bufout);
		PageRenderer.afterRenderHtml(exec, page, bufout, ret);

		final StringBuffer buf = bufout.getBuffer();
		if (exec != null)
			Utils.addAllZkTags(exec, getPage(), buf, "html");

		out.write(buf.toString());
	}

	/**
	 * Returns {@code true}.
	 */
	protected boolean shallHideId() {
		return true;
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if the new parent is not {@code null}: {@link Html} must be the root
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null)
			throw new UiException("Html must be the root component, not " + parent);
		super.beforeParentChanged(parent);
	}
}
