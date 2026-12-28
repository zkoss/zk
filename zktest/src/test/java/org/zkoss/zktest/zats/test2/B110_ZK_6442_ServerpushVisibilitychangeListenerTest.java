/* B110_ZK_6442_ServerpushVisibilitychangeListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_ServerpushVisibilitychangeListenerTest extends WebDriverTestCase {
	private static final String PUSH = "zk.Desktop.$()._cmsp";

	@Test
	public void stoppedServerPushLeavesTheDocument() {
		connect();
		waitResponse();
		int before = visibilityListeners();

		click(jq("$start"));
		waitResponse();
		waitUntilPushIs("object");
		assertEquals(before + 1, visibilityListeners());

		click(jq("$stop"));
		waitResponse();
		waitUntilPushIs("undefined");
		assertEquals(before, visibilityListeners());
	}

	@Test
	public void stoppedServerPushIgnoresAVisibilityChange() {
		connect();
		waitResponse();
		click(jq("$start"));
		waitResponse();
		waitUntilPushIs("object");
		eval("window.b110E10 = " + PUSH);

		click(jq("$stop"));
		waitResponse();
		waitUntilPushIs("undefined");

		// start is what a visible page calls, _createXHR what a hidden page calls
		assertEquals("0", getEval("(function () {"
				+ " var push = window.b110E10, calls = 0;"
				+ " push.start = function () { calls++; };"
				+ " push._createXHR = function () {"
				+ "  calls++;"
				+ "  return {open: function () {}, setRequestHeader: function () {}, send: function () {}};"
				+ " };"
				+ " document.dispatchEvent(new Event('visibilitychange'));"
				+ " return '' + calls;"
				+ "})()"));
	}

	private void waitUntilPushIs(String type) {
		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(d -> type.equals(getEval("typeof " + PUSH)));
	}

	// the number of jQuery visibilitychange listeners on the document
	private int visibilityListeners() {
		return Integer.parseInt(getEval(
				"'' + ((jq._data(document, 'events') || {}).visibilitychange || []).length"));
	}
}
