/* B110_ZK_6155Test.java

		Purpose:

		Description:

		History:
				Mon Dec  7 14:28:12 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.interactions.WheelInput;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6155Test extends WebDriverTestCase {

	@Test
	public void listboxWheel() {
		connect();

		int initial = scrollLeft("$lb");
		double frozenLeft = frozenCellLeft("$lb");

		wheel("$lb", 120, 0, false);
		int afterWheel = scrollLeft("$lb");
		assertTrue(afterWheel > initial, "a horizontal wheel must scroll the listbox; got " + afterWheel);
		assertEquals("true", getEval("window._zk6155Prevented"));
		assertInSync("$lb");
		assertEquals(frozenLeft, frozenCellLeft("$lb"), 1, "frozen columns must stay pinned");

		wheel("$lb", 0, 120, true);
		int afterShiftWheel = scrollLeft("$lb");
		assertTrue(afterShiftWheel > afterWheel, "Shift+wheel must scroll the listbox further; got " + afterShiftWheel);
		assertInSync("$lb");
		assertEquals(frozenLeft, frozenCellLeft("$lb"), 1, "frozen columns must stay pinned");

		wheel("$lb", 2, 40, false);
		assertEquals(afterShiftWheel, scrollLeft("$lb"), "a vertical wheel must not scroll horizontally");
		assertEquals("false", getEval("window._zk6155Prevented"));

		String start = getEval("zk.$('$lbFrozen').getStart()");
		assertTrue(Integer.parseInt(start) > 1, "the frozen start must follow the wheel; got " + start);
		click(jq("$showStart"));
		waitResponse();
		assertEquals(start, jq("$start").text());
	}

	@Test
	public void listboxRealWheel() {
		connect();

		int initial = scrollLeft("$lb");
		getActions().scrollFromOrigin(WheelInput.ScrollOrigin.fromElement(toElement(jq("@listcell:eq(3)"))), 120, 0)
				.perform();
		waitResponse();
		assertTrue(scrollLeft("$lb") > initial, "a horizontal wheel must scroll the listbox; got " + scrollLeft("$lb"));
		assertInSync("$lb");
	}

	@Test
	public void diagonalWheel() {
		connect();

		wheel("$lb", 0, 80, true);
		assertEquals(0, scrollTop("$lb"), "Shift+wheel must not scroll vertically");

		int afterShiftWheel = scrollLeft("$lb");
		wheel("$lb", 60, 20, false);
		assertTrue(scrollLeft("$lb") > afterShiftWheel, "a diagonal swipe must scroll horizontally; got " + scrollLeft("$lb"));
		assertEquals(20, scrollTop("$lb"), "a diagonal swipe must keep its vertical part");
	}

	@Test
	public void diagonalRealWheel() {
		connect();

		int initial = scrollLeft("$lb");
		getActions().scrollFromOrigin(WheelInput.ScrollOrigin.fromElement(toElement(jq("@listcell:eq(3)"))), 60, 20)
				.perform();
		waitResponse();
		assertTrue(scrollLeft("$lb") > initial, "a diagonal swipe must scroll horizontally; got " + scrollLeft("$lb"));
		assertEquals(20, scrollTop("$lb"), 1, "a diagonal swipe must scroll the body vertically, once");
	}

	@Test
	public void headerAndFooterWheel() {
		connect();

		int initial = scrollLeft("$lb");
		wheelOn("jq('@listheader:eq(5)')[0]", 0, 80, true);
		assertTrue(scrollLeft("$lb") > initial, "Shift+wheel over the header must scroll the listbox; got " + scrollLeft("$lb"));
		assertEquals("true", getEval("window._zk6155Prevented"));
		assertInSync("$lb");

		wheelOn("jq('@footer:eq(3)')[0]", 120, 0, false);
		assertTrue(scrollLeft("$grid") > 0, "a horizontal wheel over the footer must scroll the grid");
		assertInSync("$grid");
		assertEquals(scrollLeft("$grid"), round(getEval("zk.$('$grid').efoot.scrollLeft")),
				"the footer must follow the body");
	}

	@Test
	public void gridWheel() {
		connect();
		assertShiftWheelScrolls("$grid");
	}

	@Test
	public void treeWheel() {
		connect();
		assertShiftWheelScrolls("$tree");
	}

	private void assertShiftWheelScrolls(String mesh) {
		double frozenLeft = frozenCellLeft(mesh);
		wheel(mesh, 0, 80, true);
		assertTrue(scrollLeft(mesh) > 0, mesh + ": Shift+wheel must scroll horizontally");
		assertInSync(mesh);
		assertEquals(frozenLeft, frozenCellLeft(mesh), 1, mesh + ": frozen columns must stay pinned");
	}

	@Test
	public void legacyFrozen() {
		connect();

		double frozenLeft = frozenCellLeft("$grid2");
		wheel("$grid2", 120, 0, false);
		assertEquals(0, scrollLeft("$grid2"));
		assertTrue(Integer.parseInt(getEval("zk.$('$grid2').frozen.getStart()")) > 0);
		assertEquals(frozenLeft, frozenCellLeft("$grid2"), 1, "frozen columns must stay pinned");
	}

	@Test
	public void nestedScroller() {
		connect();

		wheelOn("jq('$inner')[0]", 60, 0, false);
		assertEquals(0, scrollLeft("$grid"));
		assertEquals("false", getEval("window._zk6155Prevented"));
	}

	@Test
	public void nestedVerticalScroller() {
		connect();

		wheelOn("jq('$memo')[0]", 60, 20, false);
		assertTrue(scrollLeft("$grid") > 0, "a diagonal swipe over the address must scroll the grid");
		assertEquals(20, round(getEval("jq('$memo')[0].scrollTop")),
				"the vertical part must scroll the address box, not the body");
	}

	@Test
	public void detachFrozen() {
		connect();

		click(jq("$detach"));
		waitResponse();
		assertDetached();
	}

	@Test
	public void detachReplacedFrozen() {
		connect();

		click(jq("$invalidate"));
		waitResponse();
		click(jq("$detach"));
		waitResponse();
		assertDetached();
	}

	private void assertDetached() {
		assertEquals("auto", getEval(body("$grid") + ".style.overflowX"));
		wheel("$grid", 120, 0, false);
		assertEquals("false", getEval("window._zk6155Prevented"), "the wheel handler must be gone");
		assertEquals(0, scrollLeft("$grid"));
		wheelOn("zk.$('$grid').ehead", 120, 0, false);
		assertEquals("false", getEval("window._zk6155Prevented"), "the header wheel handler must be gone");
	}

	private void assertInSync(String mesh) {
		assertEquals(scrollLeft(mesh), round(getEval("zk.$('" + mesh + "').frozen.$n('scrollX').scrollLeft")),
				mesh + ": the frozen scrollbar must follow the body");
		assertEquals(scrollLeft(mesh), round(getEval("zk.$('" + mesh + "').ehead.scrollLeft")),
				mesh + ": the header must follow the body");
	}

	private static String body(String mesh) {
		return "zk.$('" + mesh + "').ebody";
	}

	private int scrollLeft(String mesh) {
		return round(getEval(body(mesh) + ".scrollLeft"));
	}

	private int scrollTop(String mesh) {
		return round(getEval(body(mesh) + ".scrollTop"));
	}

	private static int round(String value) {
		return (int) Math.round(Double.parseDouble(value));
	}

	private double frozenCellLeft(String mesh) {
		return Double.parseDouble(getEval("zk.$('" + mesh + "').ebodyrows.rows[0].cells[0].getBoundingClientRect().left"));
	}

	private void wheel(String mesh, int deltaX, int deltaY, boolean shiftKey) {
		wheelOn(body(mesh), deltaX, deltaY, shiftKey);
	}

	private void wheelOn(String node, int deltaX, int deltaY, boolean shiftKey) {
		eval("(function () {"
				+ " var e = new WheelEvent('wheel', {deltaX: " + deltaX + ", deltaY: " + deltaY
				+ ", deltaMode: 0, shiftKey: " + shiftKey + ", bubbles: true, cancelable: true});"
				+ " " + node + ".dispatchEvent(e);"
				+ " window._zk6155Prevented = e.defaultPrevented;"
				+ " })()");
		waitResponse();
	}
}
