/* B110_ZK_6443_TouchChosenboxResizeListener_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6443_TouchChosenboxResizeListener_TabletTest extends TabletWebDriverTestCase {
	private int open() {
		connect("/test2/B110-ZK-6443-TouchChosenboxResizeListener.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		assertEquals("true", getEval("'' + !!zk.Widget.$('$cb')._scrollbar"), "the tablet chosenbox must be in use");
		return resizeListeners();
	}

	private int resizeListeners() {
		return Integer.parseInt(getEval("'' + ((jq._data(window, 'events') || {}).resize || []).length"));
	}

	@Test
	public void removedChosenboxStopsListening() {
		int before = open();
		click(jq("$remove"));
		waitResponse();
		assertFalse(jq("$cb").exists(), "the chosenbox must be gone");
		assertEquals(before - 1, resizeListeners(), "resize listeners of the window after the removal");
	}

	@Test
	public void rerenderedChosenboxListensOnce() {
		int before = open();
		eval("zk.Widget.$('$cb').rerender()");
		waitResponse();
		assertEquals(before, resizeListeners(), "resize listeners of the window after a rerender");
	}
}
