/* B110_ZK_6440_AuCatchCoversProcessingTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:00:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_AuCatchCoversProcessingTest extends WebDriverTestCase {
	@Test
	public void failedCommandDoesNotAskToResend() {
		connect();
		waitResponse();
		eval("(function () { window.k2Confirms = [];"
				+ " jq.confirm = function (msg) { window.k2Confirms.push(msg); return false; }; })()");
		click(jq("$btn"));
		waitResponse();
		sleep(300);
		assertTrue(jq(".z-error").exists(), "the failed command is reported");
		assertEquals("", getEval("window.k2Confirms.join('|')"));
	}
}
