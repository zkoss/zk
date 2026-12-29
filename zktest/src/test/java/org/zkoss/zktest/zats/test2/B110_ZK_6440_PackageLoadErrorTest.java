/* B110_ZK_6440_PackageLoadErrorTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_PackageLoadErrorTest extends WebDriverTestCase {
	// the script fails after a network round trip: wait for the report, six seconds at most
	private void waitForTheReport() {
		for (int i = 0; i < 60 && !(jq(".z-error").exists() && "0".equals(getEval("'' + zk.loading"))); i++)
			sleep(100);
	}

	@Test
	public void missingPackageIsReportedAndNotWaitedFor() {
		connect();
		waitResponse();
		eval("zk.load('b110zkk3.nosuch')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
		assertEquals("false", getEval("'' + zk.isLoaded('b110zkk3.nosuch', true)"));
	}

	@Test
	public void missingNamedScriptIsReportedAndNotWaitedFor() {
		connect();
		waitResponse();
		eval("zk.loadScript('/b110-zk-k3-no-such-context/nosuch.js', 'b110zkk3.script')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
	}

	@Test
	public void missingPackageIsReportedBeforeTheMessagesAreLoaded() {
		connect();
		waitResponse();
		eval("window.msgzk = undefined");
		eval("zk.load('b110zkk3.early')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
		assertTrue(jq(".z-error").text().contains("b110zkk3"), "the report names the script");
	}
}
