/* B110_ZK_6440_ClearcssflexClearsSiblingsTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ClearcssflexClearsSiblingsTest extends WebDriverTestCase {
	@Test
	public void siblingKeepsItsFlexInAColumn() {
		connect();
		waitResponse();
		assertTrue(jq("$a").hasClass("z-flex-item"));
		assertTrue(jq("$b").hasClass("z-flex-item"));
		assertTrue(jq("$box").hasClass("z-flex-column"));
		click(jq("$btn"));
		waitResponse();
		assertEquals("a=false b=true box=true", jq("$out").text());
	}
}
