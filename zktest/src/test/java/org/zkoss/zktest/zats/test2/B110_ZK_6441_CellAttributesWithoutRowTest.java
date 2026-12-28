/* B110_ZK_6441_CellAttributesWithoutRowTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_CellAttributesWithoutRowTest extends WebDriverTestCase {
	@Test
	public void cellOutsideRowAndBoxKeepsItsAttributes() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertEquals("id: true, class: true, colspan: 2", jq("$out").text());
	}
}
