/* B110_ZK_6423_6Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 18:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_6Test extends WebDriverTestCase {
	@Test
	public void testGridRowShownLater() {
		assertRightCellsUnderHeaders("grid", ".z-columns", ".z-row");
	}

	@Test
	public void testListitemShownLater() {
		assertRightCellsUnderHeaders("listbox", ".z-listhead", ".z-listitem");
	}

	@Test
	public void testShortFirstRow() {
		assertRightCellsUnderHeaders("shortRow", ".z-columns", ".z-row");
	}

	@Test
	public void testShortAuxhead() {
		connect("/test2/B110-ZK-6423-5.zul");
		waitResponse();
		sleep(500);

		assertEquals("0", columnOffsets("shortAuxhead", 4), "last body cell left - header left");
		scrollToEnd("shortAuxhead");
		assertEquals("0", columnOffsets("shortAuxhead", 4), "last body cell left - header left, scrolled");
	}

	@Test
	public void testShortLaterRow() {
		connect("/test2/B110-ZK-6423-5.zul");
		waitResponse();
		sleep(500);

		assertShortLaterRow("");
		scrollToEnd("shortLaterRow");
		assertShortLaterRow(", scrolled");
	}

	private void assertShortLaterRow(String when) {
		int overlap = Integer.parseInt(getEval("(function (c) {"
				+ "return Math.round(c[2].getBoundingClientRect().right - c[3].getBoundingClientRect().left);"
				+ "})(jq('$shortLaterRow .z-row')[1].cells)"));
		assertTrue(overlap <= 1, "short row, right-frozen cells overlap by " + overlap + "px" + when);
		assertEquals("0 0", columnOffsets("shortLaterRow", 3), "column 3: full rows left - header left" + when);
		assertEquals("0 0", columnOffsets("shortLaterRow", 4), "column 4: full rows left - header left" + when);
	}

	private void scrollToEnd(String id) {
		jq("$" + id + " .z-frozen-inner").scrollLeft(100000);
		waitResponse();
		sleep(500);
	}

	// per full row (five cells), the left of its cell from the header's
	private String columnOffsets(String id, int column) {
		return getEval("jq('$" + id + " .z-row').get().filter(function (tr) {"
				+ "return tr.cells.length === 5;"
				+ "}).map(function (tr) {"
				+ "return Math.round(tr.cells[" + column + "].getBoundingClientRect().left"
				+ " - jq('$" + id + " .z-columns')[0].cells[" + column + "].getBoundingClientRect().left);"
				+ "}).join(' ')");
	}

	// checks the last row, which has all six cells
	private void assertRightCellsUnderHeaders(String id, String head, String row) {
		connect("/test2/B110-ZK-6423-5.zul");
		waitResponse();
		sleep(500);

		click(jq("$show"));
		waitResponse();
		sleep(500);

		assertEquals("0 0", offsets(id, head, row), "right-frozen cell left - header left");
		jq("$" + id + " .z-frozen-inner").scrollLeft(100000);
		waitResponse();
		sleep(500);
		assertEquals("0 0", offsets(id, head, row), "right-frozen cell left - header left, scrolled");
	}

	private String offsets(String id, String head, String row) {
		return getEval("[4, 5].map(function (i) {"
				+ "return Math.round(jq('$" + id + " " + row + "').last()[0].cells[i].getBoundingClientRect().left"
				+ " - jq('$" + id + " " + head + "')[0].cells[i].getBoundingClientRect().left);"
				+ "}).join(' ')");
	}
}
