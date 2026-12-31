/* F110_ZK_6464_G2_1Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:26:01 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_1Test extends WebDriverTestCase {
	private static final String SPINNER = "z-spinner";
	private static final String DOUBLESPINNER = "z-doublespinner";
	private static final String TIMEBOX = "z-timebox";
	// Longer than several 200 ms (spinners) and 300 ms (timebox) repeats.
	private static final long HOLD = 1000;

	private boolean za11y() {
		return Boolean.parseBoolean(getEval("!!window.za11y"));
	}

	private String valueOf(String id) {
		return jq("$" + id + " input").val();
	}

	private void clickButton(String id, String zcls, boolean up) {
		getActions().moveToElement(toElement(jq("$" + id + " ." + zcls + (up ? "-up" : "-down")))).click().perform();
		waitResponse();
	}

	private void pressAndHoldUp(String id, String zcls, long millis) {
		getActions().moveToElement(toElement(jq("$" + id + " ." + zcls + "-up")))
				.clickAndHold()
				.pause(Duration.ofMillis(millis))
				.perform();
	}

	private void release() {
		getActions().release().perform();
		waitResponse();
	}

	private void assertIcons(String id, String zcls) {
		assertTrue(jq("$" + id + " ." + zcls + "-up").find("i").hasClass("z-icon-angle-up"), id + " up icon");
		assertTrue(jq("$" + id + " ." + zcls + "-down").find("i").hasClass("z-icon-angle-down"), id + " down icon");
	}

	// Only the held half of the button is active.
	private void assertActive(String id, String zcls, boolean held) {
		assertEquals(held, jq("$" + id + " ." + zcls + "-up").hasClass(zcls + "-active"), id + " up half active");
		assertFalse(jq("$" + id + " ." + zcls + "-down").hasClass(zcls + "-active"), id + " down half active");
	}

	private void assertReleaseOutsideStops(String id, String zcls) {
		String before = valueOf(id);
		pressAndHoldUp(id, zcls, HOLD);
		getActions().moveToElement(toElement(jq("$outside"))).perform();
		assertActive(id, zcls, true);
		release();
		assertNotEquals(before, valueOf(id), id + " stepped while held");
		assertStopsChanging(id);
		assertActive(id, zcls, false);
	}

	// The timebox steps the field at the caret: put it on the hours.
	private void caretToHours(String id) {
		eval("function () { var n = jq('$" + id + " input')[0]; n.focus(); zk(n).setSelectionRange(0, 0); }()");
		waitResponse();
	}

	private void focus(String id) {
		getActions().click(toElement(jq("$" + id + " input"))).perform();
		waitResponse();
	}

	private void press(CharSequence key) {
		getActions().sendKeys(key).perform();
		waitResponse();
	}

	// Detaches the widget on the client and attaches it again, so its input shows whether it still steps.
	private void detachAndReattach(String id) {
		eval("function () { var w = zk.Widget.$('$" + id + "'), p = w.parent; p.removeChild(w); p.appendChild(w); }()");
	}

	// A disabled input cannot take the focus, so the key is dispatched to it
	private void keyDownOnInput(String id, boolean up) {
		eval("function () { var e = new KeyboardEvent('keydown', {key: '" + (up ? "ArrowUp" : "ArrowDown") + "', bubbles: true}),"
				+ " code = {get: function () { return " + (up ? 38 : 40) + "; }};"
				+ " Object.defineProperty(e, 'keyCode', code); Object.defineProperty(e, 'which', code);"
				+ " jq('$" + id + " input')[0].dispatchEvent(e); }()");
		waitResponse();
	}

	private double doubleValueOf(String id) {
		return Double.parseDouble(valueOf(id));
	}

	private void assertStopsChanging(String id) {
		String value = valueOf(id);
		sleep(700);
		assertEquals(value, valueOf(id), id + " must not keep stepping");
	}

	private void assertDetachWhileHeldStops(String id, String zcls) {
		pressAndHoldUp(id, zcls, 400);
		detachAndReattach(id);
		String value = valueOf(id);
		sleep(700);
		assertEquals(value, valueOf(id), id + " must stop stepping once detached");
		release();
		assertEquals(value, valueOf(id), id + ": the release after a re-attach must not step");
	}

	@Test
	public void testSpinner() {
		connect();
		assertIcons("sp", SPINNER);
		clickButton("sp", SPINNER, true);
		assertEquals("6", valueOf("sp"));
		clickButton("sp", SPINNER, false);
		assertEquals("5", valueOf("sp"));

		focus("sp");
		press(Keys.ARROW_UP);
		assertEquals("6", valueOf("sp"));
		press(Keys.ARROW_DOWN);
		assertEquals("5", valueOf("sp"));

		pressAndHoldUp("sp", SPINNER, HOLD);
		if (za11y()) {
			assertEquals("5", valueOf("sp"), "with za11y a held button does not step");
			release();
			assertEquals("6", valueOf("sp"), "with za11y the release steps once");
		} else {
			int held = Integer.parseInt(valueOf("sp"));
			assertActive("sp", SPINNER, true);
			release();
			assertActive("sp", SPINNER, false);
			assertTrue(held > 6, "without za11y a held button keeps stepping: " + held);
		}
		assertStopsChanging("sp");

		assertDetachWhileHeldStops("sp", SPINNER);
	}

	@Test
	public void testDoublespinner() {
		connect();
		assertIcons("dsp", DOUBLESPINNER);
		clickButton("dsp", DOUBLESPINNER, true);
		assertEquals("2.0", valueOf("dsp"));
		clickButton("dsp", DOUBLESPINNER, false);
		assertEquals("1.5", valueOf("dsp"));

		focus("dsp");
		press(Keys.ARROW_UP);
		assertEquals("2.0", valueOf("dsp"));
		press(Keys.ARROW_DOWN);
		assertEquals("1.5", valueOf("dsp"));

		pressAndHoldUp("dsp", DOUBLESPINNER, HOLD);
		if (za11y()) {
			assertEquals("1.5", valueOf("dsp"), "with za11y a held button does not step");
			release();
			assertEquals("2.0", valueOf("dsp"), "with za11y the release steps once");
		} else {
			double held = doubleValueOf("dsp");
			assertActive("dsp", DOUBLESPINNER, true);
			release();
			assertActive("dsp", DOUBLESPINNER, false);
			assertTrue(held > 2.0, "without za11y a held button keeps stepping: " + held);
		}
		assertStopsChanging("dsp");

		assertDetachWhileHeldStops("dsp", DOUBLESPINNER);
	}

	@Test
	public void testTimebox() {
		connect();
		assertIcons("tb", TIMEBOX);
		caretToHours("tb");
		clickButton("tb", TIMEBOX, true);
		assertEquals("11:20:30", valueOf("tb"));
		clickButton("tb", TIMEBOX, false);
		assertEquals("10:20:30", valueOf("tb"));

		caretToHours("tb");
		press(Keys.ARROW_UP);
		assertEquals("11:20:30", valueOf("tb"));
		press(Keys.ARROW_DOWN);
		assertEquals("10:20:30", valueOf("tb"));

		caretToHours("tb");
		pressAndHoldUp("tb", TIMEBOX, HOLD);
		if (za11y()) {
			assertEquals("10:20:30", valueOf("tb"), "with za11y a held button does not step");
			release();
			assertEquals("11:20:30", valueOf("tb"), "with za11y the release steps once");
		} else {
			int hours = Integer.parseInt(valueOf("tb").substring(0, 2));
			assertActive("tb", TIMEBOX, true);
			release();
			assertActive("tb", TIMEBOX, false);
			assertTrue(hours > 11, "without za11y a held button keeps stepping: " + hours);
		}
		assertStopsChanging("tb");

		caretToHours("tb");
		assertDetachWhileHeldStops("tb", TIMEBOX);
	}

	@Test
	public void testReleaseOutside() {
		connect();
		assumeFalse(za11y(), "with za11y a held button does not repeat");
		assertReleaseOutsideStops("sp", SPINNER);
		assertReleaseOutsideStops("dsp", DOUBLESPINNER);
		caretToHours("tb");
		assertReleaseOutsideStops("tb", TIMEBOX);
	}

	@Test
	public void testEmptySpinnersWithMinAboveZero() {
		connect();
		clickButton("spMin", SPINNER, true);
		assertEquals("3", valueOf("spMin"), "an empty spinner starts at its min");
		clickButton("dspMin", DOUBLESPINNER, true);
		assertEquals("3.0", valueOf("dspMin"), "an empty doublespinner steps up from its min");
	}

	@Test
	public void testDisabled() {
		connect();
		keyDownOnInput("sp", true);
		assertEquals("6", valueOf("sp"), "a dispatched Up steps an enabled spinner");

		for (String[] w : new String[][] {{"spDis", SPINNER, "5"}, {"dspDis", DOUBLESPINNER, "1.5"}, {"tbDis", TIMEBOX, "10:20:30"}}) {
			clickButton(w[0], w[1], true);
			clickButton(w[0], w[1], false);
			keyDownOnInput(w[0], true);
			keyDownOnInput(w[0], false);
			assertEquals(w[2], valueOf(w[0]), w[0] + " must ignore its buttons and the Up and Down keys");
		}
	}

	@Test
	public void testReadonly() {
		connect();
		for (String[] w : new String[][] {{"spRo", "5"}, {"dspRo", "1.5"}, {"tbRo", "10:20:30"}}) {
			focus(w[0]);
			press("7");
			press(Keys.ARROW_UP);
			press(Keys.ARROW_DOWN);
			assertEquals(w[1], valueOf(w[0]), w[0] + " must ignore typing and the Up and Down keys");
		}

		clickButton("spRo", SPINNER, true);
		assertEquals("6", valueOf("spRo"), "the buttons still step a read-only spinner");
		clickButton("dspRo", DOUBLESPINNER, true);
		assertEquals("2.0", valueOf("dspRo"), "the buttons still step a read-only doublespinner");
		caretToHours("tbRo");
		clickButton("tbRo", TIMEBOX, true);
		assertEquals("11:20:30", valueOf("tbRo"), "the buttons still step a read-only timebox");
	}
}
