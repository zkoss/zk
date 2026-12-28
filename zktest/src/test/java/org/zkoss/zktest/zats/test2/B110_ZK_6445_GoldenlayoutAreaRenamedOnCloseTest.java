/* B110_ZK_6445_GoldenlayoutAreaRenamedOnCloseTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 16:52:48 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutAreaRenamedOnCloseTest extends WebDriverTestCase {
	// the stacks from left to right, each with the titles of its tabs in alphabetical order; (x) marks a close icon
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_tab').map(function () {"
			+ " return jq(this).find('.lm_title').text() + (jq(this).find('.lm_close_tab').length ? '(x)' : ''); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String LOST = "the panel that is left in the area has lost its area";

	@Test
	public void panelKeepsItsAreaWhenTheUserClosesTheOtherPanelOfTheArea() {
		connect();
		waitResponse();
		assertEquals("[Panel A(x)][Panel B(x)][Panel C(x),Panel D(x)]", getEval(LAYOUT));
		assertEquals("A B C, A=A, B=B, C=C, D=C", state());

		closeTab("Panel C");
		assertEquals("[Panel A(x)][Panel B(x)][Panel D(x)]", getEval(LAYOUT));
		assertEquals("A B C, A=A, B=B, D=C", state(), LOST);
	}

	@Test
	public void panelKeepsItsAreaWhenTheUserClosesThePanelAfterIt() {
		connect();
		waitResponse();
		closeTab("Panel D");
		assertEquals("[Panel A(x)][Panel B(x)][Panel C(x)]", getEval(LAYOUT));
		assertEquals("A B C, A=A, B=B, C=C", state(), LOST);
	}

	@Test
	public void layoutIsRedrawnAfterTheUserClosedOnePanelOfAnArea() {
		connect();
		waitResponse();
		closeTab("Panel C");
		click(jq("$redraw"));
		waitResponse();
		assertNoServerError();
		assertEquals("[Panel A(x)][Panel B(x)][Panel D(x)]", getEval(LAYOUT));
	}

	@Test
	public void areaIsGoneAfterTheUserClosedBothPanels() {
		connect();
		waitResponse();
		closeTab("Panel C");
		closeTab("Panel D");
		assertEquals("[Panel A(x)][Panel B(x)]", getEval(LAYOUT));
		assertEquals("A B, A=A, B=B", state(), "the server still has the area that has no panel");
	}

	@Test
	public void areaIsGoneAfterTheUserClosedItsStack() {
		connect();
		waitResponse();
		click(jq(".lm_stack:has(.lm_tab:contains(Panel C)) .lm_header .lm_close"));
		waitResponse();
		assertNoServerError();
		assertEquals("[Panel A(x)][Panel B(x)]", getEval(LAYOUT));
		assertEquals("A B, A=A, B=B", state(), "the server still has the area that has no panel");
	}

	@Test
	public void panelKeepsItsAreaWhenTheOtherPanelIsMovedAway() {
		connect();
		waitResponse();
		click(jq("$moveC"));
		waitResponse();
		assertNoServerError();
		assertEquals("[Panel A(x),Panel C(x)][Panel B(x)][Panel D(x)]", getEval(LAYOUT));
		assertEquals("A B C, A=A, B=B, C=A, D=C", state(), LOST);
	}

	@Test
	public void stackNamedAfterAPanelIsRenamedWhenThatPanelIsClosed() {
		connect();
		waitResponse();
		click(jq("$moveDEast"));
		waitResponse();
		assertEquals("[Panel A(x)][Panel D(x)][Panel B(x)][Panel C(x)]", getEval(LAYOUT));
		assertEquals("A (D) B C, A=A, B=B, C=C, D=(D)", state(), LOST);

		click(jq("$stackBOnD"));
		waitResponse();
		assertEquals("[Panel A(x)][Panel B(x),Panel D(x)][Panel C(x)]", getEval(LAYOUT));
		assertEquals("A (D) C, A=A, B=(D), C=C, D=(D)", state());

		closeTab("Panel D");
		assertEquals("[Panel A(x)][Panel B(x)][Panel C(x)]", getEval(LAYOUT));
		assertEquals("A (B) C, A=A, B=(B), C=C", state(), "the stack is not renamed after the panel that is left");
	}

	private void closeTab(String title) {
		click(jq(".lm_tab:contains(" + title + ") .lm_title"));
		waitResponse();
		click(jq(".lm_tab:contains(" + title + ") .lm_close_tab"));
		waitResponse();
	}

	private void assertNoServerError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}

	private String state() {
		click(jq("$show"));
		waitResponse();
		return jq("$state").text();
	}
}
