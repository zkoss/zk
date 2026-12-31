/* B110_ZK_6442_TreeRodScrollTest.java

		Purpose:

		Description:

		History:
				Thu Dec 31 09:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;
import org.zkoss.test.webdriver.ztl.Widget;

public class B110_ZK_6442_TreeRodScrollTest extends WebDriverTestCase {
	@Test
	public void testOnePixelOn() {
		scroll(1);
		assertRowsOf(160001);
	}

	@Test
	public void testOnePixelBack() {
		scroll(2);
		assertRowsOf(159999);
	}

	@Test
	public void testOnWhenAnswered() {
		scroll(3);
		assertRowsOf(170000);
	}

	@Test
	public void testBackUpWhileLoading() {
		scroll(4);
		assertRowsOf(150000);
	}

	@Test
	public void testAwayAndBackWhileLoading() {
		scroll(5);
		assertRowsOf(60000);
	}

	@Test
	public void testRowsOfOtherHeights() {
		connect(getTestURL("B110-ZK-6442-TreeRodScrollHeights.zul"));
		click(jq("@button"));
		sleep(1500);
		waitResponse();
		assertViewFilled(39100);
	}

	private void scroll(int button) {
		connect();
		click(jq("@button:eq(0)"));
		sleep(500);
		waitResponse();
		assertRowsOf(60000);
		click(jq("@button:eq(" + button + ")"));
		sleep(1500);
		waitResponse();
	}

	private void assertRowsOf(int scrollTop) {
		assertViewFilled(scrollTop);

		final JQuery cave = jq(widget("@tree").$n("cave"));
		final JQuery rows = cave.find(".z-treerow");
		final double rowHeight = (double) cave.height() / rows.length();
		final int firstNode = Integer.parseInt(rows.first().text().trim().substring("node-".length()));
		assertEquals((scrollTop + cave.positionTop()) / rowHeight, firstNode, 10,
				"the rows of another position are shown");
	}

	private void assertViewFilled(int scrollTop) {
		final Widget tree = widget("@tree");
		final JQuery body = jq(tree.$n("body"));
		final JQuery cave = jq(tree.$n("cave"));
		assertEquals(scrollTop, body.scrollTop());

		final int top = cave.positionTop();
		final int height = cave.height();
		assertTrue(top <= 0 && top + height >= body.height(),
				"the rows do not fill the view: top " + top + ", height " + height);
	}
}
