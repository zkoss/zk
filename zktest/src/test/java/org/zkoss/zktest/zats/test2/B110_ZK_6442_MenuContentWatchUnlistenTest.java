/* B110_ZK_6442_MenuContentWatchUnlistenTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:25:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_MenuContentWatchUnlistenTest extends WebDriverTestCase {
	@Test
	public void detachedMenuWithHtmlContentIsNotCalledOnFloatUp() {
		assertEquals("0", callsAfterDetach("$outHtml"));
	}

	@Test
	public void detachedMenuWithColorContentIsNotCalledOnFloatUp() {
		assertEquals("0", callsAfterDetach("$outColor"));
	}

	private String callsAfterDetach(String out) {
		connect();
		waitResponse();
		click(jq("$fire"));
		waitResponse();
		assertEquals("1", jq(out).text(), "a bound menu with a content is called once");

		click(jq("$detach"));
		waitResponse();
		assertFalse(jq("$menuHtml").exists());
		assertFalse(jq("$menuColor").exists());

		click(jq("$fire"));
		waitResponse();
		return jq(out).text();
	}
}
