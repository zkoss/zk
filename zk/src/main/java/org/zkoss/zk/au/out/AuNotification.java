/* AuNotification.java

{{IS_NOTE
 Purpose:
  
 Description:
  
 History:
  Mar 15, 2012 4:37:25 PM , Created by simonpai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * A response to ask the client to show a notification message.
 * @see org.zkoss.zk.ui.util.Notification
 * @author simonpai
 * @since 6.0.1
 */
public class AuNotification extends AuResponse {

	/** Shows notification at predefined position.
	 * @param msg the message to show
	 * @param type the notification type, such as "info", "warning" and "error"
	 * @param page the page that the notification belongs to. It cannot be null.
	 * @param ref the referenced component, or null to be based on
	 * the browser window. It is not shown if the referenced component is
	 * not in the view.
	 * @param position the predefined position, such as "end_center". If null,
	 * the client uses "end_center" with a reference or "middle_center" without.
	 * @param duration the duration in milliseconds. If zero or negative
	 * (and not closable), it stays until the user clicks outside of it.
	 * @param closable whether to show a close button on the notification
	 */
	public AuNotification(String msg, String type, Page page, Component ref, String position, int duration,
			boolean closable) {
		super("showNotification", new Object[] { msg, type, page.getUuid(), ref, position, null, duration, closable });
	}

	/** Shows notification at given coordinate
	 * @param msg the message to show
	 * @param type the notification type, such as "info", "warning" and "error"
	 * @param page the page that the notification belongs to. It cannot be null.
	 * @param ref the referenced component, or null to be based on
	 * the browser window. It is not shown if the referenced component is
	 * not in the view.
	 * @param x the horizontal position of the notification (in pixels)
	 * @param y the vertical position of the notification (in pixels)
	 * @param duration the duration in milliseconds. If zero or negative
	 * (and not closable), it stays until the user clicks outside of it.
	 * @param closable whether to show a close button on the notification
	 */
	public AuNotification(String msg, String type, Page page, Component ref, int x, int y, int duration,
			boolean closable) {
		super("showNotification",
				new Object[] { msg, type, page.getUuid(), ref, null, new int[] { x, y }, duration, closable });
	}

}
