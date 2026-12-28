/* B110_ZK_6441_RadioUnrenderedSiblingTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_RadioUnrenderedSiblingTest extends WebDriverTestCase {
	@Test
	public void checkWhileAnotherRadioOfTheGroupIsNotRendered() {
		connect();
		waitResponse();
		assertEquals(1, jq("$rg").find("input[type=radio]").length(),
				"the radio in the closed groupbox must not be rendered for this test");
		click(jq("$r1").find("input"));
		waitResponse();
		assertEquals("checked: one", jq("$msg").text());
	}
}
