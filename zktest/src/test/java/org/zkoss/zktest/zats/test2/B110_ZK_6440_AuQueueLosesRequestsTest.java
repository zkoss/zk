/* B110_ZK_6440_AuQueueLosesRequestsTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:35:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_AuQueueLosesRequestsTest extends WebDriverTestCase {
	@Test
	public void requestsBeyondTheSentOnesStayQueued() {
		connect();
		waitResponse();
		click(jq("$btn"));
		sleep(500);
		assertEquals("295 10 304", jq("$out").text());
	}
}
