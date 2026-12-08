/* B110_ZK_6080Test.java

        Purpose:
                
        Description:
                
        History:
                Fri May 08 17:37:42 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6080Test extends WebDriverTestCase {

	@Test
	public void groupfootRendersInsideRowsAtRuntime() {
		connect();
		waitResponse();
		assertTrue(jq("$grid").exists(), "grid should render");
		assertTrue(jq("$gf1").exists(), "groupfoot should render inside rows");
		assertEquals("Fruit subtotal: $1.50", jq("$footLabel").text(),
				"groupfoot child label should be rendered");
	}
}
