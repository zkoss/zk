/* B110_ZK_6441_CalendarViewTouchRebind_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:05:33 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6441_CalendarViewTouchRebind_TabletTest extends TabletWebDriverTestCase {
	private static final String CALENDAR = "zk.Widget.$('$cal')";
	private static final String SWIPE_BOUND = "'' + !!" + CALENDAR + "._swipe";

	@Test
	public void swipeIsBoundAgainAfterTheViewChanges() {
		connect("/test2/B110-ZK-6441-CalendarViewTouchRebind.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		// a widget binds its swipe 300 ms after it is bound
		sleep(1000);
		assertEquals("true", getEval(SWIPE_BOUND), "after the first rendering");

		eval(CALENDAR + ".$n('ty').click()");
		waitResponse();
		sleep(1500);
		assertEquals("year", getEval(CALENDAR + "._view"), "a tap on the year shows the years");
		assertEquals("true", getEval(SWIPE_BOUND), "after the view changed");
	}

	private static final String CALENDAR2 = "zk.Widget.$('$cal2')";
	private static final String CALENDAR3 = "zk.Widget.$('$cal3')";
	private static final String TAP = tap(CALENDAR2);
	private static final String DOUBLE_TAPS = "'' + (window.z7dbl || 0)";

	// one finger down and up on the first cell of a calendar
	private static String tap(String calendar) {
		return "(function (el) { var r = el.getBoundingClientRect(),"
				+ " t = new Touch({identifier: 1, target: el, clientX: r.left + 5, clientY: r.top + 5});"
				+ " el.dispatchEvent(new TouchEvent('touchstart', {bubbles: true, cancelable: true,"
				+ " touches: [t], targetTouches: [t], changedTouches: [t]}));"
				+ " el.dispatchEvent(new TouchEvent('touchend', {bubbles: true, cancelable: true,"
				+ " touches: [], targetTouches: [], changedTouches: [t]}));"
				+ " })(jq(" + calendar + ".$n('mid')).find('td')[0])";
	}

	@Test
	public void doubleTapIsBoundOnceAfterTheViewChanges() {
		connect("/test2/B110-ZK-6441-CalendarViewTouchRebind.zul");
		waitResponse();
		sleep(1000);
		eval(CALENDAR2 + ".$n('ty').click()");
		waitResponse();
		sleep(1500);
		assertEquals("year", getEval(CALENDAR2 + "._view"), "a tap on the year shows the years");

		eval(TAP);
		// longer than the 500 ms in which a second tap makes a double tap
		sleep(800);
		assertEquals("0", getEval(DOUBLE_TAPS), "one tap is no double tap");
		eval(TAP);
		eval(TAP);
		sleep(300);
		assertEquals("1", getEval(DOUBLE_TAPS), "two taps are one double tap");
	}

	@Test
	public void oneTapAfterTheTodayLinkIsNoDoubleTap() {
		connect("/test2/B110-ZK-6441-CalendarViewTouchRebind.zul");
		waitResponse();
		sleep(1000);
		eval(CALENDAR3 + ".$n('ty').click()");
		waitResponse();
		sleep(1500);
		assertEquals("year", getEval(CALENDAR3 + "._view"), "a tap on the year shows the years");

		// the today link sets the value, which redraws the calendar, and changes the view
		eval(CALENDAR3 + ".$n('today').click()");
		waitResponse();
		sleep(1500);
		assertEquals("day", getEval(CALENDAR3 + "._view"), "the today link shows the days");
		eval(tap(CALENDAR3));
		sleep(800);
		assertEquals("0", getEval("'' + (window.z7dbl3 || 0)"), "one tap is no double tap");
	}
}
