/* B110_ZK_6441_WindowSizableListenerLeakTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:22:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_WindowSizableListenerLeakTest extends WebDriverTestCase {
	@Test
	public void sizableOffRemovesTheMouseListeners() {
		connect();
		waitResponse();
		int move = listeners("mousemove"), out = listeners("mouseout");
		assertTrue(move > 0 && out > 0, "a sizable window listens to mousemove and mouseout");
		click(jq("$off"));
		waitResponse();
		assertEquals(move - 1, listeners("mousemove"));
		assertEquals(out - 1, listeners("mouseout"));
	}

	@Test
	public void sizableOnAgainAddsNoSecondListener() {
		connect();
		waitResponse();
		int move = listeners("mousemove"), out = listeners("mouseout");
		click(jq("$off"));
		waitResponse();
		click(jq("$on"));
		waitResponse();
		assertEquals(move, listeners("mousemove"));
		assertEquals(out, listeners("mouseout"));
	}

	private int listeners(String type) {
		return Integer.parseInt(getEval("'' + ((jq._data(zk.Widget.$('$win').$n(), 'events') || {})['" + type + "'] || []).length"));
	}
}
