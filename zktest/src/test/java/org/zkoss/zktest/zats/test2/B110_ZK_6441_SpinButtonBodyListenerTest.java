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

	@Test
	public void spinnerRemovedByItsOwnStep() {
		pressToRemove("spGone", ".z-spinner-up", "zul.inp.Spinner");
	}

	@Test
	public void doublespinnerRemovedByItsOwnStep() {
		pressToRemove("dspGone", ".z-doublespinner-up", "zul.inp.Doublespinner");
	}

	@Test
	public void timeboxRemovedByItsOwnStep() {
		pressToRemove("tbGone", ".z-timebox-up", "zul.db.Timebox");
	}

	private void pressToRemove(String id, String upButton, String widgetClass) {
		connect();
		waitResponse();
		// za11y steps on the release, where no repeat starts
		eval(widgetClass + ".prototype.shallStepOnRelease_ = function () { return false; }");
		getActions().clickAndHold(toElement(jq("$" + id).find(upButton))).perform();
		assertEquals("0", getEval("'' + jq('$" + id + "').length"), "the first step removes the box");
		getActions().release().perform();
		sleep(1500);
		assertEquals("none", getEval("window.z13Errors.join(' | ') || 'none'"), "JavaScript errors after the release");
	}

	@Test
	public void spinnerMovedByItsOwnStepStops() {
		pressToMove("spMoved", ".z-spinner-up", "zul.inp.Spinner");
	}

	@Test
	public void doublespinnerMovedByItsOwnStepStops() {
		pressToMove("dspMoved", ".z-doublespinner-up", "zul.inp.Doublespinner");
	}

	@Test
	public void timeboxMovedByItsOwnStepStops() {
		pressToMove("tbMoved", ".z-timebox-up", "zul.db.Timebox");
	}

	private void pressToMove(String id, String upButton, String widgetClass) {
		connect();
		waitResponse();
		eval(widgetClass + ".prototype.shallStepOnRelease_ = function () { return false; }");
		getActions().clickAndHold(toElement(jq("$" + id).find(upButton))).perform();
		assertEquals("moved", getEval("zk.Widget.$('$" + id + "').parent.id"), "the first step moves the box");
		getActions().release().perform();
		String value = "zk.Widget.$('$" + id + "').getInputNode().value",
				released = getEval(value);
		sleep(1500);
		assertEquals(released, getEval(value), "the value after the release");
	}
}
