/* AuConfirmClose.java

	Purpose:
		
	Description:
		
	History:
		Mon Nov  6 16:44:28     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;

/**
 * A response to ask the client to show a confirm dialog when an user tries
 * to close the browser window.
 *
 * <p>data[0]: the message to confirm
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuConfirmClose extends AuResponse {
	/** Constructs a response to set the message that the browser shows to
	 * confirm the user when he is closing the browser window.
	 * @param mesg the message to confirm. If null or empty, the confirmation
	 * is cancelled.
	 */
	public AuConfirmClose(String mesg) {
		super("cfmClose", mesg != null ? mesg : "");
	}

	/** Default: zk.confirmClose (i.e., only one response of this class will
	 * be sent to the client in an execution)
	 * @since 5.0.2
	 */
	public final String getOverrideKey() {
		return "zk.confirmClose";
	}
}
