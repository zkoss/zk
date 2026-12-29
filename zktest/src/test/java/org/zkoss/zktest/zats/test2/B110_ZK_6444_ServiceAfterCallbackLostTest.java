/* B110_ZK_6444_ServiceAfterCallbackLostTest.java

		Purpose:

		Description:

		History:
				Sat Dec 26 09:16:46 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6444_ServiceAfterCallbackLostTest extends WebDriverTestCase {
	@Test
	public void serviceCallbackRunsAfterTheClientCommand() {
		connect();
		waitResponse();
		click(jq("$ping"));
		waitResponse();
		assertEquals("pong from the server", getZKLog());
	}
}
