/* B110_ZK_6443_TouchSpinnerStepOnRelease_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
@Tag("WcagTestOnly")
public class B110_ZK_6443_TouchSpinnerStepOnRelease_TabletTest extends TabletWebDriverTestCase {
	// a touchend goes to the element the touch began on and carries the point where the finger lifted
	private static final String TOUCH = "function touch(type, el, at) { var r = at.getBoundingClientRect(),"
			+ " x = r.left + r.width / 2, y = r.top + r.height / 2, t = new Touch({identifier: 1, target: el,"
			+ " clientX: x, clientY: y, pageX: x, pageY: y, screenX: x, screenY: y}), on = type == 'touchend' ? [] : [t];"
			+ " el.dispatchEvent(new TouchEvent(type, {bubbles: true, cancelable: true, touches: on, targetTouches: on,"
			+ " changedTouches: [t]})); }";

	private void open() {
		connect("/test2/B110-ZK-6443-TouchSpinnerStepOnRelease.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
	}

	private double value(String id) {
		return Double.parseDouble(getEval("zk.Widget.$('$" + id + "').getInputNode().value"));
	}

	private void pressPlus(String id, String zcls) {
		// 300ms: longer than the 200ms auto-repeat, shorter than a long press
		getActions().moveToElement(toElement(jq("$" + id + " ." + zcls + "-up")))
				.clickAndHold().pause(Duration.ofMillis(300)).perform();
	}

	private void stepsOnRelease(String id, String zcls, double before, double after) {
		open();
		assertEquals(before, value(id), 0.0001, "initial value");
		pressPlus(id, zcls);
		assertEquals(before, value(id), 0.0001, "the value while the plus button is pressed");
		getActions().release().perform();
		waitResponse();
		assertEquals(after, value(id), 0.0001, "the value after the release over the plus button");
	}

	private double touchPlusAndLiftOver(String id, String liftOver) {
		return Double.parseDouble(getEval("(function () {" + TOUCH + " var w = zk.Widget.$('$" + id + "'),"
				+ " up = w.$n('btn-up'); touch('touchstart', up, up); touch('touchend', up, " + liftOver + ");"
				+ " return w.getInputNode().value; })()"));
	}

	private void releaseElsewhere(String id, double before, double after) {
		open();
		assertEquals(before, touchPlusAndLiftOver(id, "w.getInputNode()"), 0.0001,
				"the value after the finger left the plus button and lifted over the input");
		assertEquals(after, touchPlusAndLiftOver(id, "up"), 0.0001, "the value after a tap on the plus button");
	}

	@Test
	public void spinnerStepsOnRelease() {
		stepsOnRelease("sp", "z-spinner", 5, 6);
	}

	@Test
	public void doublespinnerStepsOnRelease() {
		stepsOnRelease("dsp", "z-doublespinner", 1.5, 2);
	}

	@Test
	public void spinnerReleaseElsewhereDoesNotStep() {
		releaseElsewhere("sp", 5, 6);
	}

	@Test
	public void doublespinnerReleaseElsewhereDoesNotStep() {
		releaseElsewhere("dsp", 1.5, 2);
	}
}
