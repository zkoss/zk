/* B110_ZK_6447_SelectNameEncodeTest.java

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

public class B110_ZK_6447_SelectNameEncodeTest extends WebDriverTestCase {
	@Test
	public void selectKeepsTheNameInName() {
		connect();
		waitResponse();
		String select = "zk.Widget.$('$lb').$n()";
		assertEquals("SELECT", getEval(select + ".tagName"));
		assertEquals("false", getEval("'' + " + select + ".hasAttribute('data-b110n5')"),
				"the name must not add an attribute");
		assertEquals("n\" data-b110n5=\"1", getEval(select + ".getAttribute('name')"));
	}
}
