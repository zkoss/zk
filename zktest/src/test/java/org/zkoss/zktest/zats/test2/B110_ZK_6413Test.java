/* B110_ZK_6413Test.java

		Purpose:

		Description:

		History:
				Tue Dec 15 13:18:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6413Test extends WebDriverTestCase {
	@Test
	public void disabledChipDimsCloseIconOnce() {
		connect();
		double chip = Double.parseDouble(getEval("getComputedStyle(zk.Widget.$('$disabled').$n()).opacity"));
		assertTrue(chip < 1, "a disabled chip is dimmed");
		assertEquals(closeOpacity("enabled") * chip, closeOpacity("disabled"), 0.005);
	}

	// the close button's opacity times every ancestor's: what the eye sees
	private double closeOpacity(String id) {
		return Double.parseDouble(getEval("(function(){var o=1;"
				+ "for(var n=zk.Widget.$('$" + id + "').$n().querySelector('.z-chip-close');n;n=n.parentElement)"
				+ "o*=parseFloat(getComputedStyle(n).opacity);return o;})()"));
	}
}
