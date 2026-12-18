/* PageActivationListener.java

	Purpose:
		
	Description:
		
	History:
		Wed Jun 10 10:44:49     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.ui.util;

import org.zkoss.zk.ui.Page;

/**
 * Used to notify an object stored in a page, when the session
 * is going to be deactivated or has been activated.
 *
 * <p>When a session is going to be deactivated, it checks every
 * attribute ({@link Page#setAttribute}), listener, variable resolver and
 * function mapper of a page to see whether this interface is implemented.
 * If implemented, {@link #willPassivate} will be called.
 * Similarly, {@link #didActivate} is called if the session has
 * been activated.
 *
 * <p>Note: the current PageImpl tests the objects with
 * {@link PageSerializationListener} before calling these methods.
 *
 * @author tomyeh
 * @since 3.6.2
 */
public interface PageActivationListener {
	/** Called when a session has just been activated
	 * (and its value has been deserialized).
	 * @param page the page that this object belongs to
	 */
	public void didActivate(Page page);

	/** Called when a session is about to be passivated
	 * (and then serialize its value).
	 * @param page the page that this object belongs to
	 */
	public void willPassivate(Page page);
}
