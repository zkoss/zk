/* B110_ZK_6465Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 12:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6465Test extends WebDriverTestCase {

	@Test
	public void testButtonAtTheRightEdgeOfAWidenedBox() {
		connect();
		waitResponse();

		for (String id : new String[] { "fixed", "flex" }) {
			assertEquals(400, rect(id, "", "width"), 1, id + " width");
			// the box's 1px border is all that is left between the two edges
			assertEquals(0, rect(id, "", "right") - rect(id, ".z-daterangebox-button", "right"), 1.01,
					id + " button's distance from the right edge");
		}

		assertTrue(rect("auto", "", "width") < 400, "a box without a width keeps its content size");
		assertTrue(rect("auto", ".z-daterangebox-begin", "width") < 130, "begin input hugs its content");
		assertTrue(rect("auto", ".z-daterangebox-end", "width") < 130, "end input hugs its content");
	}

	private double rect(String id, String child, String property) {
		String element = "jq('$" + id + "')[0]" + (child.isEmpty() ? "" : ".querySelector('" + child + "')");
		return Double.parseDouble(getEval(element + ".getBoundingClientRect()." + property));
	}
}
