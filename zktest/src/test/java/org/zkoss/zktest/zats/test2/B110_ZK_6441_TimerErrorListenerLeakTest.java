/* B110_ZK_6441_TimerErrorListenerLeakTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:58:20 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_TimerErrorListenerLeakTest extends WebDriverTestCase {
	private void openWithRunningTimer() {
		connect();
		waitResponse();
		eval("window.b110z11 = zk.Widget.$('$timer')");
		assertEquals("true", getEval("'' + !!window.b110z11._iid"), "the repeating timer runs");
	}

	// the error handler of the timer stops it on a 410: count how often a failed request reaches the timer
	private String stopsOnAFailedRequest() {
		eval("window.b110z11stops = 0");
		eval("window.b110z11._stop = function () { window.b110z11stops++; }");
		eval("zAu.onResponseError({}, 410)");
		return getEval("'' + window.b110z11stops");
	}

	@Test
	public void restartedTimerHandlesAFailedRequestOnce() {
		openWithRunningTimer();
		click(jq("$restart"));
		waitResponse();
		click(jq("$restart"));
		waitResponse();
		assertEquals("62000", getEval("'' + window.b110z11.getDelay()"));

		assertEquals("1", stopsOnAFailedRequest());
	}

	@Test
	public void detachedTimerHandlesNoFailedRequest() {
		openWithRunningTimer();
		click(jq("$detach"));
		waitResponse();
		assertEquals("false", getEval("'' + !!window.b110z11.desktop"), "the timer is detached");

		assertEquals("0", stopsOnAFailedRequest());
	}
}
