/* B110_ZK_6445_GoldenpanelSetclosableInPlaceTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 10:56:22 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelSetclosableInPlaceTest extends WebDriverTestCase {
	// the stacks from left to right, each with the titles of its tabs in alphabetical order
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '['"
			+ " + jq(this).find('.lm_title').map(function () { return jq(this).text(); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String CLOSE_ICON_OF_A = ".lm_tab:contains(Panel A) .lm_close_tab";
	private static final String CLOSE_BUTTON_OF_THE_STACK_OF_A = "jq('.lm_tab:contains(Panel A)').closest('.lm_stack').find('.lm_controls .lm_close').is(':visible')";

	@Test
	public void panelMadeClosableAgainIsClosedOnTheServer() {
		connect();
		waitResponse();
		click(jq("$offA"));
		waitResponse();
		assertFalse(jq(CLOSE_ICON_OF_A).exists(), "the tab of a panel that is not closable has a close icon");
		assertEquals("false", getEval(CLOSE_BUTTON_OF_THE_STACK_OF_A), "its stack can be closed as a whole");

		click(jq("$onA"));
		waitResponse();
		assertTrue(jq(CLOSE_ICON_OF_A).exists(), "the close icon is not back");
		assertEquals("true", getEval(CLOSE_BUTTON_OF_THE_STACK_OF_A));

		click(jq(CLOSE_ICON_OF_A));
		waitResponse();
		assertEquals("[Panel B,Panel D][Panel C]", getEval(LAYOUT));
		assertEquals("A", jq("$closed").text(), "the server is not told that the panel is closed");
	}

	@Test
	public void panelMovedToAnotherStackCanStillBeChangedAfterSetClosable() {
		connect();
		waitResponse();
		click(jq("$moveA"));
		waitResponse();
		assertEquals("[Panel B,Panel D][Panel A,Panel C]", getEval(LAYOUT));

		click(jq("$offA"));
		waitResponse();
		assertFalse(jq(CLOSE_ICON_OF_A).exists());
		click(jq("$titleA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setTitle fails on the client");
		assertEquals("[Panel B,Panel D][New A,Panel C]", getEval(LAYOUT));
	}

	@Test
	public void otherPanelOfTheStackCanStillBeChangedAfterSetClosable() {
		connect();
		waitResponse();
		click(jq("$offB"));
		waitResponse();
		click(jq("$titleD"));
		waitResponse();
		assertEquals("[Panel A][New D,Panel B][Panel C]", getEval(LAYOUT), "the tab of the other panel does not show its new title");
	}

	@Test
	public void setClosableKeepsTheSelectedTabAndSendsNoOnActive() {
		connect();
		waitResponse();
		click(jq(".lm_title:contains(Panel D)"));
		waitResponse();
		assertEquals("D", jq("$actives").text());

		click(jq("$offB"));
		waitResponse();
		assertTrue(jq(".lm_tab.lm_active:contains(Panel D)").exists(), "another tab is selected");
		assertEquals("D", jq("$actives").text(), "onActive is sent though the user selected no tab");
	}
}
