/* B110_ZK_6440_ServiceUnafterInCallbackTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:25:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ServiceUnafterInCallbackTest extends WebDriverTestCase {
	@Test
	public void callbackMayUnregisterItself() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertEquals("once,always,always", jq("$out").text());
	}
}
