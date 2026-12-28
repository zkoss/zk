/* B110_ZK_6441_SpinButtonBodyListener_TabletTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 12:00:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6441_SpinButtonBodyListener_TabletTest extends TabletWebDriverTestCase {
	private static final String VALUE = "'' + window.touched.getInputNode().value";

	/** Taps the up button of a box whose first step detaches or moves it. */
	private void tapUp(String id, String widgetClass) {
		connect("/test2/B110-ZK-6441-SpinButtonBodyListener.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		// za11y steps on the release, where no repeat starts
		eval(widgetClass + ".prototype.shallStepOnRelease_ = function () { return false; }");
		eval("(function () { var w = window.touched = zk.Widget.$('$" + id + "'), up = w.$n('btn-up'), r = up.getBoundingClientRect(),"
				+ " x = r.left + r.width / 2, y = r.top + r.height / 2,"
				+ " t = new Touch({identifier: 1, target: up, clientX: x, clientY: y, pageX: x, pageY: y, screenX: x, screenY: y});"
				+ " ['touchstart', 'touchend'].forEach(function (type) { var on = type == 'touchend' ? [] : [t];"
				+ " up.dispatchEvent(new TouchEvent(type, {bubbles: true, cancelable: true, touches: on, targetTouches: on,"
				+ " changedTouches: [t]})); }); })()");
	}

	/** Presses the up button right after a drag, when zk.dragging is still true on iOS. */
	private void pressUpAfterADrag(String widgetClass, String child, boolean hold) {
		connect("/test2/B110-ZK-6441-SpinButtonBodyListener.zul");
		waitResponse();
		eval(widgetClass + ".prototype.shallStepOnRelease_ = function () { return false; }");
		eval("(function () { zk.dragging = true; setTimeout(function () { zk.dragging = false; }, 500);"
				+ " var w = window.touched = zk.Widget.$('$" + child + "'), up = w.$n('btn-up'), r = up.getBoundingClientRect(),"
				+ " x = r.left + r.width / 2, y = r.top + r.height / 2,"
				+ " t = new Touch({identifier: 1, target: up, clientX: x, clientY: y, pageX: x, pageY: y, screenX: x, screenY: y}),"
				+ " fire = function (type) { var on = type == 'touchend' ? [] : [t];"
				+ " up.dispatchEvent(new TouchEvent(type, {bubbles: true, cancelable: true, touches: on, targetTouches: on,"
				+ " changedTouches: [t]})); }; fire('touchstart');"
				+ " setTimeout(function () { window.released = '' + w.getInputNode().value; fire('touchend'); }, " + (hold ? 1500 : 100) + "); })()");
		sleep(hold ? 1800 : 400);
		String released = getEval("'' + window.released");
		double value = Double.parseDouble(released);
		assertTrue(hold ? value > 3 : value <= 2, "the value at the release: " + released);
		sleep(1000);
		assertEquals(released, getEval(VALUE), "the value one second after the release");
	}

	@Test
	public void spinnerHeldAfterADragRepeats() {
		pressUpAfterADrag("zul.inp.Spinner", "sp", true);
	}

	@Test
	public void doublespinnerHeldAfterADragRepeats() {
		pressUpAfterADrag("zul.inp.Doublespinner", "dsp", true);
	}

	@Test
	public void spinnerTappedAfterADragStops() {
		pressUpAfterADrag("zul.inp.Spinner", "sp", false);
	}

	@Test
	public void doublespinnerTappedAfterADragStops() {
		pressUpAfterADrag("zul.inp.Doublespinner", "dsp", false);
	}

	private void removedByItsOwnStep(String id, String widgetClass) {
		tapUp(id, widgetClass);
		assertEquals("0", getEval("'' + jq('$" + id + "').length"), "the first step removes the box");
		sleep(1500);
		assertEquals("none", getEval("window.z13Errors.join(' | ') || 'none'"), "JavaScript errors after the release");
	}

	private void movedByItsOwnStep(String id, String widgetClass) {
		tapUp(id, widgetClass);
		assertEquals("moved", getEval("window.touched.parent.id"), "the first step moves the box");
		String released = getEval(VALUE);
		sleep(1500);
		assertEquals(released, getEval(VALUE), "the value after the release");
	}

	@Test
	public void spinnerRemovedByItsOwnStep() {
		removedByItsOwnStep("spGone", "zul.inp.Spinner");
	}

	@Test
	public void doublespinnerRemovedByItsOwnStep() {
		removedByItsOwnStep("dspGone", "zul.inp.Doublespinner");
	}

	@Test
	public void spinnerMovedByItsOwnStepStops() {
		movedByItsOwnStep("spMoved", "zul.inp.Spinner");
	}

	@Test
	public void doublespinnerMovedByItsOwnStepStops() {
		movedByItsOwnStep("dspMoved", "zul.inp.Doublespinner");
	}
}
