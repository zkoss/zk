/* B110_ZK_6442_TimepickerPopupWidthUnitTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:55:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.zktest.zats.wcag.Reflow;

public class B110_ZK_6442_TimepickerPopupWidthUnitTest extends WebDriverTestCase {
	@AfterEach
	public void restoreViewport() {
		Reflow.clearViewport(getWebDriver());
	}

	@Test
	public void popupIsNotWiderThanANarrowViewport() {
		connect();
		waitResponse();
		assertEquals(Reflow.WIDTH, Reflow.setViewport(getWebDriver(), Reflow.WIDTH, Reflow.HEIGHT),
				"the CSS viewport did not reach " + Reflow.WIDTH + "px");
		waitResponse(true);

		click(jq("$tp .z-timepicker-button"));
		waitResponse();
		assertTrue(jq(".z-timepicker-popup").isVisible(), "the list of times is open");

		// window.innerWidth, not jq.innerWidth(): the open list can add a page scrollbar, which narrows the latter
		String[] width = getEval("zk.Widget.$('$tp').$n('pp').offsetWidth + ',' + (window.innerWidth - 20)").split(",");
		assertTrue(Integer.parseInt(width[0]) <= Integer.parseInt(width[1]),
				"the list is " + width[0] + "px wide, the viewport leaves " + width[1] + "px");
	}
}
