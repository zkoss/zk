/* B110_ZK_6441_MenubarScrollTimerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:05:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_MenubarScrollTimerTest extends WebDriverTestCase {
	@Test
	public void menubarRemovedWhileScrolling() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertEquals("true", jq("$started").text(), "the click on the right arrow must start a scroll");
		assertFalse(jq("@menubar").exists());
		sleep(300);
		assertEquals("none", getEval("window.z14Errors[0] || 'none'"), "JavaScript error after the menubar is removed");
	}
}
