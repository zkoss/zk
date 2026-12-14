/* B110_ZK_6408Test.java

		Purpose:
				
		Description:
				
		History:
				Mon Dec 14 14:53:11 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6408Test extends WebDriverTestCase {
	@Test
	public void uncheckedToggleBorderReachesNonTextContrast() {
		Assumptions.assumeFalse("iceblue".equals(System.getProperty("zktest.theme")),
				"this asserts Marble's toggle border");
		connect();
		assertEquals("false", getEval("String(zk.Widget.$(jq('$tg')).isChecked())"), "precondition: unchecked");
		// The colors are oklch() in Marble, so a canvas converts them; the border composites over the first opaque ancestor.
		double ratio = Double.parseDouble(getEval("(function () {"
				+ " var c = document.createElement('canvas').getContext('2d'), mold = jq('$tg').find('.z-checkbox-mold')[0], bg = '#fff';"
				+ " function paint(colors) { c.clearRect(0, 0, 1, 1);"
				+ "  colors.forEach(function (color) { c.fillStyle = color; c.fillRect(0, 0, 1, 1); });"
				+ "  return c.getImageData(0, 0, 1, 1).data; }"
				+ " function lum(d) { var l = function (v) { v /= 255; return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); };"
				+ "  return 0.2126 * l(d[0]) + 0.7152 * l(d[1]) + 0.0722 * l(d[2]); }"
				+ " for (var e = mold.parentElement; e; e = e.parentElement) {"
				+ "  var b = getComputedStyle(e).backgroundColor;"
				+ "  if (paint([b])[3] === 255) { bg = b; break; } }"
				+ " var border = lum(paint([bg, getComputedStyle(mold).borderTopColor])), page = lum(paint([bg]));"
				+ " return String((Math.max(border, page) + 0.05) / (Math.min(border, page) + 0.05)); })()"));
		assertTrue(ratio >= 3, "border contrast " + ratio + ":1 is below 3:1");
	}
}
