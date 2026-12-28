/* B110_ZK_6442_BiglistboxOnscrollPositionTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_BiglistboxOnscrollPositionTest extends WebDriverTestCase {
	@Test
	public void onScrollKeepsTheRowWhenScrollingOneColumn() {
		connect();
		waitResponse();
		scroll("Y", 3);
		assertEquals("0,3", jq("$pos").text());

		scroll("X", 1);
		assertEquals("1,3", jq("$pos").text());
	}

	@Test
	public void onScrollIsSentWhenTheColumnsAreLoadedFromTheServer() {
		connect();
		waitResponse();
		scroll("Y", 3);
		assertEquals("0,3", jq("$pos").text());

		// column 500 is far outside of what the client holds
		scroll("X", 500);
		assertEquals("500,3", jq("$pos").text());
	}

	// what the scroll bar calls when the user moves it to the given step
	private void scroll(String axis, int step) {
		eval("zk.Widget.$('$big')._doScroll" + axis + "(" + step + ")");
		sleep(200);
		waitResponse();
	}
}
