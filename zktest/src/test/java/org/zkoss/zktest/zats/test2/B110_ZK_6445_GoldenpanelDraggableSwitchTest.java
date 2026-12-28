/* B110_ZK_6445_GoldenpanelDraggableSwitchTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 09:56:06 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelDraggableSwitchTest extends WebDriverTestCase {
	private static final String START = "[Panel A][Panel B][Panel C]";
	// the stacks from left to right, each with the titles of its tabs in alphabetical order
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '['"
			+ " + jq(this).find('.lm_title').map(function () { return jq(this).text(); }).get().sort().join(',') + ']'; }).get().join('')";

	@Test
	public void tabThatReplacesTheTabOfAPanelFollowsDraggable() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		// a change of closable replaces the stack of the panel and its tab
		click(jq("$closableA"));
		waitResponse();
		dragTab("Panel A", "Panel C");
		assertEquals(START, getEval(LAYOUT), "the new tab of a panel that is not draggable is dragged");

		click(jq("$onA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the client");
		dragTab("Panel A", "Panel C");
		assertEquals("[Panel B][Panel A,Panel C]", getEval(LAYOUT));
		assertEquals("A", jq("$drops").text(), "onPanelDrop is sent for the new tab");
	}

	@Test
	public void panelCreatedNotDraggableBecomesDraggable() {
		connect();
		waitResponse();
		dragTab("Panel C", "Panel B");
		assertEquals(START, getEval(LAYOUT), "a panel created with draggable=false is dragged");

		click(jq("$onC"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the client");
		dragTab("Panel C", "Panel B");
		assertEquals("[Panel A][Panel B,Panel C]", getEval(LAYOUT));
		assertEquals("C", jq("$drops").text());
	}

	@Test
	public void panelMadeNotDraggableCanBeClosed() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		click(jq(".lm_tab:contains(Panel A) .lm_close_tab"));
		waitResponse();
		assertNoJSError();
		assertEquals("[Panel B][Panel C]", getEval(LAYOUT), "the tab of the closed panel is still shown");
	}

	@Test
	public void panelMadeNotDraggableCanBeMoved() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		click(jq("$moveA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "movePanel fails on the client");
		assertEquals("[Panel A,Panel B][Panel C]", getEval(LAYOUT));

		dragTab("Panel A", "Panel C");
		assertEquals("[Panel A,Panel B][Panel C]", getEval(LAYOUT), "the moved panel is dragged though it is not draggable");
	}

	@Test
	public void layoutWithAPanelMadeNotDraggableCanBeRedrawn() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		click(jq("$redraw"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "the layout fails to unbind on the client");
		assertEquals(START, getEval(LAYOUT));

		dragTab("Panel A", "Panel C");
		assertEquals(START, getEval(LAYOUT), "the panel is dragged after the redraw though it is not draggable");
	}

	@Test
	public void pressOnATabThatIsNotDraggableStartsNoDrag() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		dragTab("Panel A", "Panel C");
		assertEquals(START, getEval(LAYOUT));

		// a press taken as the start of a drag makes the layout remove the area of A when B is closed
		click(jq(".lm_tab:contains(Panel B) .lm_close_tab"));
		waitResponse();
		click(jq("$showAreas"));
		waitResponse();
		assertEquals("A C", jq("$areas").text().trim());
	}

	@Test
	public void panelDroppedOnAStackCanSwitchDraggable() {
		connect();
		waitResponse();
		// a drop on the tabs of a stack gives the item of the panel the id of that stack
		dragTab("Panel A", "Panel C");
		assertEquals("[Panel B][Panel A,Panel C]", getEval(LAYOUT));
		assertEquals("A", jq("$drops").text());

		click(jq("$offA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(false) fails on the client");
		dragTab("Panel A", "Panel B");
		assertEquals("[Panel B][Panel A,Panel C]", getEval(LAYOUT), "a panel that is not draggable is dragged");

		click(jq("$onA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the client");
		dragTab("Panel A", "Panel B");
		assertEquals("AA", jq("$drops").text());
	}

	private void dragTab(String from, String to) {
		getActions().moveToElement(toElement(jq(".lm_title:contains(" + from + ")")))
				.clickAndHold()
				.moveByOffset(15, 15)
				.moveToElement(toElement(jq(".lm_title:contains(" + to + ")")))
				.release()
				.perform();
		waitResponse();
	}
}
