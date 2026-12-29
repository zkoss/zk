/* B110_ZK_6441_SpinButtonBodyListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_SpinButtonBodyListenerTest extends WebDriverTestCase {
	@Test
	public void spinnerRemovedWhilePressed() {
		pressThenRemove("sp", ".z-spinner-up");
	}

	@Test
	public void doublespinnerRemovedWhilePressed() {
		pressThenRemove("dsp", ".z-doublespinner-up");
	}

	@Test
	public void timeboxRemovedWhilePressed() {
		pressThenRemove("tb", ".z-timebox-up");
	}

	private void pressThenRemove(String id, String upButton) {
		connect();
		waitResponse();
		int idle = bodyListeners();
		getActions().clickAndHold(toElement(jq("$" + id).find(upButton))).perform();
		assertEquals(idle + 1, bodyListeners(), "a pressed spin button listens to the release on the body");
		eval("zk.Widget.$('$" + id + "').detach()");
		assertEquals(idle, bodyListeners(), "the removed widget must not listen on the body any more");
		getActions().moveToElement(toElement(jq("$lbl"))).release().perform();
		waitResponse();
		assertEquals("none", getEval("window.z13Errors.join(' | ') || 'none'"), "JavaScript errors on release");
	}

	private int bodyListeners() {
		return Integer.parseInt(getEval("'' + ((jq._data(document.body, 'events') || {}).touchcancel || []).length"));
	}
}
