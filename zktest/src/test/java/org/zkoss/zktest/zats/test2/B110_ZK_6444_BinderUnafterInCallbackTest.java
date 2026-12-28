/* B110_ZK_6444_BinderUnafterInCallbackTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6444_BinderUnafterInCallbackTest extends WebDriverTestCase {
	@Test
	public void unAfterInsideCallbackRemovesItAtOnce() {
		connect();
		waitResponse();
		click(jq("$once"));
		waitResponse();
		assertEquals("1", jq("$onceOut").text());
		click(jq("$once"));
		waitResponse();
		assertEquals("1", jq("$onceOut").text());
	}

	@Test
	public void afterFollowingUnAfterInsideCallbackKeepsIt() {
		connect();
		waitResponse();
		for (int i = 1; i <= 3; i++) {
			click(jq("$again"));
			waitResponse();
			assertEquals(String.valueOf(i), jq("$againOut").text());
		}
	}

	@Test
	public void unAfterThenDetachInsideCallbackRaisesNoError() {
		connect();
		waitResponse();
		click(jq("$gone"));
		waitResponse();
		assertEquals("gone", jq("$goneOut").text());
		assertNoAnyError();
	}
}
