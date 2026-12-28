/* B110_ZK_6440_ScrollintoviewDelayQueueTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 22:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ScrollintoviewDelayQueueTest extends WebDriverTestCase {
	private static final String IN_VIEWPORT = "(function (n) { var top = n.getBoundingClientRect().top;"
			+ " return '' + (top >= 0 && top < window.innerHeight); })";

	@Test
	public void scrollsToAnElementOutsideEveryWidget() {
		connect();
		waitResponse();
		click(jq("$plain"));
		waitResponse();
		sleep(500);
		assertEquals("ok", jq("$out").text());
		assertEquals("true", getEval(IN_VIEWPORT + "(document.getElementById('b110ZkK14Plain'))"));
		assertEquals("false", getEval("'' + ('nouuid' in zk.delayQue)"));
	}

	@Test
	public void keepsNoQueueOfAWidgetAfterItsFunctionsRan() {
		connect();
		waitResponse();
		assertEquals("false", getEval(IN_VIEWPORT + "(zk.Widget.$('$target').$n())"));
		click(jq("$scroll"));
		waitResponse();
		sleep(500);
		assertEquals("true", getEval(IN_VIEWPORT + "(zk.Widget.$('$target').$n())"));
		assertEquals("false", getEval("'' + (zk.Widget.$('$target').uuid in zk.delayQue)"));
	}
}
