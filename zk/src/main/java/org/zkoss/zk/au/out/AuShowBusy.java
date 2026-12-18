/* AuShowBusy.java

	Purpose:
		
	Description:
		
	History:
		Dec 27, 2007 9:54:04 AM , Created by jumperchen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;

/**
 * A response to ask the client to show the busy message such that
 * the user knows the system is busy.
 * 
 * @author jumperchen
 * @since 3.0.2
 * @see AuClearBusy
 */
public class AuShowBusy extends AuResponse {
	/** Constructs a busy message covering the whole browser.
	 * To close, use {@link AuClearBusy#AuClearBusy()}.
	 * @param mesg the message to show. A null value is treated as an empty
	 * string, for which the client shows its default message.
	 * @since 5.0.0
	 */
	public AuShowBusy(String mesg) {
		super("showBusy", mesg != null ? mesg : "");
	}

	/** Constructs a busy message covering only the specified component.
	 * To close, use {@link AuClearBusy#AuClearBusy(Component)}.
	 * @param comp the component that the busy message to cover.
	 * @param mesg the message to show. A null value is treated as an empty string.
	 * @since 5.0.0
	 */
	public AuShowBusy(Component comp, String mesg) {
		super("showBusy", comp, new Object[] { comp, mesg != null ? mesg : "" });
	}

	/** Default: zk.busy (i.e., only one response of this class and {@link AuClearBusy} will
	 * be sent to the client in an execution for the same component, if any)
	 * @return "zk.busy"
	 * @since 5.0.2
	 */
	public final String getOverrideKey() {
		return "zk.busy";
	}
}
