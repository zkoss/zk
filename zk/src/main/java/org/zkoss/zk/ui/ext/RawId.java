/* RawId.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 29 08:59:37     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

/**
 * Decorates {@link org.zkoss.zk.ui.Component} to denote that
 * the UUID ({@link org.zkoss.zk.ui.Component#getUuid}) must be
 * the same as the ID ({@link org.zkoss.zk.ui.Component#getId}),
 * if the application assigns an ID for it.
 * Thus, if {@link org.zkoss.zk.ui.Component#setId} is called,
 * both UUID and ID are changed.
 * ({@link org.zkoss.zk.ui.AbstractComponent#setId} throws
 * {@link org.zkoss.zk.ui.UiException} if the component is attached to a page
 * and another component of its desktop already has that UUID.)
 *
 * @author tomyeh
 */
public interface RawId {
}
