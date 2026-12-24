/* F110_ZK_6361Init.java

		Purpose:

		Description:

		History:
				Wed Dec 23 12:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.test2;

import java.util.Locale;
import java.util.Map;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.util.DesktopCleanup;
import org.zkoss.zk.ui.util.Initiator;
import org.zkoss.zul.theme.MarbleColorScheme;

public class F110_ZK_6361Init implements Initiator {
	public void doInit(Page page, Map<String, Object> args) {
		final Execution exec = Executions.getCurrent();
		final String apply = exec.getParameter("apply");
		if (apply != null)
			MarbleColorScheme.apply(MarbleColorScheme.Scheme.valueOf(apply.toUpperCase(Locale.ROOT)));
		if (args.containsKey("read"))
			exec.setAttribute("zk6361Read", MarbleColorScheme.getScheme());
		if (exec.getParameter("cleanup") != null)
			exec.getDesktop().addListener((DesktopCleanup) desktop -> desktop.getWebApp().setAttribute("zk6361Cleanup",
					MarbleColorScheme.getScheme() + " " + MarbleColorScheme.getResolvedScheme()));
	}
}
