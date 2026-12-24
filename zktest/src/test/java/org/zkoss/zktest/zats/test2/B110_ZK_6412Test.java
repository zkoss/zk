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

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6412Test extends WebDriverTestCase {
	private static final double TOLERANCE = 0.005;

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

	// the label's opacity times every ancestor's: what the eye sees
	private double labelOpacity(String id) {
		return Double.parseDouble(getEval("(function(){var o=1;"
				+ "for(var n=zk.Widget.$('$" + id + "').$n().querySelector('.z-checkbox-content');n;n=n.parentElement)"
				+ "o*=parseFloat(getComputedStyle(n).opacity);return o;})()"));
	}
}
