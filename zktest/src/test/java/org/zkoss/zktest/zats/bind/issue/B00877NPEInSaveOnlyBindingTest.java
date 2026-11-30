package org.zkoss.zktest.zats.bind.issue;

import org.junit.jupiter.api.Test;

import org.zkoss.zats.mimic.ComponentAgent;
import org.zkoss.zats.mimic.DesktopAgent;
import org.zkoss.zktest.zats.ZATSTestCase;

public class B00877NPEInSaveOnlyBindingTest extends ZATSTestCase {
	@Test
	public void test() {
		DesktopAgent desktop = connect();
		
		ComponentAgent msg = desktop.query("#msg");
		ComponentAgent tb = desktop.query("#tb");
		
		tb.type("abc");
		
		tb.type("Lin");
	}
}
