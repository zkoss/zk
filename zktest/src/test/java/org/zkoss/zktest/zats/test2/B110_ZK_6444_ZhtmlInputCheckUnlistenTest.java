/* B110_ZK_6444_ZhtmlInputCheckUnlistenTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:36:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6444_ZhtmlInputCheckUnlistenTest extends WebDriverTestCase {
	@Test
	public void unbindRemovesTheCheckListener() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertEquals("1,0,1", jq("$out").text());
		click(jq("$cb"));
		waitResponse();
		assertEquals("checked: true", jq("$msg").text());
	}
}
