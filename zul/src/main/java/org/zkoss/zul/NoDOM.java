/* NoDOM.java

	Purpose:

	Description:

	History:
		Tue Jul 19 15:21:48 2016, Created by jameschu

Copyright (C) 2016 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;

/**
 * A component that has no visible DOM element of its own: its children are rendered
 * in its place, between two comment nodes. Using hflex or vflex on a child is not
 * supported and logs a warning when this component is rendered.
 * @since 8.0.3
 * @author jameschu
 */
public class NoDOM extends AbstractComponent {
	private static final Logger log = LoggerFactory.getLogger(NoDOM.class);

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		for (Component child = getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child instanceof HtmlBasedComponent && (((HtmlBasedComponent) child).getHflex() != null || ((HtmlBasedComponent) child).getVflex() != null))
				log.warn("Using hflex/vflex inside NoDOM component is not supported");
		}
	}
}