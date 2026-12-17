/* B110_ZK_6407Test.java

		Purpose:

		Description:

		History:
				Thu Dec 17 15:15:39 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6407Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();

		JQuery win = jq("$win");
		int left = win.offsetLeft();
		int top = win.offsetTop();
		click(jq("$overlap"));
		waitResponse();
		getActions().clickAndHold(toElement(win.find(".z-window-header")))
				.moveByOffset(200, 40)
				.release()
				.perform();
		waitResponse();
		Assertions.assertNotEquals(left, win.offsetLeft(), "precondition: the drag moved the window");
		click(jq("$embed"));
		waitResponse();
		Assertions.assertEquals(left, win.offsetLeft(), "the embedded window is back at its left");
		Assertions.assertEquals(top, win.offsetTop(), "the embedded window is back at its top");
	}
}
