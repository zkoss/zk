/* B110_ZK_6441_UploadIsfinishQueueTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:30:05 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_UploadIsfinishQueueTest extends WebDriverTestCase {
	@Test
	public void waitingUploadIsNotFinished() {
		connect();
		waitResponse();
		click(jq("$check"));
		waitResponse();
		assertEquals("a false, b false, c true", jq("$out").text());
	}
}
