/* B110_ZK_6423_3Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 16:35:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_3Test extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Collections.singletonMap("deviceName", "iPad Mini"));
	}

	@Test
	public void testRowsOfClosedNode() {
		connect();
		waitResponse();
		sleep(500);

		click(jq("$closed .z-tree-icon"));
		waitResponse();
		sleep(500);

		assertFrozenCellsUnderHeaders("tree", ".z-treecols", ".z-treecell", 9);
	}

	@Test
	public void testRowShownLaterAndRowspan() {
		connect();
		waitResponse();
		sleep(500);

		click(jq("$show"));
		waitResponse();
		sleep(500);

		assertFrozenCellsUnderHeaders("grid", ".z-columns", ".z-auxheader, .z-cell", 11);
	}

	// every frozen cell's text is its column index
	private void assertFrozenCellsUnderHeaders(String id, String head, String cell, int expectedCells) {
		String column3Left = "jq('$" + id + " " + head + "')[0].cells[3].getBoundingClientRect().left";
		double before = Double.parseDouble(getEval(column3Left));

		jq("$" + id + " .z-frozen-inner").scrollLeft(100000);
		waitResponse();

		assertNotEquals(before, Double.parseDouble(getEval(column3Left)), 1, "not scrolled");
		String offsets = getEval("jq('$" + id + "').find('" + cell + "').get().filter(function (td) {"
				+ "return /^[012]$/.test(td.textContent.trim()) && td.offsetHeight;"
				+ "}).map(function (td) {"
				+ "var column = +td.textContent.trim(),"
				+ "header = jq('$" + id + " " + head + "')[0].cells[column];"
				+ "return column + ':' + Math.round(td.getBoundingClientRect().left - header.getBoundingClientRect().left);"
				+ "}).join(' ')");
		assertEquals(expectedCells, offsets.split(" ").length, offsets);
		for (String offset : offsets.split(" "))
			assertEquals(0, Integer.parseInt(offset.split(":")[1]), 1, "column:offset to its header " + offsets);
	}
}
