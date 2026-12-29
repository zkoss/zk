/* B110_ZK_6445_GoldenlayoutGetpanelsBoundsTest.java

		Purpose:

		Description:

		History:
				Tue Dec 29 13:28:45 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutGetpanelsBoundsTest extends WebDriverTestCase {
	@Test
	public void everyCellOfTheAreasGivesItsPanel() {
		connect();
		waitResponse();
		press("cells");
		assertEquals("A B C", jq("$wide").text());
		assertEquals("D E/D F/D G", jq("$tall").text());
	}

	@Test
	public void indexOutsideTheAreasGivesAUiExceptionWithTheLimits() {
		connect();
		waitResponse();
		press("outside");
		assertEquals("UiException: Index out of bound, 3 > max col 2, 0 > max row 0"
				+ " | UiException: Index out of bound, 0 > max col 2, 1 > max row 0", jq("$wide").text());
		assertEquals("UiException: Index out of bound, 2 > max col 1, 0 > max row 2"
				+ " | UiException: Index out of bound, 0 > max col 1, 3 > max row 2", jq("$tall").text());
		assertEquals("UiException: Index out of bound, 0 > max col -1, 0 > max row -1", jq("$none").text());
	}

	@Test
	public void panelIsMovedToALocationInTheLastColumn() {
		connect();
		waitResponse();
		press("moveA");
		assertEquals("row[B,C,A]", tree("gl"));
	}

	@Test
	public void panelIsAddedToALocationInTheLastRow() {
		connect();
		waitResponse();
		press("addH");
		assertEquals("row[D,column[E,F,G,H]]", tree("gh"));
	}

	private void press(String button) {
		click(jq("$" + button));
		waitResponse();
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}

	// the items of a layout: a row or a column with its items, a stack as the titles of its panels
	private String tree(String id) {
		return getEval("(function f(i) { return !i ? 'empty' : i.isStack ? i.contentItems.map(function (c) { return c.config.title.replace('Panel ', ''); }).join('+')"
				+ " : i.type + '[' + i.contentItems.map(f).join(',') + ']'; })(zk.Widget.$('$" + id + "')._goldenLayout.root.contentItems[0])");
	}
}
