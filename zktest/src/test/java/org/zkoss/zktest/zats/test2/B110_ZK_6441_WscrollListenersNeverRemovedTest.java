/* B110_ZK_6441_WscrollListenersNeverRemovedTest.java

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

public class B110_ZK_6441_WscrollListenersNeverRemovedTest extends WebDriverTestCase {
	@Test
	public void destroyRemovesTheWheelListeners() {
		connect();
		waitResponse();
		assertEquals("2", getEval("'' + ((jq._data(zk.Widget.$('$big').$n('body'), 'events') || {})"
				+ ".mousewheel || []).length"), "one wheel listener for each scrollbar");

		click(jq("$destroy"));
		waitResponse();
		assertEquals("0", jq("$out").text());
	}
}
