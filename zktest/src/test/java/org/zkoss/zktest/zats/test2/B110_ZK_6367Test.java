/* B110_ZK_6367Test.java

		Purpose:

		Description:

		History:
				Tue Dec 08 11:13:23 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6367Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		waitResponse();

		assertEquals("8px", pagingPaddingTop("comfortable"));
		assertEquals("8px", pagingPaddingBottom("comfortable"));
		assertEquals(49, pagingHeight("comfortable"), 0.5);

		assertEquals("4px", pagingPaddingTop("compact"));
		assertEquals("4px", pagingPaddingBottom("compact"));
		assertEquals(37, pagingHeight("compact"), 0.5);

		assertEquals("8px", pagingPaddingTop("nested"));
		assertEquals("8px", pagingPaddingBottom("nested"));
		assertEquals(49, pagingHeight("nested"), 0.5);
	}

	@Test
	public void testFocusRingNotClipped() {
		connect();
		waitResponse();

		assertFocusRingInsideHost("comfortable");
		assertFocusRingInsideHost("compact");
		assertFocusRingInsideHost("compactTop");
	}

	private void assertFocusRingInsideHost(String host) {
		// A real Tab: :focus-visible does not match a programmatic focus.
		click(jq("$" + host + " .z-paging-input"));
		sendKeys(jq("$" + host + " .z-paging-input"), Keys.TAB);
		String button = "jq('$" + host + " .z-paging-next')[0]";
		assertEquals("true", getEval(button + ".matches(':focus-visible')"));

		String[] ring = getEval("(function (b) {var s = getComputedStyle(b),"
				+ " d = parseFloat(s.outlineWidth) + parseFloat(s.outlineOffset), r = b.getBoundingClientRect();"
				+ " return [r.top - d, r.right + d, r.bottom + d, r.left - d].join(',');})(" + button + ")").split(",");
		String[] clip = getEval("(function (h) {var r = h.getBoundingClientRect(),"
				+ " t = r.top + h.clientTop, l = r.left + h.clientLeft;"
				+ " return [t, l + h.clientWidth, t + h.clientHeight, l].join(',');})(jq('$" + host + "')[0])").split(",");
		String measured = host + ": ring top/right/bottom/left " + String.join(" / ", ring)
				+ " vs host padding box " + String.join(" / ", clip);
		assertTrue(Double.parseDouble(ring[0]) >= Double.parseDouble(clip[0]) - 0.5, measured);
		assertTrue(Double.parseDouble(ring[1]) <= Double.parseDouble(clip[1]) + 0.5, measured);
		assertTrue(Double.parseDouble(ring[2]) <= Double.parseDouble(clip[2]) + 0.5, measured);
		assertTrue(Double.parseDouble(ring[3]) >= Double.parseDouble(clip[3]) - 0.5, measured);
	}

	private String pagingPaddingTop(String grid) {
		return getEval("getComputedStyle(" + paging(grid) + ").paddingTop");
	}

	private String pagingPaddingBottom(String grid) {
		return getEval("getComputedStyle(" + paging(grid) + ").paddingBottom");
	}

	private double pagingHeight(String grid) {
		return Double.parseDouble(getEval(paging(grid) + ".getBoundingClientRect().height"));
	}

	private static String paging(String grid) {
		return "jq('$" + grid + " .z-paging')[0]";
	}
}
