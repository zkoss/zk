/* B110_ZK_6442_GridStackingCellMarksTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_GridStackingCellMarksTest extends WebDriverTestCase {
	private static final String HIDDEN = "z-cell-hide-stacking";

	@Test
	public void removedColumnsLeaveNoStamps() {
		connect();
		waitResponse();
		assertTrue(jq("$first").hasClass("z-grid--stacking"));
		assertEquals("Name", label("firstRow", 0));
		assertEquals("true", hidden("firstRow", 1));

		click(jq("$removeColumns"));
		waitResponse();
		sleep(200);
		assertEquals("null", label("firstRow", 0));
		assertEquals("false", hidden("firstRow", 1));
		assertNotEquals("none", getEval("getComputedStyle(" + cell("firstRow", 1) + ").display"));
	}

	@Test
	public void footerWithOnlyAnImageIsShown() {
		connect();
		waitResponse();
		assertTrue(jq("$second").hasClass("z-grid--stacking"));
		assertTrue(jq("$emptyFooter").hasClass(HIDDEN));
		assertFalse(jq("$imageFooter").hasClass(HIDDEN));
		assertNotEquals("none", jq("$imageFooter").css("display"));
	}

	@Test
	public void nestedGridInAFooterKeepsItsOwnLabels() {
		connect();
		waitResponse();
		assertTrue(jq("$outer").hasClass("z-grid--stacking"));
		assertTrue(jq("$inner").hasClass("z-grid--stacking"));

		click(jq("$addRow"));
		waitResponse();
		sleep(200);
		assertEquals("Outer-A", label("addedRow", 0));
		assertEquals("Inner-X", label("innerRow", 0));
		assertEquals("Inner-Y", label("innerRow", 1));
	}

	private String label(String row, int index) {
		return getEval("'' + " + cell(row, index) + ".getAttribute('data-label')");
	}

	private String hidden(String row, int index) {
		return getEval("'' + " + cell(row, index) + ".classList.contains('" + HIDDEN + "')");
	}

	// "$row > td" finds nothing: ZK resolves a td to the widget of its content, not to the row
	private static String cell(String row, int index) {
		return "zk.Widget.$('$" + row + "').$n().cells[" + index + "]";
	}
}
