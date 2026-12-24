/* B110_ZK_6428Test.java

		Purpose:

		Description:

		History:
				Fri Dec 18 13:44:46 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6428Test extends WebDriverTestCase {
	@Test
	public void headerCheckboxShowsPointer() {
		connect();
		assertAll(
				() -> assertEquals("pointer", cursor(".z-listitem-checkable"), "listbox row checkbox"),
				() -> assertEquals("pointer", cursor(".z-listitem-selected .z-listitem-icon"), "listbox row check icon"),
				() -> assertEquals("pointer", cursor(".z-listheader-checkable"), "listbox header checkbox"),
				() -> assertEquals("pointer", cursor(".z-listheader-checkable .z-listheader-icon"), "listbox header check icon"),
				() -> assertEquals("pointer", cursor(".z-treerow-checkable"), "tree row checkbox"),
				() -> assertEquals("pointer", cursor(".z-treerow-selected .z-treerow-icon"), "tree row check icon"),
				() -> assertEquals("pointer", cursor(".z-treecol-checkable"), "tree header checkbox"),
				() -> assertEquals("pointer", cursor(".z-treecol-checkable .z-treecol-icon"), "tree header check icon"));
	}

	@Test
	public void headerCheckboxKeepsResizeCursorInTheResizeZone() {
		connect();
		assertAll(
				() -> assertEquals("col-resize", sizingCursor("listheader", ".z-listheader-checkable"), "listbox header checkbox"),
				() -> assertEquals("col-resize", sizingCursor("listheader", ".z-listheader-checkable .z-listheader-icon"), "listbox header check icon"),
				() -> assertEquals("col-resize", sizingCursor("treecol", ".z-treecol-checkable"), "tree header checkbox"),
				() -> assertEquals("col-resize", sizingCursor("treecol", ".z-treecol-checkable .z-treecol-icon"), "tree header check icon"));
	}

	// ZK toggles the -sizing class on the header while the pointer is within the resize zone
	private String sizingCursor(String header, String selector) {
		return getEval("(function(){var h=document.querySelector('.z-" + header + "');h.classList.add('z-" + header + "-sizing');"
				+ "var c=getComputedStyle(document.querySelector('" + selector + "')).cursor;h.classList.remove('z-" + header + "-sizing');return c})()");
	}

	private String cursor(String selector) {
		return getEval("getComputedStyle(document.querySelector('" + selector + "')).cursor");
	}
}
