/* B110_ZK_6444_BinderUnafterInCallbackVM.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.test2;

import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ToClientCommand;

@ToClientCommand({"once", "again", "gone"})
public class B110_ZK_6444_BinderUnafterInCallbackVM {
	@Command
	public void once() {
	}

	@Command
	public void again() {
	}

	@Command
	public void gone() {
	}
}
