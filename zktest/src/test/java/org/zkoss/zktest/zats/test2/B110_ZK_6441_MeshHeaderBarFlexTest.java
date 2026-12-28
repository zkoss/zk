/* B110_ZK_6441_MeshHeaderBarFlexTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:05:47 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6441_MeshHeaderBarFlexTest extends WebDriverTestCase {
	private static String mesh(String id) {
		return "zk.Widget.$('$" + id + "')";
	}

	private boolean hasVScroll(String id) {
		return "true".equals(getEval("'' + !!zk(" + mesh(id) + ".ebody).hasVScroll()"));
	}

	// the width of the header cell above the vertical scrollbar
	private int barWidth(String id) {
		return Integer.parseInt(getEval("'' + jq(" + mesh(id) + ".$n()).find('.z-columns-bar')[0].offsetWidth"));
	}

	@Test
	public void gridThatLosesItsScrollbar() {
		connect();
		waitResponse();
		assertTrue(hasVScroll("grid"), "the body starts with a vertical scrollbar");
		assertTrue(barWidth("grid") > 0, "the header leaves a gap above the scrollbar");
		click(jq("$tall"));
		waitResponse();
		assertFalse(hasVScroll("grid"), "the scrollbar is gone");
		assertEquals(0, barWidth("grid"), "the header keeps no gap");
	}

	@Test
	public void gridThatGetsItsScrollbarBack() {
		connect();
		waitResponse();
		click(jq("$tall"));
		waitResponse();
		click(jq("$short"));
		waitResponse();
		assertTrue(hasVScroll("grid"), "the scrollbar is back");
		assertTrue(barWidth("grid") > 0, "the header leaves the gap again");
	}

	@Test
	public void gridWithoutScrollbar() {
		connect();
		waitResponse();
		assertFalse(hasVScroll("grid2"), "the body has no vertical scrollbar");
		assertEquals(0, barWidth("grid2"), "the header has no gap");
	}

	@Test
	public void fixedWidthsWithHiddenFlexColumn() {
		connect();
		waitResponse();
		JQuery headers = jq("$lb @listheader");
		JQuery cells = jq("$lb @listcell");
		assertEquals(5, headers.length());
		for (int i = 0; i < headers.length(); i++) {
			if (headers.eq(i).isVisible())
				assertEquals(headers.eq(i).width(), cells.eq(i).width(), 2, "column " + (i + 1));
		}
	}
}
