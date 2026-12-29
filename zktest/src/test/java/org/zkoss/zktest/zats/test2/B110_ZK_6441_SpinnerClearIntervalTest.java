/* B110_ZK_6441_SpinnerClearIntervalTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:55:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_SpinnerClearIntervalTest extends WebDriverTestCase {
	@Test
	public void spinnerIntervalStops() {
		startThenStop("sp");
	}

	@Test
	public void doublespinnerIntervalStops() {
		startThenStop("dsp");
	}

	// za11y steps on release and never starts the interval from the mouse, so drive it through the widget
	private void startThenStop(String id) {
		connect();
		waitResponse();
		String widget = "zk.Widget.$('$" + id + "')", initial = value(id);
		eval(widget + "._startAutoIncProc(true)");
		assertNotEquals("undefined", getEval("'' + " + widget + ".timerId"));
		for (int i = 0; i < 30 && initial.equals(value(id)); i++)
			sleep(100);
		eval(widget + "._stopAutoIncProc()");
		String stopped = value(id);
		assertNotEquals(initial, stopped, "the interval steps the value while it runs");
		assertEquals("undefined", getEval("'' + " + widget + ".timerId"));
		sleep(700);
		assertEquals(stopped, value(id), "no step after the interval is stopped");
	}

	private String value(String id) {
		return jq("$" + id).find("input").val();
	}
}
