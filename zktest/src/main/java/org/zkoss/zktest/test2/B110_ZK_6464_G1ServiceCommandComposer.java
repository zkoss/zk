/* B110_ZK_6464_G1ServiceCommandComposer.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:14:22 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.test2;

import org.zkoss.zk.ui.annotation.Command;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Label;
import org.zkoss.zul.Window;

public class B110_ZK_6464_G1ServiceCommandComposer extends SelectorComposer<Window> {
	@Wire
	private Label out;

	@Command({"dup", "rep", "plain", "echo"})
	public void receive(String name) {
		String log = out.getValue();
		out.setValue(log.isEmpty() ? name : log + "," + name);
		Clients.sendClientCommand(getSelf(), name, "from the server");
	}
}
