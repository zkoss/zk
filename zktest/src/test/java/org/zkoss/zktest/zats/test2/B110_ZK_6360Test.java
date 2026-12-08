/* B110_ZK_6360Test.java

		Purpose:

		Description:

		History:
				Tue Dec 08 11:34:18 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6360Test extends WebDriverTestCase {

	private void open(String box) {
		click(jq("$" + box).find(".z-daterangebox-button"));
		waitResponse();
		assertTrue(Boolean.parseBoolean(getEval("zk.Widget.$('$" + box + "')._rangePopup._isOpen")),
				"pre-condition: the popup of " + box + " must be open");
	}

	private void cancel() {
		click(jq(".z-daterangebox-popup-cancel:visible"));
		waitResponse();
	}

	private int maxWeekRows(String box) {
		return Integer.parseInt(getEval("(function(){var m = 0;"
				+ "zk.Widget.$('$" + box + "')._rangePopup._panels.forEach(function(c){"
				+ "var r = 0; for (var j = 0; j < 6; j++) { var w = c.$n('w' + j);"
				+ " if (w && w.style.display !== 'none') r++; }"
				+ " m = Math.max(m, r); }); return m;})()"));
	}

	private double popupRect(String box, String side) {
		return Double.parseDouble(getEval("zk.Widget.$('$" + box + "')._rangePopup.$n()"
				+ ".getBoundingClientRect()." + side));
	}

	private double boxRect(String box, String side) {
		return Double.parseDouble(getEval("jq('$" + box + "')[0].getBoundingClientRect()." + side));
	}

	private boolean cancelPainted() {
		return Boolean.parseBoolean(getEval("(function(){var c = jq('.z-daterangebox-popup-cancel:visible')[0],"
				+ " r = c.getBoundingClientRect(), hit = document.elementFromPoint(r.left + r.width / 2, r.bottom - 2);"
				+ " return !!hit && c.contains(hit);})()"));
	}

	private double weekHeight(String box) {
		return Double.parseDouble(getEval("zk.Widget.$('$" + box + "')._rangePopup._panels[0].$n('w0')"
				+ ".getBoundingClientRect().height"));
	}

	private double viewportHeight() {
		return Double.parseDouble(getEval("window.innerHeight"));
	}

	private void assertInViewport(String box) {
		double vh = viewportHeight();
		assertEquals("0", getEval("String(window.scrollY)"), "opening the popup must not scroll the page");
		assertTrue(boxRect(box, "bottom") + popupRect(box, "height") > vh - 8,
				"pre-condition: the popup must not fit below the box, so the viewport clamp decides its place");
		assertTrue(popupRect(box, "top") >= 0, "the popup must start inside the viewport");
		assertTrue(cancelPainted(), "the footer's Cancel button must be painted inside the viewport");
		assertTrue(popupRect(box, "bottom") <= vh,
				"the popup must end inside the viewport: bottom " + popupRect(box, "bottom") + ", viewport " + vh);
	}

	@Test
	public void testReopenAfterMonthGainsSixthRow() {
		connect();
		waitResponse();

		open("reopen");
		assertEquals(5, maxWeekRows("reopen"), "pre-condition: September / October 2026 need five week rows");
		cancel();
		click(jq("$toAugust"));
		waitResponse();

		open("reopen");
		assertEquals(6, maxWeekRows("reopen"), "pre-condition: August 2026 needs six week rows");
		assertInViewport("reopen");
	}

	@Test
	public void testMonthArrowGainsSixthRow() {
		connect();
		waitResponse();

		open("reopen");
		assertEquals(5, maxWeekRows("reopen"), "pre-condition: September / October 2026 need five week rows");
		click(jq(".z-daterangebox-popup .z-calendar-left:visible:first"));
		waitResponse();
		sleep(1000);
		assertEquals(6, maxWeekRows("reopen"), "pre-condition: August 2026 needs six week rows");
		assertInViewport("reopen");
	}

	@Test
	public void testHeightKeptAcrossFiveAndSixRowMonths() {
		connect();
		waitResponse();

		open("reopen");
		assertEquals(5, maxWeekRows("reopen"), "pre-condition: September / October 2026 need five week rows");
		double fiveRows = popupRect("reopen", "height");
		click(jq(".z-daterangebox-popup .z-calendar-left:visible:first"));
		waitResponse();
		sleep(1000);
		assertEquals(6, maxWeekRows("reopen"), "pre-condition: August 2026 needs six week rows");
		assertEquals(fiveRows, popupRect("reopen", "height"), 0.5,
				"switching to a month with six week rows must not change the popup height");
	}

	@Test
	public void testFiveWeeksFillTheSixWeekHeight() {
		connect();
		waitResponse();

		open("reopen");
		assertEquals(5, maxWeekRows("reopen"), "pre-condition: September 2026 needs five week rows");
		double fiveWeeks = weekHeight("reopen");
		click(jq(".z-daterangebox-popup .z-calendar-left:visible:first"));
		waitResponse();
		sleep(1000);
		assertEquals(6, maxWeekRows("reopen"), "pre-condition: August 2026 needs six week rows");
		double sixWeeks = weekHeight("reopen");
		assertEquals(6 * sixWeeks, 5 * fiveWeeks, 1,
				"five week rows must fill the height of six, leaving no blank space: "
						+ fiveWeeks + " px vs " + sixWeeks + " px a row");
	}

	@Test
	public void testReopenWithRebuiltPanels() {
		connect();
		waitResponse();

		open("rebuild");
		assertEquals(5, maxWeekRows("rebuild"), "pre-condition: September 2026 needs five week rows");
		cancel();
		click(jq("$toAugust"));
		waitResponse();

		open("rebuild");
		assertEquals(2, Integer.parseInt(getEval("zk.Widget.$('$rebuild')._rangePopup._panels.length")),
				"pre-condition: the panels must have been rebuilt for two months");
		assertEquals(6, maxWeekRows("rebuild"), "pre-condition: August 2026 needs six week rows");
		assertInViewport("rebuild");
	}

	@Test
	public void testBeforeStartDoesNotCoverBox() {
		connect();
		waitResponse();

		open("before");
		assertEquals(5, maxWeekRows("before"), "pre-condition: September / October 2026 need five week rows");
		cancel();
		click(jq("$toAugust"));
		waitResponse();

		open("before");
		assertEquals(6, maxWeekRows("before"), "pre-condition: August 2026 needs six week rows");
		assertTrue(popupRect("before", "top") >= 0, "the popup must start inside the viewport");
		assertTrue(popupRect("before", "bottom") <= boxRect("before", "top"),
				"a before_start popup must end above the box: popup bottom " + popupRect("before", "bottom")
						+ ", box top " + boxRect("before", "top"));
	}
}
