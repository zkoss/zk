/* Zkhead.java

	Purpose:

	Description:

	History:
		Thu Aug 21 16:16:34     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import java.io.IOException;
import java.io.Writer;

import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.sys.HtmlPageRenders;

/**
 * The component that generates the CSS and JavaScript declarations ZK needs at its position in
 * {@link Head}.
 *
 * <p>Without it, ZK generates the declarations automatically, right after the start tag of
 * {@link Head} (or of {@link Body} or {@link Html} if the page has no head). Use this component
 * to choose their position among the other elements of the head.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public class Zkhead extends AbstractComponent {
	/** Creates a component that generates the ZK declarations. */
	public Zkhead() {
	}

	/**
	 * Writes the CSS and JavaScript declarations, unless they have already been generated.
	 * @throws UnsupportedOperationException if its parent does not render it as HTML tags; place
	 * it inside {@link Head}
	 */
	public void redraw(Writer out) throws IOException {
		final Execution exec = Executions.getCurrent();
		if (exec != null) {
			if (!HtmlPageRenders.isDirectContent(exec))
				throw new UnsupportedOperationException("The parent of zkhead must be head");

			final String zktags = HtmlPageRenders.outHeaderZkTags(exec, getPage());
			if (zktags != null)
				out.write(zktags);
		}
	}

	public java.lang.Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * The extra controls of this component, returned by {@link #getExtraCtrl}. It implements
	 * {@link org.zkoss.zk.ui.ext.render.DirectContent}, so its parent renders this component
	 * directly.
	 */
	protected class ExtraCtrl implements org.zkoss.zk.ui.ext.render.DirectContent {
	}
}
