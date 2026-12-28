/* B110_ZK_6441_CombobuttonAutodisableReenableTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:25:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_CombobuttonAutodisableReenableTest extends WebDriverTestCase {
	@Test
	public void staysDisabledWhenOnClickDisablesIt() {
		connect();
		waitResponse();
		assertFalse(jq("$cb").is("[disabled]"));
		click(jq("$cb").find(".z-combobutton-text"));
		waitResponse();
		sleep(1000);
		assertEquals("clicked", jq("$msg").text());
		assertEquals("true", getEval("'' + zk.Widget.$('$cb').isDisabled()"));
		assertTrue(jq("$cb").is("[disabled]"));
	}
}
