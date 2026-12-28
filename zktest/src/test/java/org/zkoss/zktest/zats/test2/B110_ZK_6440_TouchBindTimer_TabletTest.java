/* B110_ZK_6440_TouchBindTimer_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6440_TouchBindTimer_TabletTest extends TabletWebDriverTestCase {
	private void tap(int times) {
		eval("(function () {"
				+ "var n = zk.Widget.$('$target').$n(), r = n.getBoundingClientRect(), x = r.left + 10, y = r.top + 10,"
				+ "t = new Touch({identifier: 1, target: n, clientX: x, clientY: y, pageX: x, pageY: y,"
				+ " screenX: x, screenY: y});"
				+ "for (var i = 0; i < " + times + "; i++) {"
				+ "n.dispatchEvent(new TouchEvent('touchstart', {bubbles: true, cancelable: true,"
				+ " touches: [t], targetTouches: [t], changedTouches: [t]}));"
				+ "n.dispatchEvent(new TouchEvent('touchend', {bubbles: true, cancelable: true,"
				+ " touches: [], targetTouches: [], changedTouches: [t]}));"
				+ "}"
				+ "})()");
	}

	@Test
	public void oneTapAfterTwoRenderingsIsNotADoubleClick() {
		connect("/test2/B110-ZK-6440-TouchBindTimer.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		// the touch handlers of a widget are bound 300 ms after the widget
		sleep(600);
		eval("(function () { var w = zk.Widget.$('$target'); w.rerender(-1); w.rerender(-1); })()");
		sleep(600);
		tap(1);
		assertEquals("0", jq("$out").text(), "one tap");
		tap(2);
		assertEquals("1", jq("$out").text(), "two more taps");
	}
}
