/* B110_ZK_6443_TouchTimepickerViewportHeight_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 21:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6443_TouchTimepickerViewportHeight_TabletTest extends TabletWebDriverTestCase {
	@Test
	public void listEndsAtTheBottomOfTheViewport() {
		connect("/test2/B110-ZK-6443-TouchTimepickerViewportHeight.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		assertEquals("true", getEval("'' + !!zk.Widget.$('$tp').$n('cave2')"), "the tablet timepicker must be in use");

		// ZK sends onSize to a mobile browser on an orientation change only,
		// so any other change of the viewport height leaves _innerHeight behind: here by 200px
		eval("(function () { var tp = zk.Widget.$('$tp'); tp._innerHeight = jq.innerHeight() - 200; tp.open(); })()");
		waitResponse();
		sleep(1000); // the list slides in
		assertEquals("true", getEval("'' + zk.Widget.$('$tp').isOpen()"), "the list must be open");
		int gap = Integer.parseInt(getEval("'' + Math.round(Math.abs(jq.innerHeight()"
				+ " - zk.Widget.$('$tp').$n('pp').getBoundingClientRect().bottom))"));
		assertTrue(gap <= 30, "distance from the bottom of the list to the bottom of the viewport: " + gap + "px");
	}
}
