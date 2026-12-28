/* B110_ZK_6441_NotificationFloatupFloatingChildTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_NotificationFloatupFloatingChildTest extends WebDriverTestCase {
	// sends a float-up to the notification and returns how often it brought itself to the top;
	// the origin is the notification itself, or a floating widget whose parent is the notification
	private static String topmostCalls(boolean fromFloatingChild) {
		return "(function () { var ntf = zk.Widget.$(jq('.z-notification')[0]), child = new zk.Widget(),"
				+ " count = 0, top = ntf.setTopmost;"
				+ " child.parent = ntf;"
				+ " child.isFloating_ = function () { return true; };"
				+ " ntf.setTopmost = function () { count++; return top.apply(this, arguments); };"
				+ " try { ntf.onFloatUp({origin: " + (fromFloatingChild ? "child" : "ntf") + "}, {}); }"
				+ " finally { delete ntf.setTopmost; }"
				+ " return '' + count; })()";
	}

	@Test
	public void floatUpFromAFloatingChildDoesNotRaiseTheNotification() {
		connect();
		waitResponse();
		click(jq("$show"));
		waitResponse();
		sleep(700);
		assertTrue(jq(".z-notification").isVisible());
		assertEquals("1", getEval(topmostCalls(false)), "a float-up of the notification itself brings it to the top");
		assertEquals("0", getEval(topmostCalls(true)), "a floating child is brought to the top by its own float-up");
		assertTrue(jq(".z-notification").isVisible());
	}

	@Test
	public void clickInsideKeepsItOpenAndClickOutsideClosesIt() {
		connect();
		waitResponse();
		click(jq("$show"));
		waitResponse();
		sleep(700);
		assertTrue(jq(".z-notification").isVisible());
		click(jq(".z-notification"));
		waitResponse();
		sleep(700);
		assertTrue(jq(".z-notification").isVisible());
		click(jq("$out"));
		waitResponse();
		sleep(1000);
		assertFalse(jq(".z-notification").exists());
	}
}
