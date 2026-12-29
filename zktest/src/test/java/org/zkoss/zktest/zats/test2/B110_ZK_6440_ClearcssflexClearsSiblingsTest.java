/* B110_ZK_6440_ClearcssflexClearsSiblingsTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ClearcssflexClearsSiblingsTest extends WebDriverTestCase {
	@Test
	public void siblingKeepsItsFlexInAColumn() {
		connect();
		waitResponse();
		assertTrue(jq("$a").hasClass("z-flex-item"));
		assertTrue(jq("$b").hasClass("z-flex-item"));
		assertTrue(jq("$box").hasClass("z-flex-column"));
		click(jq("$btn"));
		waitResponse();
		assertEquals("a=false b=true box=true", jq("$out").text());
	}

	@Test
	public void buttonsStaySideBySideWithoutVflex() {
		clickThenCheckTheRow("none");
	}

	@Test
	public void buttonsStaySideBySideWithMinVflex() {
		clickThenCheckTheRow("min");
	}

	private void clickThenCheckTheRow(String button) {
		connect();
		waitResponse();
		assertTrue(jq("$row").hasClass("z-flex-row"));
		click(jq("$" + button));
		waitResponse();
		assertEquals(jq("$c").offsetTop(), jq("$d").offsetTop(), 2, "the buttons are side by side");
		assertEquals(200, jq("$c").outerWidth(), 2);
		assertEquals(200, jq("$d").outerWidth(), 2);
	}

	@Test
	public void blocksThatReplaceTheButtonsAreStacked() {
		connect();
		waitResponse();
		click(jq("$replace"));
		waitResponse();
		assertEquals(80, jq("$f").offsetTop() - jq("$e").offsetTop(), 2, "each block has half of the height");
		assertEquals(400, jq("$e").outerWidth(), 2);
	}

	@Test
	public void siblingAddedWhileHiddenIsLaidOutWhenShown() {
		connect();
		waitResponse();
		click(jq("$hide"));
		waitResponse();
		click(jq("$change"));
		waitResponse();
		click(jq("$show"));
		waitResponse();
		assertTrue(jq("$added").outerHeight() > 100, "the added block has its share, its height is " + jq("$added").outerHeight());
	}
}
