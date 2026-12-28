/* B110_ZK_6444_ServiceAfterCallbackLostComposer.java

		Purpose:

		Description:

		History:
				Sat Dec 26 09:16:46 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.test2;

import org.zkoss.zk.ui.annotation.Command;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Window;

public class B110_ZK_6444_ServiceAfterCallbackLostComposer extends SelectorComposer<Window> {
	@Command
	public void ping() {
		Clients.sendClientCommand(getSelf(), "pong", "from the server");
	}
}
