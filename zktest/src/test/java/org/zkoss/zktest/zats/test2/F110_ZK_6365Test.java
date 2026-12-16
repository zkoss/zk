/* F110_ZK_6365Test.java

		Purpose:

		Description:

		History:
				Wed Dec 16 12:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6365Test extends WebDriverTestCase {
	static final double TOLERANCE = 0.5;

	// The ring centre is measured as the spec's test matrix says: mold border box + border + the ring's own left/top.
	private static final String MEASURE = "var w = jq('$' + arguments[0])[0], m = w.querySelector('.z-checkbox-mold'),"
			+ " cs = getComputedStyle(m), r = getComputedStyle(m, '::before'), a = getComputedStyle(m, '::after'),"
			+ " ics = getComputedStyle(w.querySelector('input')), b = m.getBoundingClientRect(), wb = w.getBoundingClientRect(),"
			+ " bl = parseFloat(cs.borderLeftWidth), bt = parseFloat(cs.borderTopWidth),"
			+ " d = parseFloat(r.width), dh = parseFloat(r.height),"
			+ " cx = b.left + bl + parseFloat(r.left) + d / 2, cy = b.top + bt + parseFloat(r.top) + dh / 2;"
			+ " return {moldW: b.width, moldH: b.height, borderL: bl, borderT: bt,"
			+ " marginL: parseFloat(cs.marginLeft), marginR: parseFloat(cs.marginRight), marginT: parseFloat(cs.marginTop),"
			+ " ringW: d, ringLeft: parseFloat(r.left), ringTop: parseFloat(r.top),"
			+ " dx: cx - (b.left + b.width / 2), dy: cy - (b.top + b.height / 2),"
			+ " ringTopEdge: cy - dh / 2, ringBottomEdge: cy + dh / 2, wrapTop: wb.top, wrapBottom: wb.bottom, wrapH: wb.height,"
			+ " afterDisplay: a.display, afterW: parseFloat(a.width), afterH: parseFloat(a.height),"
			+ " inputW: parseFloat(ics.width), inputH: parseFloat(ics.height),"
			+ " bg: cs.backgroundColor, opacity: cs.opacity};";

	static Map<?, ?> measure(WebDriver driver, String id) {
		return (Map<?, ?>) ((JavascriptExecutor) driver).executeScript(MEASURE, id);
	}

	static double num(Map<?, ?> m, String key) {
		return ((Number) m.get(key)).doubleValue();
	}

	static void assertPx(double expected, Map<?, ?> m, String key, String message) {
		double actual = num(m, key);
		assertTrue(Math.abs(expected - actual) <= TOLERANCE,
				message + ": " + key + " expected " + expected + " but was " + actual);
	}

	static void assertConcentric(Map<?, ?> m, String message) {
		assertPx(0, m, "dx", message + " ring centre x");
		assertPx(0, m, "dy", message + " ring centre y");
	}

	static void setRoot(WebDriver driver, String size, String border) {
		((JavascriptExecutor) driver).executeScript("var s = document.documentElement.style;"
				+ " s.setProperty('--zk-checkbox-size', arguments[0]); s.setProperty('--zk-checkbox-border-width', arguments[1]);",
				size, border);
	}

	static void clearRoot(WebDriver driver) {
		((JavascriptExecutor) driver).executeScript("var s = document.documentElement.style;"
				+ " s.removeProperty('--zk-checkbox-size'); s.removeProperty('--zk-checkbox-border-width');");
	}

	@BeforeEach
	public void marbleOnly() {
		Assumptions.assumeFalse("iceblue".equals(System.getProperty("zktest.theme")),
				"this asserts Marble's checkbox geometry");
	}

	@Test
	public void testDefault() {
		connect();
		Map<?, ?> cb = measure(driver, "cb");
		assertPx(18, cb, "moldW", "cb");
		assertPx(18, cb, "moldH", "cb");
		assertPx(2, cb, "borderL", "cb");
		assertPx(11, cb, "marginL", "cb");
		assertPx(11, cb, "marginR", "cb");
		assertPx(36, cb, "ringW", "cb");
		assertPx(-11, cb, "ringLeft", "cb");
		assertPx(-11, cb, "ringTop", "cb");
		assertPx(18, cb, "inputW", "cb");
		assertPx(18, cb, "inputH", "cb");
		Map<?, ?> cbOn = measure(driver, "cbOn");
		assertPx(14, cbOn, "afterW", "cbOn");
		assertPx(14, cbOn, "afterH", "cbOn");
		Map<?, ?> ccb = measure(driver, "ccb");
		assertPx(32, ccb, "ringW", "compact ccb");
		assertPx(-9, ccb, "ringTop", "compact ccb");
	}

	@Test
	public void testRootOverride() {
		connect();
		// {size, border, ring inset, glyph}
		double[][] cases = {{24, 2, -8, 20}, {16, 2, -12, 12}, {16, 1, -11, 14}};
		for (double[] c : cases) {
			String label = (int) c[0] + "/" + (int) c[1];
			setRoot(driver, (int) c[0] + "px", (int) c[1] + "px");
			Map<?, ?> cb = measure(driver, "cb");
			assertPx(c[0], cb, "moldW", label);
			assertPx(c[0], cb, "moldH", label);
			assertPx(c[1], cb, "borderL", label);
			assertPx(11, cb, "marginL", label);
			assertPx(11, cb, "marginR", label);
			assertPx(36, cb, "ringW", label);
			assertPx(c[2], cb, "ringLeft", label);
			assertConcentric(cb, label);
			assertPx(c[0], cb, "inputW", label);
			assertPx(c[0], cb, "inputH", label);
			Map<?, ?> cbOn = measure(driver, "cbOn");
			assertPx(c[3], cbOn, "afterW", label + " cbOn");
			assertPx(c[3], cbOn, "afterH", label + " cbOn");
			clearRoot(driver);
		}
	}

	@Test
	public void testRegionOverride() {
		connect();
		Map<?, ?> rcb = measure(driver, "rcb");
		assertPx(24, rcb, "moldW", "rcb");
		assertPx(24, rcb, "moldH", "rcb");
		assertPx(36, rcb, "ringW", "rcb");
		assertConcentric(rcb, "rcb");
		Map<?, ?> cb = measure(driver, "cb");
		assertPx(18, cb, "moldW", "cb outside the region");
		assertPx(18, cb, "moldH", "cb outside the region");
		assertPx(36, cb, "ringW", "cb outside the region");
	}

	@Test
	public void testStates() {
		connect();
		for (String id : new String[] {"rcbOn", "rcbInd", "rcbTriOn", "rcbTriInd", "rcbDisOn"}) {
			Map<?, ?> m = measure(driver, id);
			assertPx(24, m, "moldW", id);
			assertPx(24, m, "moldH", id);
			assertPx(2, m, "borderT", id);
			assertEquals("block", m.get("afterDisplay"), id + " glyph");
			assertPx(20, m, "afterW", id);
			assertPx(20, m, "afterH", id);
		}
		assertEquals(measure(driver, "cbOn").get("bg"), measure(driver, "rcbOn").get("bg"), "checked fill");
		Map<?, ?> disOn = measure(driver, "cbDisOn");
		Map<?, ?> rDisOn = measure(driver, "rcbDisOn");
		assertEquals(disOn.get("opacity"), rDisOn.get("opacity"), "disabled opacity");
		assertEquals(disOn.get("bg"), rDisOn.get("bg"), "disabled fill");
	}

	@Test
	public void testOtherMolds() {
		connect();
		Map<?, ?> sw = measure(driver, "sw");
		Map<?, ?> tg = measure(driver, "tg");
		setRoot(driver, "24px", "1px");
		Map<?, ?> sw2 = measure(driver, "sw");
		Map<?, ?> tg2 = measure(driver, "tg");
		for (String key : new String[] {"moldW", "moldH", "borderL"}) {
			assertEquals(num(sw, key), num(sw2, key), "switch " + key);
			assertEquals(num(tg, key), num(tg2, key), "toggle " + key);
		}
		assertEquals(num(sw, "ringW"), num(sw2, "ringW"), "switch ring");
		assertPx(52, sw2, "moldW", "switch");
		assertPx(32, sw2, "moldH", "switch");
		assertPx(2, sw2, "borderL", "switch");
		assertPx(32, tg2, "moldW", "toggle");
		assertPx(32, tg2, "moldH", "toggle");
		clearRoot(driver);
	}

	// Hit-tests the mold's centre line, so it reads the used position: in RTL an over-constrained box ignores `left`,
	// and getComputedStyle reports the specified left/right of ::before. The hit run spans the mold and its ring.
	static double[] hitExtent(WebDriver driver, String id) {
		List<?> r = (List<?>) ((JavascriptExecutor) driver).executeScript(
				"var w = jq('$' + arguments[0])[0], m = w.querySelector('.z-checkbox-mold'), b = m.getBoundingClientRect(),"
				+ " y = b.top + b.height / 2, lo = null, hi = null;"
				+ " for (var x = b.left - 40; x <= b.right + 40; x += 0.5) {"
				+ " if (document.elementFromPoint(x, y) === m) { if (lo === null) lo = x; hi = x; } }"
				+ " return [lo - b.left, hi - b.left];", id);
		return new double[] {((Number) r.get(0)).doubleValue(), ((Number) r.get(1)).doubleValue()};
	}

	// Hit-tests one pseudo-element alone: the mold and the other pseudo are hidden, and the pointer-events:none thumb is
	// made hittable. A visible pseudo of a hidden element still hit-tests as that element.
	static double[] pseudoExtent(WebDriver driver, String id, String pseudo) {
		List<?> r = (List<?>) ((JavascriptExecutor) driver).executeScript(
				"var w = jq('$' + arguments[0])[0], m = w.querySelector('.z-checkbox-mold'), st = document.createElement('style');"
				+ " st.textContent = '#' + w.id + ' > .z-checkbox-mold { visibility: hidden }'"
				+ " + ' #' + w.id + ' > .z-checkbox-mold' + arguments[1] + ' { visibility: visible; pointer-events: auto }';"
				+ " document.head.appendChild(st);"
				+ " var b = m.getBoundingClientRect(), y = b.top + b.height / 2, lo = null, hi = null;"
				+ " for (var x = b.left - 40; x <= b.right + 40; x += 0.5) {"
				+ " if (document.elementFromPoint(x, y) === m) { if (lo === null) lo = x; hi = x; } }"
				+ " st.remove(); return [lo - b.left, hi - b.left];", id, pseudo);
		return new double[] {((Number) r.get(0)).doubleValue(), ((Number) r.get(1)).doubleValue()};
	}

	@Test
	public void testSwitchRtl() {
		connect();
		double[] stock = hitExtent(driver, "swRtl");
		setRoot(driver, "24px", "1px");
		double[] overridden = hitExtent(driver, "swRtl");
		clearRoot(driver);
		assertEquals(stock[0], overridden[0], TOLERANCE, "rtl switch ring left edge");
		assertEquals(stock[1], overridden[1], TOLERANCE, "rtl switch ring right edge");
		// In RTL the thumb is placed by its inherited `right`; the ring keeps the inset it had before ZK-6365, so it covers
		// the thumb in both states and, off, sits within 1px of the thumb centre (40px ring, 36px-based inset).
		for (String id : new String[] {"swRtl", "swRtlOn"}) {
			double[] ring = pseudoExtent(driver, id, "::before");
			double[] thumb = pseudoExtent(driver, id, "::after");
			String extents = id + " ring " + ring[0] + ".." + ring[1] + ", thumb " + thumb[0] + ".." + thumb[1];
			assertTrue(ring[0] <= thumb[0] && thumb[1] <= ring[1], "rtl switch ring covers the thumb: " + extents);
			if ("swRtl".equals(id))
				assertEquals((thumb[0] + thumb[1]) / 2, (ring[0] + ring[1]) / 2, 1 + TOLERANCE,
						"rtl switch ring centred on the thumb: " + extents);
		}
	}

	@Test
	public void testCompact() {
		connect();
		setRoot(driver, "16px", "2px");
		Map<?, ?> ccb = measure(driver, "ccb");
		assertPx(16, ccb, "moldW", "compact ccb at :root 16/2");
		assertPx(16, ccb, "moldH", "compact ccb at :root 16/2");
		assertPx(32, ccb, "ringW", "compact ccb at :root 16/2");
		clearRoot(driver);
		Map<?, ?> big = measure(driver, "ccbBig");
		assertPx(24, big, "moldW", "ccbBig");
		assertPx(32, big, "ringW", "ccbBig");
		assertConcentric(big, "ccbBig");
		assertTrue(num(big, "ringTopEdge") >= num(big, "wrapTop") - TOLERANCE
				&& num(big, "ringBottomEdge") <= num(big, "wrapBottom") + TOLERANCE, "ccbBig ring inside its wrapper: " + big);
		Map<?, ?> grid = measure(driver, "gridCb");
		assertTrue(num(grid, "ringTopEdge") >= num(grid, "wrapTop") - TOLERANCE
				&& num(grid, "ringBottomEdge") <= num(grid, "wrapBottom") + TOLERANCE, "gridCb ring inside its wrapper: " + grid);
	}
}
