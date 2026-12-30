/* B110_ZK_6461Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 11:33:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6461Test extends WebDriverTestCase {
	@Test
	public void placeholderKeepsTheSpaceOfTheDeferredWidget() {
		connect();
		assertEquals("none", style("d", "transform"), "the div placeholder does not rotate");
		assertEquals(400, rect("d", "width"), 1, "the div placeholder keeps the width");
		assertEquals(120, rect("d", "height"), 1, "the div placeholder keeps the height");
		assertTrue(number("zk.Widget.$('$after').$n().getBoundingClientRect().top") >= rect("d", "bottom") - 1,
				"the label stays below the div placeholder");

		assertEquals("table-row", style("r1", "display"));
		assertEquals("table-row", style("r2", "display"));
		assertTrue(rect("r2", "top") >= rect("r1", "bottom") - 1, "each deferred row keeps its own line");

		assertEquals("table-cell", style("lc", "display"));
		assertEquals(number("document.querySelectorAll('.z-listheader')[1].getBoundingClientRect().left"),
				number("zk.Widget.$('$next').$n().getBoundingClientRect().left"), 1,
				"the cell after the deferred listcell stays under its header");

		assertEquals("24px", ring("width"));
		assertEquals("24px", ring("height"));
		assertEquals("z-loading-spin", ring("animationName"));
	}

	@Test
	public void sizedGridPlaceholderStaysInItsSpace() {
		connect();
		assertEquals("none", style("g", "transform"), "the grid placeholder does not rotate");
		assertEquals(640, rect("g", "width"), 1, "the grid placeholder keeps the width");
		assertEquals(300, rect("g", "height"), 1, "the grid placeholder keeps the height");
		assertTrue(number("zk.Widget.$('$above').$n().getBoundingClientRect().bottom") <= rect("g", "top") + 1,
				"the label stays above the grid placeholder");
		assertTrue(number("zk.Widget.$('$below').$n().getBoundingClientRect().top") >= rect("g", "bottom") - 1,
				"the label stays below the grid placeholder");
	}

	@Test
	public void horizontalTabPlaceholderCentresTheRing() {
		connect();
		for (String id : new String[] { "tabTop", "tabBottom" }) {
			double height = rect(id, "height");
			assertTrue(height > 24, "the " + id + " placeholder is taller than the ring");
			assertEquals((height - 24) / 2,
					number("parseFloat(getComputedStyle(" + element(id) + ", '::before').marginTop)"), 1,
					"the ring is vertically centred in the " + id + " placeholder");
		}
	}

	// a deferred widget is not bound, so $n() is null and only its uuid reaches the placeholder
	private String element(String id) {
		return "document.getElementById(zk.Widget.$('$" + id + "').uuid)";
	}

	private String style(String id, String property) {
		return getEval("getComputedStyle(" + element(id) + ")." + property);
	}

	private String ring(String property) {
		return getEval("getComputedStyle(" + element("d") + ", '::before')." + property);
	}

	private double rect(String id, String property) {
		return number(element(id) + ".getBoundingClientRect()." + property);
	}

	private double number(String script) {
		return Double.parseDouble(getEval(script));
	}
}
