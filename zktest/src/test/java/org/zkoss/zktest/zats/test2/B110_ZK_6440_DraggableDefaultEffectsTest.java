/* B110_ZK_6440_DraggableDefaultEffectsTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:55:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_DraggableDefaultEffectsTest extends WebDriverTestCase {
	private int left(String id) {
		return Integer.parseInt(getEval("'' + zk.Widget.$('$" + id + "').$n().offsetLeft"));
	}

	private void drag(String id, int x, int y) {
		getActions().clickAndHold(toElement(jq("$" + id)))
				.moveByOffset(10, y == 0 ? 0 : 5)
				.moveByOffset(x - 10, y == 0 ? 0 : y - 5)
				.release()
				.perform();
	}

	@Test
	public void defaultEndEffectRestoresTheNode() {
		connect();
		waitResponse();
		int start = left("box");
		drag("box", 60, 30);
		sleep(1000);
		int first = left("box");
		assertTrue(first > start, "the box was dragged: " + start + " -> " + first);
		assertEquals("1", getEval("'' + jq('$box').css('opacity')"));
		drag("box", 60, 30);
		sleep(1000);
		assertTrue(left("box") > first, "the box can be dragged again: " + first + " -> " + left("box"));
	}

	@Test
	public void booleanRevertMovesTheNodeBackAlongOneAxis() {
		connect();
		waitResponse();
		int start = left("rev");
		drag("rev", 60, 0);
		sleep(1500);
		assertEquals("true", getEval("'' + window.b110ZkK11Moved"), "the box was dragged");
		assertEquals(start, left("rev"));
		assertEquals("1", getEval("'' + jq('$rev').css('opacity')"));
	}
}
