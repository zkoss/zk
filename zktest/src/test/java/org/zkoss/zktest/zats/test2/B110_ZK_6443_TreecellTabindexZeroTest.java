/* B110_ZK_6443_TreecellTabindexZeroTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 20:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_TreecellTabindexZeroTest extends WebDriverTestCase {
	@Test
	public void treecellKeepsTabindexZero() {
		connect();
		waitResponse();
		assertEquals("-1", jq("$second").attr("tabindex"), "za11y gives a tree cell without a tabindex -1");
		assertEquals("0", jq("$first").attr("tabindex"), "the tabindex of the page must stay");
	}

	@Test
	public void arrowKeyKeepsTabindexZero() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$first')._focusContent()");
		assertEquals("first", getEval("zk.Widget.$(document.activeElement).id"), "the first cell must have the focus");
		assertEquals("0", jq("$first").attr("tabindex"), "while the cell has the focus");
		getActions().sendKeys(Keys.ARROW_RIGHT).perform();
		waitResponse();
		assertEquals("second", getEval("zk.Widget.$(document.activeElement).id"), "the arrow key must move the focus");
		assertEquals("0", jq("$first").attr("tabindex"), "after the focus left the cell");
	}
}
