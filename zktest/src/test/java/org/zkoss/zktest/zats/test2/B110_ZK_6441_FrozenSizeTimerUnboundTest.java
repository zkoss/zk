/* B110_ZK_6441_FrozenSizeTimerUnboundTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_FrozenSizeTimerUnboundTest extends WebDriverTestCase {
	@Test
	public void smoothFrozenRemovedRightAfterSizing() {
		sizeThenRemove("b1", "fz1", true);
	}

	@Test
	public void legacyFrozenRemovedRightAfterSizing() {
		sizeThenRemove("b2", "fz2", false);
	}

	private void sizeThenRemove(String button, String frozen, boolean smooth) {
		connect();
		waitResponse();
		assertEquals("" + smooth, getEval("'' + zk.Widget.$('$" + frozen + "')._smoothFrozenEnabled()"));
		assertEquals("none", getEval("window.z30Errors.join(' | ') || 'none'"), "JavaScript errors before the click");
		click(jq("$" + button));
		waitResponse();
		sleep(300);
		assertFalse(jq("$" + frozen).exists());
		assertEquals("none", getEval("window.z30Errors.join(' | ') || 'none'"), "JavaScript errors after the frozen is removed");
	}
}
