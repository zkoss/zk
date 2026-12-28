/* B110_ZK_6416Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 12:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6416Test extends WebDriverTestCase {
	@Test
	public void testScrolledToEnd() {
		connect();
		waitResponse();
		assertScrollsToEnd("$tree");
	}

	@Test
	public void testScrolledToEndWithHorizontalScrollbar() {
		connect();
		waitResponse();
		assertTrue(Boolean.parseBoolean(getEval(body("$wide") + ".scrollWidth > " + body("$wide") + ".clientWidth")));
		assertScrollsToEnd("$wide");
	}

	private void assertScrollsToEnd(String tree) {
		String body = body(tree);
		eval(body + ".scrollTop = 200");
		waitResponse();
		click(jq(tree + " .z-treerow:eq(7) .z-tree-icon"));
		waitResponse();
		click(jq(tree + " .z-treerow:eq(7) .z-tree-icon"));
		waitResponse();

		eval(body + ".scrollTop = 1e6");
		sleep(2000); // the scroll is handled on a timer before it asks the server
		waitResponse();

		assertTrue(Boolean.parseBoolean(getEval("jq('" + tree + " .z-treerow').toArray().some(function (r) {"
				+ " return r.getBoundingClientRect().height % 1 != 0; })")), "no row has a fractional height");
		String max = getEval(body + ".scrollHeight - " + body + ".clientHeight");
		assertEquals(max, getEval(body + ".scrollTop"), "scrollTop should reach scrollHeight - clientHeight");
	}

	private String body(String tree) {
		return "jq('" + tree + "').find('.z-tree-body')[0]";
	}
}
