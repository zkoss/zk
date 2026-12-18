/* B110_ZK_6414Test.java

		Purpose:

		Description:

		History:
				Tue Dec 15 13:18:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6414Test extends WebDriverTestCase {
	@Test
	public void disabledToolbarBorderTakesDisabledColor() {
		connect();
		String disabledBorder = border("disabled");
		assertEquals(getEval("getComputedStyle(zk.Widget.$('$disabled').$n().querySelector('.z-combobutton-button'))"
				+ ".borderLeftColor"), disabledBorder, "the outer border has the divider's disabled colour");
		assertNotEquals(border("enabled"), disabledBorder, "the disabled border differs from the enabled one");
	}

	private String border(String id) {
		return getEval("getComputedStyle(zk.Widget.$('$" + id + "').$n()).borderTopColor");
	}
}
