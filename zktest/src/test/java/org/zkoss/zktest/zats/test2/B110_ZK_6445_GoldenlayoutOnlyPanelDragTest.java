/* B110_ZK_6445_GoldenlayoutOnlyPanelDragTest.java

		Purpose:

		Description:

		History:
				Tue Dec 29 12:47:24 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutOnlyPanelDragTest extends WebDriverTestCase {
	@Test
	public void onlyPanelIsBackInTheLayoutAfterTheDrop() {
		connect();
		waitResponse();
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");
		assertEquals("A, [A], A=A", state("Gl"));
	}

	@Test
	public void onlyPanelCanBeDraggedAgain() {
		connect();
		waitResponse();
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");
		assertEquals("A, [A], A=A", state("Gl"));
	}

	@Test
	public void lastPanelLeftIsBackInTheLayoutAfterTheDrop() {
		connect();
		waitResponse();
		closeTab("Panel C");
		closeTab("Panel D");
		assertEquals("B, [B], B=B", state("Gh"));

		dropInItsLayout("Panel B", "gh");
		assertFills("gh", "B");
		assertEquals("B, [B], B=B", state("Gh"));
	}

	@Test
	public void panelAddedAfterTheDropIsPlacedBesideTheOnlyPanel() {
		connect();
		waitResponse();
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");

		click(jq("$addE"));
		waitResponse();
		assertNoError();
		assertEquals("row[A,E]", tree("gl"));
		assertEquals("A E, [A, E], A=A E=E", state("Gl"));
	}

	@Test
	public void panelStackedAfterTheDropIsATabBesideTheOnlyPanel() {
		connect();
		waitResponse();
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");

		click(jq("$stackF"));
		waitResponse();
		assertNoError();
		assertEquals("A+F", tree("gl"));
		assertEquals("A, [A], A=A F=A", state("Gl"));
	}

	@Test
	public void layoutIsRedrawnAfterTheDrop() {
		connect();
		waitResponse();
		dropInItsLayout("Panel A", "gl");
		assertFills("gl", "A");

		click(jq("$redraw"));
		waitResponse();
		assertFills("gl", "A");
		assertEquals("A, [A], A=A", state("Gl"));
	}

	private void dropInItsLayout(String title, String layout) {
		WebElement target = toElement(jq("$" + layout));
		getActions().moveToElement(toElement(jq(".lm_title:contains(" + title + ")")))
				.clickAndHold()
				.moveByOffset(15, 15)
				.moveToElement(target)
				.release()
				.perform();
		waitResponse();
	}

	private void closeTab(String title) {
		click(jq(".lm_tab:contains(" + title + ") .lm_close_tab"));
		waitResponse();
	}

	// the panel is the only item of the layout, and as large as the layout is
	private void assertFills(String layout, String panel) {
		assertFalse(jq(".lm_dragProxy").exists(), "the panel is still being dragged");
		assertNoError();
		assertEquals(panel, tree(layout));
		assertEquals("text of " + panel, jq("$" + layout + " .z-goldenpanel").text().trim());
		assertEquals(600, jq("$" + layout + " .lm_stack").outerWidth(), 2);
		assertEquals(200, jq("$" + layout + " .lm_stack").outerHeight(), 2);
		assertTrue(jq("$" + layout + " .z-goldenpanel").isVisible());
	}

	// the items of a layout: a row or a column with its items, a stack as the titles of its panels
	private String tree(String id) {
		return getEval("(function f(i) { return !i ? 'empty' : i.isStack ? i.contentItems.map(function (c) { return c.config.title.replace('Panel ', ''); }).join('+')"
				+ " : i.type + '[' + i.contentItems.map(f).join(',') + ']'; })(zk.Widget.$('$" + id + "')._goldenLayout.root.contentItems[0])");
	}

	private String state(String layout) {
		click(jq("$show"));
		waitResponse();
		assertNoError();
		return jq("$state" + layout).text();
	}

	private void assertNoError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}
}
