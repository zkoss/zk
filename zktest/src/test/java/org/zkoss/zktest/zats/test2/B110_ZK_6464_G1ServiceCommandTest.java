/* B110_ZK_6464_G1ServiceCommandTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:14:22 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6464_G1ServiceCommandTest extends WebDriverTestCase {
	@Test
	public void duplicateIgnoreSendsTheCommandOnce() {
		assertReceived("dup", "dup");
	}

	@Test
	public void repeatIgnoreSendsTheCommandOnce() {
		assertReceived("rep", "rep");
	}

	@Test
	public void withoutAnOptionTheCommandIsSentTwice() {
		assertReceived("plain", "plain,plain");
	}

	@Test
	public void afterRunsTheCallbackOfTheCommand() {
		connect();
		waitResponse();
		click(jq("$echo"));
		waitResponse();
		assertEquals("echo from the server", getZKLog());
	}

	private void assertReceived(String button, String expected) {
		connect();
		waitResponse();
		click(jq("$" + button));
		waitResponse();
		assertEquals(expected, jq("$out").text());
	}
}
