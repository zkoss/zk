/* B110_ZK_6440_AuProcessPhaseStaleTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 21:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_AuProcessPhaseStaleTest extends WebDriverTestCase {
	@Test
	public void skippedCommandLeavesNoProcessPhase() {
		connect();
		waitResponse();
		assertEquals(0, jq(".z-listitem-checkable").length());
		click(jq("$btn"));
		waitResponse();
		sleep(500);
		assertEquals("undefined", getEval("'' + zAu.processPhase"));
		assertEquals(2, jq(".z-listitem-checkable").length());
	}
}
