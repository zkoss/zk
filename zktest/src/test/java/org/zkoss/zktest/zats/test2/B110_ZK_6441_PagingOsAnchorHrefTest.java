/* B110_ZK_6441_PagingOsAnchorHrefTest.java

		Purpose:

		Description:

		History:
				Sat Dec 26 09:16:46 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_PagingOsAnchorHrefTest extends WebDriverTestCase {
	// the anchor of page 2; "Next" goes to the same page and comes after it
	private static final String SECOND = "jq('.z-paging-os a[data-paging=\"1\"]')[0]";

	@Test
	public void pageAnchorKeepsItsHref() {
		connect();
		waitResponse();
		assertEquals("2", getEval(SECOND + ".textContent"));
		assertEquals("true", getEval("'' + " + SECOND + ".hasAttribute('href')"));
	}

	@Test
	public void enterOnAPageAnchorGoesToThePage() {
		connect();
		waitResponse();
		eval(SECOND + ".focus()");
		assertEquals("true", getEval("'' + (document.activeElement === " + SECOND + ")"),
				"the anchor of page 2 takes the focus");
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
		assertEquals("page 2", jq("$msg").text());
	}
}
