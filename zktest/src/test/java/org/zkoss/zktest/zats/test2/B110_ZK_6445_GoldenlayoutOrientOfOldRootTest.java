/* B110_ZK_6445_GoldenlayoutOrientOfOldRootTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 21:36:20 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutOrientOfOldRootTest extends WebDriverTestCase {
	private static final String START = "vertical horizontal vertical";
	private static final String OLD_ROOT = "the orient is that of the root item that is gone";

	@Test
	public void orientIsThatOfTheColumnLeftWhenTheOtherItemOfTheRootIsClosed() {
		connect();
		waitResponse();
		click(jq("$moveCWest"));
		waitResponse();
		assertNoError();
		assertEquals("row[C,column[row[A,B],row[D,E,F]]]", tree("gl"));
		assertEquals("horizontal horizontal vertical", orients());

		closeTab("Panel C");
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"));
		assertEquals(START, orients(), OLD_ROOT);
	}

	@Test
	public void layoutKeepsItsRowsWhenItIsRedrawnAfterItsRootItemIsGone() {
		connect();
		waitResponse();
		click(jq("$moveCWest"));
		waitResponse();
		closeTab("Panel C");
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"));
		int width = widthOfA();

		click(jq("$redrawGl"));
		waitResponse();
		assertNoError();
		assertEquals("column[row[A,B],row[D,E,F]]", tree("gl"), "the layout is divided the other way after it is redrawn");
		assertTrue(Math.abs(widthOfA() - width) <= 2, "Panel A was " + width + " pixels wide and is " + widthOfA() + " after the layout is redrawn");
	}

	@Test
	public void orientIsThatOfTheRowLeftWhenTheOtherItemOfTheRootIsClosed() {
		connect();
		waitResponse();
		click(jq("$moveJNorth"));
		waitResponse();
		assertNoError();
		assertEquals("column[J,row[column[G,H],I]]", tree("gh"));
		assertEquals("vertical vertical vertical", orients());

		closeTab("Panel J");
		assertEquals("row[column[G,H],I]", tree("gh"));
		assertEquals(START, orients(), OLD_ROOT);
	}

	@Test
	public void orientStaysWhenTheRootItemIsLeftWithAStack() {
		connect();
		waitResponse();
		closeTab("Panel L");
		assertEquals("K", tree("gk"));
		assertEquals(START, orients(), OLD_ROOT);
	}

	@Test
	public void orientIsRightWhenTheOtherItemOfTheRootIsMovedAwayOnTheServer() {
		connect();
		waitResponse();
		click(jq("$moveCWest"));
		waitResponse();
		click(jq("$stackCOnA"));
		waitResponse();
		assertNoError();
		assertEquals("column[row[A+C,B],row[D,E,F]]", tree("gl"));
		assertEquals(START, orients());
	}

	@Test
	public void orientStaysWhenAStackThatIsNoItemOfTheRootIsClosed() {
		connect();
		waitResponse();
		closeTab("Panel F");
		closeTab("Panel J");
		assertEquals("column[row[A,B,C],row[D,E]]", tree("gl"));
		assertEquals("row[column[G,H],I]", tree("gh"));
		assertEquals(START, orients());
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
