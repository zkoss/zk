/* B110_ZK_6364Test.java

		Purpose:

		Description:

		History:
				Tue Dec 8 11:13:19 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6364Test extends WebDriverTestCase {
	private static final String[] CASES = {"ctrl", "def", "lab", "sw", "tg", "rd", "grp", "grpV"};
	private static final String[] FLEX_CASES = {"fcb", "fsw", "ftg", "frd"};

	@Test
	public void test() {
		connect();
		List<String> failures = new ArrayList<>();
		for (String id : CASES) {
			double[] center = gaps(id + "C");
			if (Math.abs(center[0] - center[1]) > 2)
				failures.add(id + "C left/right gap " + center[0] + "/" + center[1]);
			double[] right = gaps(id + "R");
			if (right[1] > 2)
				failures.add(id + "R right gap " + right[1]);
		}
		assertTrue(jq("$grpVC .z-radio:last").offsetTop() - jq("$grpVC .z-radio:first").offsetTop() >= 30,
				"the radios of a vertical radiogroup are stacked");
		assertTrue(failures.isEmpty(), String.valueOf(failures));
	}

	@Test
	public void hflex() {
		connect();
		List<String> failures = new ArrayList<>();
		for (String id : FLEX_CASES) {
			double gap = Double.parseDouble(getEval("(function () {"
					+ "var d = jq('$" + id + "')[0], b = d.lastElementChild, ds = getComputedStyle(d),"
					+ " bs = getComputedStyle(b);"
					+ "return d.getBoundingClientRect().right - parseFloat(ds.borderRightWidth)"
					+ " - parseFloat(ds.paddingRight) - b.getBoundingClientRect().right - parseFloat(bs.marginRight);"
					+ "})()"));
			if (gap > 2)
				failures.add(id + " button right gap " + gap);
		}
		assertTrue(failures.isEmpty(), String.valueOf(failures));
	}

	@Test
	public void nestedLayout() {
		connect();
		assertEquals(jq("$nestV").width(), jq("$nestVl").outerWidth(), 2);
		assertEquals(jq("$nestD").width(), jq("$nestDd").outerWidth(), 2);
		assertEquals(jq("$nestVV").width(), jq("$nestVVl").outerWidth(), 2);
	}

	// the in-flow children's margin boxes, not the wrapper, show where the control is drawn
	private double[] gaps(String id) {
		String[] gaps = getEval("(function () {"
				+ "var w = jq('$" + id + "')[0], p = w.parentElement, r = p.getBoundingClientRect(),"
				+ " ps = getComputedStyle(p), left = Infinity, right = -Infinity;"
				+ "for (var c of w.children) {"
				+ " var cs = getComputedStyle(c);"
				+ " if (cs.position == 'absolute' || cs.display == 'none') continue;"
				+ " var cr = c.getBoundingClientRect();"
				+ " left = Math.min(left, cr.left - parseFloat(cs.marginLeft));"
				+ " right = Math.max(right, cr.right + parseFloat(cs.marginRight));"
				+ "}"
				+ "return (left - r.left - parseFloat(ps.borderLeftWidth) - parseFloat(ps.paddingLeft)) + ','"
				+ " + (r.right - parseFloat(ps.borderRightWidth) - parseFloat(ps.paddingRight) - right);"
				+ "})()").split(",");
		return new double[] {Double.parseDouble(gaps[0]), Double.parseDouble(gaps[1])};
	}
}
