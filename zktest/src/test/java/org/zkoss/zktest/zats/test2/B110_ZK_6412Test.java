/* B110_ZK_6412Test.java

		Purpose:

		Description:

		History:
				Tue Dec 15 13:18:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6412Test extends WebDriverTestCase {
	private static final double TOLERANCE = 0.005;
	private static final String MOLD = ".z-checkbox-mold";

	@Test
	public void disabledToggleDimsItsLabel() {
		connect();
		double dimmed = labelOpacity("defaultOff");
		assertTrue(dimmed < 1, "a disabled checkbox's label is dimmed");
		assertAll(
				() -> assertEquals(dimmed, labelOpacity("switchOff"), TOLERANCE, "switch label"),
				() -> assertEquals(dimmed, labelOpacity("toggleOff"), TOLERANCE, "disabled toggle label"),
				() -> assertEquals(dimmed, labelOpacity("toggleOn"), TOLERANCE, "disabled checked toggle label"),
				() -> assertEquals(1, labelOpacity("toggleEnabled"), TOLERANCE, "enabled toggle label"));
	}

	@Test
	public void disabledTristateLooksLikeTheDisabledCheckbox() {
		connect();
		double dimmed = labelOpacity("defaultOff");
		assertAll(
				() -> assertEquals(dimmed, labelOpacity("tristateOff"), TOLERANCE, "tristate label"),
				() -> assertEquals(dimmed, labelOpacity("tristateOn"), TOLERANCE, "checked tristate label"),
				() -> assertEquals(dimmed, labelOpacity("tristateIndeterminate"), TOLERANCE, "indeterminate tristate label"),
				() -> assertEquals(1, labelOpacity("tristateEnabled"), TOLERANCE, "enabled tristate label"),
				() -> assertEquals(opacity("defaultOff", MOLD), opacity("tristateOff", MOLD), TOLERANCE, "tristate box"),
				() -> assertEquals(opacity("defaultOn", MOLD), opacity("tristateOn", MOLD), TOLERANCE, "checked tristate box"),
				() -> assertEquals(markColor("defaultOn"), markColor("tristateOn"), "checked tristate mark"),
				() -> assertEquals(markColor("defaultIndeterminate"), markColor("tristateIndeterminate"), "indeterminate tristate mark"));

		getActions().moveToElement(toElement(jq("$tristateOff").find(MOLD))).pause(Duration.ofMillis(500)).perform();
		assertEquals("true", getEval(mold("tristateOff") + ".matches(':hover')"), "the pointer is on the box");
		assertEquals("0", getEval("getComputedStyle(" + mold("tristateOff") + ", '::before').opacity"),
				"a disabled tristate should show no hover ring");
	}

	private double labelOpacity(String id) {
		return opacity(id, ".z-checkbox-content");
	}

	// the part's opacity times every ancestor's: what the eye sees
	private double opacity(String id, String part) {
		return Double.parseDouble(getEval("(function(){var o=1;"
				+ "for(var n=zk.Widget.$('$" + id + "').$n().querySelector('" + part + "');n;n=n.parentElement)"
				+ "o*=parseFloat(getComputedStyle(n).opacity);return o;})()"));
	}

	private String markColor(String id) {
		return getEval("getComputedStyle(" + mold(id) + ", '::after').backgroundColor");
	}

	private String mold(String id) {
		return "zk.Widget.$('$" + id + "').$n().querySelector('" + MOLD + "')";
	}
}
