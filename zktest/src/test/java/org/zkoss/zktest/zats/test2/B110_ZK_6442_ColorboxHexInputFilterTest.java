/* B110_ZK_6442_ColorboxHexInputFilterTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_ColorboxHexInputFilterTest extends WebDriverTestCase {
	@Test
	public void paletteDropsEveryInvalidCharacterOfAPastedText() {
		connect();
		waitResponse();
		click(jq("@colorbox"));
		waitResponse(true);
		assertTrue(jq(".z-colorbox-popup .z-colorpalette-input").isVisible());
		assertEquals("FF00", paste("_palette"));
	}

	@Test
	public void pickerDropsEveryInvalidCharacterOfAPastedText() {
		connect();
		waitResponse();
		click(jq("@colorbox"));
		waitResponse(true);
		click(jq(".z-colorbox-pickericon"));
		waitResponse(true);
		assertTrue(jq(".z-colorbox-popup .z-colorpicker").isVisible());
		assertEquals("FF00", paste("_picker"));
	}

	// a paste changes the whole value and fires one input event
	private String paste(String child) {
		return getEval("(function () { var inp = zk.Widget.$('$cb')." + child + ".$n('hex-inp');"
				+ " inp.value = 'zzFF00';"
				+ " inp.dispatchEvent(new Event('input', {bubbles: true}));"
				+ " return inp.value; })()");
	}
}
