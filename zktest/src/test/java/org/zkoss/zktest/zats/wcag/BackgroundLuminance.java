/* BackgroundLuminance.java

		Purpose:

		Description:

		History:
				Sat Dec 19 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.wcag;

/**
 * The WCAG relative luminance of the first opaque background at or above an element.
 */
public final class BackgroundLuminance {
	private BackgroundLuminance() {
	}

	/**
	 * Returns a script for {@code getEval} that yields the luminance, or {@code "1"} when no ancestor is opaque.
	 *
	 * @param element a JavaScript expression evaluating to the element
	 */
	public static String script(String element) {
		return "(function () {"
				+ " var c = document.createElement('canvas').getContext('2d');"
				+ " for (var e = " + element + "; e; e = e.parentElement) {"
				+ "  c.clearRect(0, 0, 1, 1); c.fillStyle = getComputedStyle(e).backgroundColor; c.fillRect(0, 0, 1, 1);"
				+ "  var d = c.getImageData(0, 0, 1, 1).data;"
				+ "  if (d[3] < 255) continue;"
				+ "  var l = function (v) { v /= 255; return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); };"
				+ "  return String(0.2126 * l(d[0]) + 0.7152 * l(d[1]) + 0.0722 * l(d[2]));"
				+ " }"
				+ " return '1'; })()";
	}
}
