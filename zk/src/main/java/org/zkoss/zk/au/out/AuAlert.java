/* AuAlert.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct 13 10:26:35     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;

/**
 * A response to ask client to show an alert.
 *
 * <p>data[0]: the alert message<br>
 * data[1]: the title (optional)<br>
 * data[2]: the icon (optional)<br>
 * data[3]: whether to disable the AU requests of the client (optional)
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuAlert extends AuResponse {
	/** Constructs an alert with the default title and the "ERROR" icon.
	 * @param message the message to display.
	 */
	public AuAlert(String message) {
		super("alert", message); //component-independent
	}

	/**
	 * Constructs an alert that can stop the client from sending AU requests,
	 * for the response error use.
	 * It shows the default title and the "ERROR" icon.
	 * @param message the message to display.
	 * @param disabledAuRequest whether to stop the client from sending any
	 * further AU request. The client does not resume sending when the alert dialog
	 * is closed.
	 * @since 7.0.0
	 */
	public AuAlert(String message, boolean disabledAuRequest) {
		super("alert", new Object[] { message, null, null, disabledAuRequest }); //component-independent
	}

	/**
	 * Constructs an alert with a title and the "ERROR" icon.
	 * @param message the message to display.
	 * @param title the title of the message box
	 * @since 5.0.3
	 */
	public AuAlert(String message, String title) {
		super("alert", new String[] { message, title }); //component-independent
	}

	/**
	 * Constructs an alert with a title and an icon.
	 * @param message the message to display.
	 * @param title the title of the message box
	 * @param icon the icon to show. It could be null,
	 * "QUESTION", "EXCLAMATION", "INFORMATION", "ERROR" or "NONE".
	 * If null, "ERROR" is assumed
	 * @since 5.0.3
	 */
	public AuAlert(String message, String title, String icon) {
		super("alert", new String[] { message, title, icon }); //component-independent
	}
}
