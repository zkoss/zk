/* B110_ZK_6441_DateboxPopupWidthUnitTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_DateboxPopupWidthUnitTest extends WebDriverTestCase {
	@Test
	public void popupWiderThanTheViewportIsLimitedToIt() {
		connect();
		waitResponse();
		click(jq("$db").find(".z-datebox-button"));
		waitResponse();
		assertTrue(jq(".z-datebox-popup").isVisible());
		double viewport = Double.parseDouble(getEval("'' + jq.innerWidth()"));
		double calendar = Double.parseDouble(getEval("'' + jq('.z-datebox-popup .z-calendar')[0].offsetWidth"));
		assertTrue(calendar > viewport, "the calendar must be wider than the viewport for this test: " + calendar);
		String width = getEval("zk.Widget.$('$db').$n('pp').style.width");
		assertTrue(width.matches("\\d+(\\.\\d+)?px"), "inline width of the popup: " + width);
		assertEquals(viewport - 20, Double.parseDouble(width.replace("px", "")), 20);
	}
}
