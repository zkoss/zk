/* B110_ZK_6445_GoldenlayoutAreasNamesTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 19:58:12 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutAreasNamesTest extends WebDriverTestCase {
	// the stacks in the order of the document, each with the titles of its tabs in alphabetical order
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_title').map(function () {"
			+ " return jq(this).text(); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String GONE = "the names have an area that is gone";
	private static final String RENAMED = "the names do not have the new name of the stack";

	@Test
	public void namesLoseTheAreaThatTheUserCloses() {
		connect();
		waitResponse();
		show();
		assertEquals("A B C, A=A, B=B, C=C", jq("$state").text());
		assertEquals("A B C", jq("$names").text());

		closeTab("Panel B");
		show();
		assertEquals("A C, A=A, C=C", jq("$state").text());
		assertEquals("A C", jq("$names").text());
	}

	@Test
	public void namesAreEmptyAfterTheUserClosesTheLastPanel() {
		connect();
		waitResponse();
		closeTab("Panel A");
		closeTab("Panel B");
		show();
		assertEquals("C", jq("$names").text());

		closeTab("Panel C");
		show();
		assertNoError();
		assertEquals("", getEval(LAYOUT));
		assertEquals("", jq("$names").text(), GONE);
	}

	@Test
	public void namesLoseTheAreaOfAPanelMovedToTheStackOfAnother() {
		connect();
		waitResponse();
		click(jq("$stackBOnA"));
		waitResponse();
		show();
		assertNoError();
		assertEquals("[Panel A,Panel B][Panel C]", getEval(LAYOUT));
		assertEquals("A C, A=A, B=A, C=C", jq("$state").text());
		assertEquals("A C", jq("$names").text(), GONE);
	}

	@Test
	public void panelAddedWithTheNameOfAnAreaThatIsGoneGetsItsOwnStack() {
		connect();
		waitResponse();
		click(jq("$stackBOnA"));
		waitResponse();
		click(jq("$addE"));
		waitResponse();
		show();
		assertNoError();
		assertEquals("[Panel A,Panel B][Panel C][Panel E]", getEval(LAYOUT), "the panel is stacked on its target, as for an area that exists");
		assertEquals("A C B, A=A, B=A, C=C, E=B", jq("$state").text());
		assertEquals("A B C", jq("$names").text());
	}

	@Test
	public void namesLoseTheAreaOfAPanelDroppedOnTheTabsOfAnother() {
		connect();
		waitResponse();
		dragTab("Panel A", "Panel C");
		show();
		assertNoError();
		assertEquals("[Panel B][Panel A,Panel C]", getEval(LAYOUT));
		assertEquals("B C, A=C, B=B, C=C", jq("$state").text());
		assertEquals("B C", jq("$names").text(), GONE);
	}

	@Test
	public void namesFollowAStackRenamedWhenThePanelItIsNamedAfterIsClosed() {
		connect();
		waitResponse();
		stackNamedAfterB();

		closeTab("Panel B");
		show();
		assertNoError();
		assertEquals("[Panel A][Panel C]", getEval(LAYOUT));
		assertEquals("(A) C, A=(A), C=C", jq("$state").text());
		assertTrue(jq("$names").text().contains("(A)"), RENAMED);
		assertEquals("(A) C", jq("$names").text(), GONE);
	}

	@Test
	public void namesFollowAStackRenamedWhenThePanelItIsNamedAfterIsDraggedAway() {
		connect();
		waitResponse();
		stackNamedAfterB();

		dragTab("Panel B", "Panel C");
		show();
		assertNoError();
		assertEquals("[Panel A][Panel B,Panel C]", getEval(LAYOUT));
		assertEquals("(A) C, A=(A), B=C, C=C", jq("$state").text());
		assertTrue(jq("$names").text().contains("(A)"), RENAMED);
		assertEquals("(A) C", jq("$names").text(), GONE);
	}

	// Panel A and Panel B in one stack that is named after Panel B
	private void stackNamedAfterB() {
		click(jq("$stackBOnA"));
		waitResponse();
		click(jq("$moveBEastOfA"));
		waitResponse();
		click(jq("$stackAOnB"));
		waitResponse();
		show();
		assertNoError();
		assertEquals("[Panel A,Panel B][Panel C]", getEval(LAYOUT));
		assertEquals("(B) C, A=(B), B=(B), C=C", jq("$state").text());
	}

	private void closeTab(String title) {
		click(jq(".lm_tab:contains(" + title + ") .lm_title"));
		waitResponse();
		click(jq(".lm_tab:contains(" + title + ") .lm_close_tab"));
		waitResponse();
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

	private void show() {
		click(jq("$show"));
		waitResponse();
	}
}
