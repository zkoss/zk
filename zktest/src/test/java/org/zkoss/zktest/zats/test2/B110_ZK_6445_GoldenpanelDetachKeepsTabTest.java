/* B110_ZK_6445_GoldenpanelDetachKeepsTabTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 12:37:37 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelDetachKeepsTabTest extends WebDriverTestCase {
	// the stacks from left to right, each with the titles of its tabs in alphabetical order; (x) marks a close icon
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_tab').map(function () {"
			+ " return jq(this).find('.lm_title').text() + (jq(this).find('.lm_close_tab').length ? '(x)' : ''); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String START = "[Panel A(x)][Panel B][Panel C(x),Panel D(x)]";

	@Test
	public void panelDetachedOnTheServerLosesItsTab() {
		connect();
		waitResponse();
		assertEquals(START, getEval(LAYOUT));

		click(jq("$detachA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "detach fails on the client");
		assertEquals("[Panel B][Panel C(x),Panel D(x)]", getEval(LAYOUT), "the tab of the detached panel is still in the layout");
		assertEquals("B C", areas(), "the server still has the area of the detached panel");
	}

	@Test
	public void panelNotClosableDetachedOnTheServerLosesItsTab() {
		connect();
		waitResponse();
		click(jq("$detachB"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "detach fails on the client");
		assertEquals("[Panel A(x)][Panel C(x),Panel D(x)]", getEval(LAYOUT), "the tab of the detached panel is still in the layout");
		assertEquals("A C", areas(), "the server still has the area of the detached panel");
	}

	@Test
	public void deletePanelsRemovesTheTabsOfTheArea() {
		connect();
		waitResponse();
		click(jq("$deleteC"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "deletePanels fails on the client");
		assertEquals("[Panel A(x)][Panel B]", getEval(LAYOUT), "the tabs of the deleted panels are still in the layout");
	}

	@Test
	public void panelOfAStackClosedOnTheServerLeavesTheOtherPanel() {
		connect();
		waitResponse();
		click(jq("$closeD"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "onClose fails on the client");
		assertEquals("[Panel A(x)][Panel B][Panel C(x)]", getEval(LAYOUT), "the tab of the closed panel is still in the layout");
		assertEquals("Panel C", jq(".lm_stack:eq(2) .lm_tab.lm_active .lm_title").text(), "the panel left in the stack is not shown");
	}

	@Test
	public void panelDetachedThenAddedAgainHasOneTab() {
		connect();
		waitResponse();
		click(jq("$detachA"));
		waitResponse();
		click(jq("$addA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "adding the panel again fails on the client");
		assertEquals(START, getEval(LAYOUT), "the panel has a tab left from before it was detached");
		assertEquals("A B C", areas());
	}

	@Test
	public void panelClosedByTheUserIsRemovedOnce() {
		connect();
		waitResponse();
		click(jq(".lm_tab:contains(Panel A) .lm_close_tab"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "the panel that the user closed is removed a second time");
		assertNoJSError();
		assertEquals("[Panel B][Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertEquals("A", jq("$closed").text());
		assertEquals("B C", areas());
	}

	@Test
	public void stackClosedByTheUserIsRemovedOnce() {
		connect();
		waitResponse();
		click(jq(".lm_stack:has(.lm_tab:contains(Panel A)) .lm_header .lm_close"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "the panel of the stack that the user closed is removed a second time");
		assertNoJSError();
		assertEquals("[Panel B][Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertEquals("A", jq("$closed").text());
		assertEquals("B C", areas());
	}

	@Test
	public void stackOfTwoPanelsClosedByTheUserIsRemovedOnce() {
		connect();
		waitResponse();
		click(jq(".lm_stack:has(.lm_tab:contains(Panel C)) .lm_header .lm_close"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "the panels of the stack that the user closed are removed a second time");
		assertNoJSError();
		assertEquals("[Panel A(x)][Panel B]", getEval(LAYOUT));
		assertEquals("A B", areas());
	}

	private String areas() {
		click(jq("$showAreas"));
		waitResponse();
		return jq("$areas").text().trim();
	}
}
