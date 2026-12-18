/* DragControl.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 15 17:54:04 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.ext;

import org.zkoss.zk.ui.Component;

/**
 * Decorates {@link Component} to denote that
 * the component will control the default drag-and-drop behavior
 * of its children.
 * In other words, if this interface is implemented, the children are
 * draggable by default: {@link org.zkoss.zk.ui.HtmlBasedComponent#getDraggable}
 * returns "true" for a child whose draggable was never set, and an explicit
 * "false" is still sent to the client for it.
 * The portal layout is a typical example.
 * @author tomyeh
 * @since 5.0.3
 */
public interface DragControl {
}
