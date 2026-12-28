/* B110_ZK_6445_GoldenlayoutOrientOnEdgeDropTest.java

		Purpose:

		Description:

		History:
				Mon Dec 28 09:37:24 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutOrientOnEdgeDropTest extends WebDriverTestCase {
	private static final String START = "vertical horizontal";
	private static final String OLD_ROOT = "the orient is that of the root item before the drop";

	@Test
	public void orientIsThatOfTheRowMadeByADropOnTheEastEdge() {
		connect();
		waitResponse();
		drag("Panel D", "gl", 575, 70);
		assertNoError();
		assertEquals("row[column[row[A,B],C],D]", tree("gl"));
		assertEquals("horizontal horizontal", orients(), OLD_ROOT);

		click(jq("$redrawGl"));
		waitResponse();
		assertNoError();
		assertEquals("row[column[row[A,B],C],D]", tree("gl"));
		assertEquals("horizontal horizontal", orients());
	}

	@Test
	public void orientIsThatOfTheColumnMadeByADropOnTheSouthEdge() {
		connect();
		waitResponse();
		drag("Panel J", "gh", 150, 215);
		assertNoError();
		assertEquals("column[row[column[G,H],I],J]", tree("gh"));
		assertEquals("vertical vertical", orients(), OLD_ROOT);

		click(jq("$redrawGh"));
		waitResponse();
		assertNoError();
		assertEquals("column[row[column[G,H],I],J]", tree("gh"));
		assertEquals("vertical vertical", orients());
	}

	@Test
	public void orientIsThatOfTheColumnMadeByADropBelowTheOnlyStack() {
		connect();
		waitResponse();
		click(jq("$stackGh"));
		waitResponse();
		assertEquals("G+H+I+J", tree("gh"));
		assertEquals(START, orients());

		drag("Panel J", "gh", 300, 160);
		assertNoError();
		assertEquals("column[G+H+I,J]", tree("gh"));
		assertEquals("vertical vertical", orients(), OLD_ROOT);
	}

	@Test
	public void orientIsThatOfTheRowMadeByADropBesideTheOnlyStack() {
		connect();
		waitResponse();
		click(jq("$stackGl"));
		waitResponse();
		assertEquals("A+B+C+D", tree("gl"));
		assertEquals(START, orients());

		drag("Panel D", "gl", 500, 130);
		assertNoError();
		assertEquals("row[A+B+C,D]", tree("gl"));
		assertEquals("horizontal horizontal", orients(), OLD_ROOT);
	}

	@Test
	public void orientStaysWhenADropKeepsTheRootItem() {
		connect();
		waitResponse();
		drag("Panel J", "gh", 575, 70);
		assertNoError();
		assertEquals("row[column[G,H],I,J]", tree("gh"));
		assertEquals(START, orients());

		drag("Panel D", "gl", 262, 70);
		assertNoError();
		assertEquals("column[row[A,D,B],C]", tree("gl"));
		assertEquals(START, orients());
	}

	@Test
	public void orientIsRightWhenThePanelIsMovedToAnEdgeOnTheServer() {
		connect();
		waitResponse();
		click(jq("$moveDWest"));
		waitResponse();
		assertNoError();
		assertEquals("row[D,column[row[A,B],C]]", tree("gl"));
		assertEquals("horizontal horizontal", orients());

		click(jq("$moveDNorth"));
		waitResponse();
		assertNoError();
		assertEquals("column[D,row[A,B],C]", tree("gl"));
		assertEquals(START, orients());
	}

	// drops the tab on a point of the layout, given from the upper left corner of the layout
	private void drag(String title, String layout, int x, int y) {
		WebElement target = toElement(jq("$" + layout));
		Dimension size = target.getSize();
		getActions().moveToElement(toElement(jq(".lm_title:contains(" + title + ")")))
				.clickAndHold()
				.moveByOffset(15, 15)
				.moveToElement(target, x - size.getWidth() / 2, y - size.getHeight() / 2)
				.release()
				.perform();
		waitResponse();
	}

	// the items of a layout: a row or a column with its items, a stack as the titles of its panels in alphabetical order
	private String tree(String id) {
		return getEval("(function f(i) { return i.isStack ? i.contentItems.map(function (c) { return c.config.title.replace('Panel ', ''); }).sort().join('+')"
				+ " : i.type + '[' + i.contentItems.map(f).join(',') + ']'; })(zk.Widget.$('$" + id + "')._goldenLayout.root.contentItems[0])");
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
