/* B110_ZK_6446Test.java

		Purpose:

		Description:

		History:
				Fri Dec 25 12:47:39 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6446Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		waitResponse();
		String expanded = "'' + zk.Widget.$('$cb').$n().getAttribute('aria-expanded')";
		assertEquals("false", getEval(expanded), "before open");
		eval("zk.Widget.$('$cb').open()");
		sleep(1500);
		assertEquals("true", getEval(expanded), "while open");
		eval("zk.Widget.$('$cb').close()");
		sleep(1500);
		assertEquals("false", getEval(expanded), "after close");
	}
}
