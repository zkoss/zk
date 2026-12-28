/* B110_ZK_6445_GoldenpanelNotClosableAddMoveTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 11:34:07 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelNotClosableAddMoveTest extends WebDriverTestCase {
	// the stacks from left to right, each with the titles of its tabs in alphabetical order; (x) marks a close icon
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_tab').map(function () {"
			+ " return jq(this).find('.lm_title').text() + (jq(this).find('.lm_close_tab').length ? '(x)' : ''); }).get().sort().join(',') + ']'; }).get().join('')";

	@Test
	public void panelNotClosableIsMovedToAnotherStack() {
		connect();
		waitResponse();
		assertEquals("[Panel A][Panel B(x)][Panel C(x)]", getEval(LAYOUT));

		click(jq("$moveA"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "movePanel fails on the client");
		assertEquals("[Panel B(x)][Panel A,Panel C(x)]", getEval(LAYOUT), "the panel is left where it was, or its new tab can be closed");
		click(jq("$showAreas"));
		waitResponse();
		assertEquals("B C", jq("$areas").text().trim(), "the server still has the area that the panel left");

		click(jq("$moveAEast"));
		waitResponse();
		assertEquals("[Panel B(x)][Panel C(x)][Panel A]", getEval(LAYOUT), "the panel cannot be moved a second time");
	}

	@Test
	public void panelNotClosableIsMovedBesideAnotherPanel() {
		connect();
		waitResponse();
		click(jq("$moveAEast"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "movePanel fails on the client");
		assertEquals("[Panel B(x)][Panel C(x)][Panel A]", getEval(LAYOUT), "the panel is left where it was, or its new tab can be closed");
	}

	@Test
	public void panelNotClosableAddedLaterHasNoCloseIcon() {
		connect();
		waitResponse();
		click(jq("$addE"));
		waitResponse();
		assertEquals("[Panel A][Panel B(x)][Panel C(x)][Panel E]", getEval(LAYOUT));
	}
}
