/* F110_ZK_6464_G4_PickerSheetTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 16:57:45 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class F110_ZK_6464_G4_PickerSheetTest extends TabletWebDriverTestCase {
	private static final String PAGE = "/test2/F110-ZK-6464-G4-PickerSheet.zul";

	private void open() {
		connect(PAGE);
		waitResponse();
		assertEquals("true", getEval("'' + (zk.android && zk.tabletUIEnabled)"), "Android tablet UI must be on");
	}

	private static String wgt(String id) {
		return "zk.Widget.$('$" + id + "')";
	}

	private String wheels(String owner) {
		return getEval("['hr', 'mi', 'ss', 'aa'].filter(function (v) {"
				+ " return !!document.getElementById(" + owner + ".uuid + '-' + v); }).join()");
	}

	private void dragWheel(String owner, String wheel, int items) {
		String listId = getEval(owner + ".uuid") + "-" + wheel;
		int step = Integer.parseInt(getEval(
				"String(Math.round(document.getElementById('" + listId + "').offsetHeight / 3))"));
		getActions().setActivePointer(PointerInput.Kind.TOUCH, "finger")
				.moveToElement(toElement(jq("#" + listId)))
				.clickAndHold()
				.moveByOffset(0, step * items)
				// iScroll adds momentum to a release within 300ms of the last move
				.pause(Duration.ofMillis(500))
				.release()
				.perform();
		new WebDriverWait(driver, Duration.ofSeconds(2))
				.until(d -> "false".equals(getEval("String(!!" + owner + "._pickers." + wheel + ".animating)")));
	}

	private void turnTimeWheels(String id, String zclass, String owner, String wheelZclass, String wheels, String wheelStyle, String expected) {
		open();
		click(jq("$" + id + " .z-" + zclass + "-button"));
		waitResponse(true);
		assertEquals(wheels, wheels(owner), id + " wheels");
		assertEquals("z-timebox-wheel-list z-timebox-wheel-time z-timebox-wheel-line",
				getEval("(function () { var l = document.getElementById(" + owner + ".uuid + '-hr'), t = l.parentNode;"
						+ " return [l.className, t.className, t.firstElementChild.className].join(' '); }())"),
				id + " time wheel classes");
		assertEquals(wheelStyle, getEval("'' + document.getElementById(" + owner + ".uuid + '-hr')"
				+ ".parentNode.getAttribute('style')"), id + " time wheel style");
		dragWheel(owner, "hr", 2);
		dragWheel(owner, "mi", 2);
		click(jq(".z-" + zclass + "-popup:visible .z-" + wheelZclass + "-wheel-left"));
		waitResponse(true);
		assertEquals(expected, jq("$" + id + " input").val());
		assertNoJSError();
	}

	@Test
	public void dateboxTimeWheels() {
		turnTimeWheels("db", "datebox", wgt("db") + "._tm", "calendar", "hr,mi,aa", "null", "2024/12/25 08:28 AM");
	}

	@Test
	public void timeboxHHmm() {
		turnTimeWheels("tb1", "timebox", wgt("tb1"), "timebox", "hr,mi", "width: 100%;", "08:28");
	}

	@Test
	public void timeboxHhmmssA() {
		turnTimeWheels("tb2", "timebox", wgt("tb2"), "timebox", "hr,mi,ss,aa", "width: 100%;", "08:28:00 AM");
	}

	@Test
	public void timeboxHHmmA() {
		turnTimeWheels("tb3", "timebox", wgt("tb3"), "timebox", "hr,mi", "width: 100%;", "08:28 AM");
	}

	private void assertWheels(String id, String expected) {
		open();
		click(jq("$" + id + " .z-datebox-button"));
		waitResponse(true);
		assertEquals("true", getEval("'' + " + wgt(id) + ".isOpen()"), id + " must be open");
		assertEquals(expected, wheels(wgt(id) + "._tm"), id + " wheels");
		assertNoJSError();
	}

	@Test
	public void dateboxHourOnlyWheel() {
		assertWheels("db2", "hr");
	}

	@Test
	public void dateboxWithoutTimeHasNoWheel() {
		assertWheels("db3", "");
	}

	private void assertOverriddenTimeWheel(String file, String id, String zclass, String owner, String expected) {
		open();
		String fn = "zkmax.touch." + file + ".getTimeWheel";
		assertEquals("function", getEval("typeof ((zkmax.touch || {})." + file + " || {}).getTimeWheel"), fn);
		eval("(function () { var o = " + fn + "; window.zk6464Calls = 0; " + fn
				+ " = function (wgt) { window.zk6464Calls++; var w = o(wgt); delete w.mi; return w; }; }())");
		eval(wgt(id) + ".rerender()");
		waitResponse();
		click(jq("$" + id + " .z-" + zclass + "-button"));
		waitResponse(true);
		assertNotEquals("0", getEval("String(window.zk6464Calls)"), fn + " calls");
		assertEquals(expected, wheels(owner), id + " wheels");
		assertNoAnyError();
	}

	@Test
	public void overriddenDateboxTimeWheelRuns() {
		assertOverriddenTimeWheel("datebox_touch_", "db", "datebox", wgt("db") + "._tm", "hr,aa");
	}

	@Test
	public void overriddenTimeboxTimeWheelRuns() {
		assertOverriddenTimeWheel("timebox_touch_", "tb1", "timebox", wgt("tb1"), "hr");
	}

	@Test
	public void comboboxPicksSecondItem() {
		open();
		click(jq("$cb .z-combobox-button"));
		waitResponse(true);
		assertEquals("true", jq("$cbOpen").text(), "the button must fire onOpen");
		click(jq("$cbi2"));
		waitResponse(true);
		assertEquals("Two", jq("$cb input").val());
		assertEquals("Two", jq("$cbOut").text());
		assertNoJSError();
	}

	@Test
	public void timepickerPicksSecondItem() {
		open();
		click(jq("$tp .z-timepicker-button"));
		waitResponse(true);
		String second = getEval("jq('.z-timepicker-popup .z-timepicker-option').eq(1).text()");
		assertEquals("01:00", second);
		click(jq(".z-timepicker-popup .z-timepicker-option:eq(1)"));
		waitResponse(true);
		assertEquals(second, jq("$tp input").val());
		assertEquals(second, jq("$tpOut").text());
		assertNoJSError();
	}

	// opens with the saved viewport height `above` px over the current one; window.zk6464Shown gets the ms until the sheet shows
	private void openAbove(String id, String heightOwner, int above, String openCall) {
		open();
		eval("(function () { var id = " + wgt(id) + ".uuid + '-pp', t0 = Date.now();"
				+ " window.zk6464Shown = -1;"
				+ " var timer = setInterval(function () { var pp = document.getElementById(id);"
				+ "  if (pp && getComputedStyle(pp).display != 'none') { window.zk6464Shown = Date.now() - t0; clearInterval(timer); } }, 10);"
				+ " " + heightOwner + "._innerHeight = jq.innerHeight() + " + above + "; " + wgt(id) + openCall + "; }())");
	}

	private long shownAfter(String id, String heightOwner, String openCall) {
		openAbove(id, heightOwner, 10, openCall);
		new WebDriverWait(driver, Duration.ofSeconds(5))
				.until(d -> !"-1".equals(getEval("String(window.zk6464Shown)")));
		long shown = Long.parseLong(getEval("String(window.zk6464Shown)"));
		System.out.println(id + " shown after " + shown + "ms");
		return shown;
	}

	private void assertClosingStopsTheWait(String id, String heightOwner, int above) {
		openAbove(id, heightOwner, above, ".setOpen(true); " + wgt(id) + ".setOpen(false)");
		sleep(2500);
		assertEquals("-1", getEval("String(window.zk6464Shown)"), id + " closed while waiting must not show its sheet");
		assertNoJSError();
	}

	@Test
	public void closingWhileWaitingKeepsSheetHidden() {
		assertClosingStopsTheWait("db", wgt("db") + "._pop", 30);
		assertClosingStopsTheWait("tb1", wgt("tb1"), 10);
		assertClosingStopsTheWait("cb", wgt("cb"), 10);
	}

	private void assertWaitsForKeyboard(String id, String openCall) {
		long shown = shownAfter(id, wgt(id), openCall);
		assertTrue(shown >= 1900 && shown < 3000, id + " must stay hidden until the 2s cap, shown after " + shown + "ms");
	}

	// the display is read in the eval that opens, so a sheet placed without the first delay is already shown
	private void assertShowsAfterFirstDelay(String id) {
		open();
		String display = "getComputedStyle(document.getElementById(" + wgt(id) + ".uuid + '-pp')).display";
		assertEquals("none", getEval("(function () { " + wgt(id) + ".setOpen(true); return " + display + "; }())"),
				id + " must not show its sheet in setOpen()");
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> !"none".equals(getEval(display)));
		assertNoJSError();
	}

	@Test
	public void dateboxShowsAfterFirstDelay() {
		assertShowsAfterFirstDelay("db");
	}

	@Test
	public void timeboxShowsAfterFirstDelay() {
		assertShowsAfterFirstDelay("tb1");
	}

	@Test
	public void comboboxShowsAfterFirstDelay() {
		assertShowsAfterFirstDelay("cb");
	}

	@Test
	public void dateboxShowsAtOnce() {
		long shown = shownAfter("db", wgt("db") + "._pop", ".setOpen(true)");
		assertTrue(shown < 1000, "db (20px threshold) must show at once, shown after " + shown + "ms");
	}

	@Test
	public void timeboxWaitsForKeyboard() {
		assertWaitsForKeyboard("tb1", ".setOpen(true)");
	}

	@Test
	public void comboboxWaitsForKeyboard() {
		assertWaitsForKeyboard("cb", ".setOpen(true)");
	}

	@Test
	public void timepickerShowsWithoutDelay() {
		open();
		assertTrue(!"none".equals(getEval("(function () { var w = " + wgt("tp") + "; w.open();"
				+ " return getComputedStyle(w.$n('pp')).display; }())")), "tp must show its sheet in open()");
		waitResponse(true);
		assertNoJSError();
	}

	@Test
	public void timepickerWaitsForKeyboard() {
		assertWaitsForKeyboard("tp", ".open()");
	}
}
