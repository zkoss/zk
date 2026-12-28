/* B110_ZK_6442_CoachmarkTargetClickListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_CoachmarkTargetClickListenerTest extends WebDriverTestCase {
	@Test
	public void clickListenerLeavesTheTargetOnClose() {
		connect();
		waitResponse();
		int closed = clickListeners();

		for (int round = 1; round <= 3; round++) {
			click(jq("$open"));
			waitResponse(true);
			assertTrue(jq(".z-coachmark-open").exists());
			assertEquals(closed + 1, clickListeners());

			click(jq("$target"));
			waitResponse(true);
			assertFalse(jq(".z-coachmark-open").exists());
			assertEquals(String.valueOf(round), jq("$count").text());
			assertEquals(closed, clickListeners());
		}
	}

	@Test
	public void closedCoachmarkFiresNothingForATargetClick() {
		connect();
		waitResponse();
		eval("(function (w) { var fire = w.fire; window.b110E3 = 0;"
				+ " w.fire = function (name) { if (name == 'onTargetClick') window.b110E3++;"
				+ " return fire.apply(this, arguments); }; })(zk.Widget.$('$mark'))");

		click(jq("$open"));
		waitResponse(true);
		click(jq("$target"));
		waitResponse(true);
		assertFalse(jq(".z-coachmark-open").exists());
		assertEquals("1", getEval("'' + window.b110E3"));

		click(jq("$target"));
		waitResponse(true);
		assertEquals("1", getEval("'' + window.b110E3"));
	}

	// the number of jQuery click listeners on the node of the target button
	private int clickListeners() {
		return Integer.parseInt(getEval(
				"'' + ((jq._data(zk.Widget.$('$target').$n(), 'events') || {}).click || []).length"));
	}
}
