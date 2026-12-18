/* Idspace.java

	Purpose:
		
	Description:
		
	History:
		Thu Nov 03 12:15:49     2011, Created by benbai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;

/**
 * A {@link Div} that is also an ID space ({@link org.zkoss.zk.ui.IdSpace}):
 * the IDs of its descendants need to be unique only within it, and they are not
 * visible as fellows of the ID space that contains it.
 *
 * <p>In the "nodom" mold it renders no DOM element of its own; a child with
 * hflex or vflex set does not work there, and a warning is logged when it is rendered.
 * @since 6.0.0
 * @author benbai
 */
public class Idspace extends Div implements org.zkoss.zk.ui.IdSpace {
	private static final Logger log = LoggerFactory.getLogger(Idspace.class);

	/**
	 * Constructs an ID space.
	 */
	public Idspace() {
		setAttribute("z$is", Boolean.TRUE); //optional but optimized to mean no need to generate z$is since client handles it
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if ("nodom".equals(this.getMold())) {
			for (Component child = getFirstChild(); child != null; child = child.getNextSibling()) {
				if (child instanceof HtmlBasedComponent && (((HtmlBasedComponent) child).getHflex() != null || ((HtmlBasedComponent) child).getVflex() != null))
					log.warn("You should not use hflex/vflex inside Idspace component with \"nodom\" mold.");
			}
		}
	}
}
