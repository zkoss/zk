/* B110_ZK_6445_GoldenlayoutOrientOverwrittenTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 21:06:40 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutOrientOverwrittenTest extends WebDriverTestCase {
	private static final String START = "vertical horizontal vertical";
	private static final String CHANGED = "the layout is divided the other way after it is redrawn";

	@Test
	public void layoutIsRedrawnAsItIs() {
		connect();
		waitResponse();
		assertEquals(START, orients());
		assertEquals("column[row[A,B,C],row[D,E,F]]", tree("gl"));
		assertEquals("row[column[G,H],column[I,J]]", tree("gh"));
		assertEquals("row[M,N,O,P]", tree("gv"));

		click(jq("$redrawGl"));
		waitResponse();
		click(jq("$redrawGh"));
		waitResponse();
		assertNoError();
		assertEquals("column[row[A,B,C],row[D,E,F]]", tree("gl"));
		assertEquals("row[column[G,H],column[I,J]]", tree("gh"));
	}

	@Test
	public void orientOfAVerticalLayoutStaysWhenAPanelIsClosed() {
		connect();
		waitResponse();
		closeTab("Panel C");
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"));
		assertEquals(START, orients());
	}

	@Test
	public void verticalLayoutKeepsItsRowsWhenItIsRedrawn() {
		connect();
		waitResponse();
		closeTab("Panel C");
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"));
		int width = widthOfA();

		click(jq("$redrawGl"));
		waitResponse();
		assertNoError();
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"), CHANGED);
		assertTrue(Math.abs(widthOfA() - width) <= 2, "Panel A was " + width + " pixels wide and is " + widthOfA() + " after the layout is redrawn");
	}

	@Test
	public void orientOfAHorizontalLayoutStaysWhenAPanelIsClosed() {
		connect();
		waitResponse();
		closeTab("Panel J");
		assertEquals("row[column[G,H],I]", tree("gh"));
		assertEquals(START, orients());

		click(jq("$redrawGh"));
		waitResponse();
		assertNoError();
		assertEquals("row[column[G,H],I]", tree("gh"), CHANGED);
	}

	@Test
	public void orientStaysWhenOneStackIsLeft() {
		connect();
		waitResponse();
		click(jq("$stackOnG"));
		waitResponse();
		assertNoError();
		assertEquals("G+H+I+J", tree("gh"));
		assertEquals(START, orients());
	}

	@Test
	public void orientFollowsALayoutThatIsRearranged() {
		connect();
		waitResponse();
		click(jq("$moveO"));
		waitResponse();
		click(jq("$moveP"));
		waitResponse();
		assertNoError();
		assertEquals("row[column[M,O],column[N,P]]", tree("gv"));
		assertEquals("vertical horizontal horizontal", orients(), "the layout is divided into columns first now");

		click(jq("$redrawGv"));
		waitResponse();
		assertNoError();
		assertEquals("row[column[M,O],column[N,P]]", tree("gv"), CHANGED);
	}

	private void closeTab(String title) {
		click(jq(".lm_tab:contains(" + title + ") .lm_close_tab"));
		waitResponse();
	}

	// the items of a layout: a row or a column with its items, a stack as the titles of its panels in alphabetical order
	private String tree(String id) {
		return getEval("(function f(i) { return i.isStack ? i.contentItems.map(function (c) { return c.config.title.replace('Panel ', ''); }).sort().join('+')"
				+ " : i.type + '[' + i.contentItems.map(f).join(',') + ']'; })(zk.Widget.$('$" + id + "')._goldenLayout.root.contentItems[0])");
	}

	private int widthOfA() {
		return Integer.parseInt(getEval("Math.round(jq('.lm_stack').filter(function () { return jq(this).find('.lm_title').text() == 'Panel A'; }).width())"));
	}

	private void assertNoError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}

	private String orients() {
		click(jq("$show"));
		waitResponse();
		return jq("$orients").text();
	}
}
