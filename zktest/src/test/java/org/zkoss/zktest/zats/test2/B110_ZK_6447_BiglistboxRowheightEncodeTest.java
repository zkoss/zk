/* B110_ZK_6447_BiglistboxRowheightEncodeTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6447_BiglistboxRowheightEncodeTest extends WebDriverTestCase {
	@Test
	public void rowHeightStaysInsideTheStyleAttribute() {
		connect();
		waitResponse();
		assertTrue(jq("$big").find(".z-biglistbox-row").exists(), "the rows are rendered");

		click(jq("$count"));
		waitResponse();
		assertEquals("0", jq("$out").text());
	}
}
