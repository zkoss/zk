/* B110_ZK_6445_GoldenpanelRedrawSecondTabTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 18:21:48 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelRedrawSecondTabTest extends WebDriverTestCase {
	// the stacks in the order of the document, each with the titles of its tabs in alphabetical order; (x) marks a close icon
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_tab').map(function () {"
			+ " return jq(this).find('.lm_title').text() + (jq(this).find('.lm_close_tab').length ? '(x)' : ''); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String START = "[Panel A(x)][Panel B(x)][Panel C(x),Panel D(x)]";
	private static final String TABS_OF_C = "jq('.lm_stack:eq(2) .lm_title').map(function () { return jq(this).text(); }).get().join(',')";
	private static final String TWO_TABS = "the panel that is redrawn has a second tab";

	@Test
	public void panelThatIsRedrawnKeepsOneTab() {
		connect();
		waitResponse();
		assertEquals(START, getEval(LAYOUT));

		click(jq("$redrawA"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);
		assertEquals("A, redrawn", jq(".lm_stack:eq(0) .lm_content .z-goldenpanel").text().trim(), "the new content is not in the place of the panel");
		assertEquals("A B C, A=A, B=B, C=C, D=C", state(), "the area of the panel has changed");
	}

	@Test
	public void layoutIsRedrawnAfterAPanelWasRedrawn() {
		connect();
		waitResponse();
		click(jq("$redrawA"));
		waitResponse();
		click(jq("$redraw"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT));
	}

	@Test
	public void panelThatIsRedrawnIsClosedByTheUser() {
		connect();
		waitResponse();
		click(jq("$redrawA"));
		waitResponse();
		click(jq(".lm_stack:eq(0) .lm_tab:contains(Panel A) .lm_close_tab"));
		waitResponse();
		assertNoError();
		assertEquals("[Panel B(x)][Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertEquals("A", jq("$closed").text(), "the server is not told that the panel is closed");
		assertEquals("B C, B=B, C=C, D=C", state());
	}

	@Test
	public void panelThatIsRedrawnIsDroppedByTheUser() {
		connect();
		waitResponse();
		click(jq("$redrawA"));
		waitResponse();
		dragTab("Panel A", "Panel C");
		assertNoError();
		assertEquals("[Panel B(x)][Panel A(x),Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertEquals("A", jq("$drops").text(), "the server is not told that the panel is dropped");
		assertEquals("B C, A=C, B=B, C=C, D=C", state());
	}

	@Test
	public void panelOfAStackThatIsRedrawnKeepsItsPlace() {
		connect();
		waitResponse();
		assertEquals("Panel C", jq(".lm_stack:eq(2) .lm_tab.lm_active .lm_title").text());

		click(jq("$redrawD"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);
		assertEquals("Panel C,Panel D", getEval(TABS_OF_C));
		assertEquals("Panel C", jq(".lm_stack:eq(2) .lm_tab.lm_active .lm_title").text(), "another tab of the stack is shown");
		assertEquals("", jq("$actives").text(), "the redraw fires onActive");
		assertEquals("A B C, A=A, B=B, C=C, D=C", state(), "the area of the panel has changed");

		click(jq(".lm_stack:eq(2) .lm_title:contains(Panel D)"));
		waitResponse();
		assertEquals("D, redrawn", jq(".lm_stack:eq(2) .lm_item_container:visible .z-goldenpanel").text().trim(), "the new content is not in the place of the panel");
		assertEquals("D", jq("$actives").text());
	}

	@Test
	public void titleSetInTheRequestThatRedrawsThePanel() {
		connect();
		waitResponse();
		click(jq("$titleRedraw"));
		waitResponse();
		assertNoError();
		assertEquals("[Panel A2(x)][Panel B(x)][Panel C(x),Panel D(x)]", getEval(LAYOUT));
	}

	@Test
	public void closableSetInTheRequestThatRedrawsThePanel() {
		connect();
		waitResponse();
		click(jq("$closableRedraw"));
		waitResponse();
		assertNoError();
		assertEquals("[Panel A][Panel B(x)][Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertFalse(jq(".lm_stack:eq(0) .lm_header .lm_close").isVisible(), "the header of a panel that is not closable has a close icon");
	}

	@Test
	public void draggableSetInTheRequestThatRedrawsThePanel() {
		connect();
		waitResponse();
		click(jq("$draggableRedraw"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);

		dragTab("Panel A", "Panel C");
		assertNoError();
		assertEquals(START, getEval(LAYOUT), "the panel is dragged though it is not draggable");
		assertEquals("", jq("$drops").text());
	}

	@Test
	public void panelNotDraggableThatIsRedrawnStaysSo() {
		connect();
		waitResponse();
		click(jq("$redrawB"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);

		dragTab("Panel B", "Panel C");
		assertNoError();
		assertEquals(START, getEval(LAYOUT), "the panel is dragged though it is not draggable");
		assertEquals("", jq("$drops").text());
	}

	@Test
	public void draggableSetAgainInTheRequestThatRedrawsThePanel() {
		connect();
		waitResponse();
		click(jq("$draggableRedrawB"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);

		dragTab("Panel B", "Panel C");
		assertNoError();
		assertEquals("[Panel A(x)][Panel B(x),Panel C(x),Panel D(x)]", getEval(LAYOUT), "the panel cannot be dragged though it is draggable");
		assertEquals("B", jq("$drops").text(), "the server is not told that the panel is dropped");
	}

	@Test
	public void panelMadeNotDraggableBeforeItIsRedrawnStaysSo() {
		connect();
		waitResponse();
		click(jq("$notDraggableA"));
		waitResponse();
		click(jq("$redrawA"));
		waitResponse();
		assertNoError();
		assertEquals(START, getEval(LAYOUT), TWO_TABS);

		dragTab("Panel A", "Panel C");
		assertNoError();
		assertEquals(START, getEval(LAYOUT), "the panel is dragged though it is not draggable");
		assertEquals("", jq("$drops").text());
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

	private void assertNoError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}

	private String state() {
		click(jq("$show"));
		waitResponse();
		return jq("$state").text();
	}
}
