/* B110_ZK_6441_ScrollbarWheelListenerLeakTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:05:31 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_ScrollbarWheelListenerLeakTest extends WebDriverTestCase {
	private static final String GRID = "zk.Widget.$('$grid')";

	// the grid refreshes its scrollbar 200 ms after a resize
	private void waitForBar() {
		waitResponse();
		sleep(600);
	}

	private String hasVScroll() {
		return getEval("'' + " + GRID + "._scrollbar.hasVScroll()");
	}

	private int scrollTop() {
		return (int) Math.round(Double.parseDouble(getEval("'' + " + GRID + ".ebody.scrollTop")));
	}

	private void hideAndShowBar() {
		click(jq("$tall"));
		waitForBar();
		assertEquals("false", hasVScroll(), "the tall grid needs no vertical bar");
		click(jq("$small"));
		waitForBar();
		assertEquals("true", hasVScroll(), "the small grid needs a vertical bar");
	}

	@Test
	public void wheelScrollsOneStepAfterTheBarComesBack() {
		connect();
		waitForBar();
		assertEquals("true", hasVScroll(), "the small grid needs a vertical bar");
		hideAndShowBar();
		hideAndShowBar();

		int before = scrollTop();
		eval(GRID + ".ebody.dispatchEvent(new WheelEvent('wheel',"
				+ " {deltaY: 100, deltaMode: 0, bubbles: true, cancelable: true}))");
		waitResponse();
		// step 20 px * wheelAmountStep 3
		assertEquals(60, scrollTop() - before);
	}

	@Test
	public void oneWheelListenerAfterTheBarComesBack() {
		connect();
		waitForBar();
		assertEquals("true", hasVScroll(), "the small grid needs a vertical bar");
		hideAndShowBar();
		hideAndShowBar();

		assertEquals("1", getEval("'' + jq._data(" + GRID + ".ebody, 'events').mousewheel.length"));
	}
}
