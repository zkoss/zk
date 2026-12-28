/* B110_ZK_6423Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 15:18:40 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423Test extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Collections.singletonMap("deviceName", "iPad Mini"));
	}

	@Test
	public void test() {
		connect();
		waitResponse();
		assertAll(
				frozenColumnsStaySideBySide("grid", ".z-grid-body", ".z-columns", ".z-row"),
				frozenColumnsStaySideBySide("listbox", ".z-listbox-body", ".z-listhead", ".z-listitem"),
				frozenColumnsStaySideBySide("tree", ".z-tree-body", ".z-treecols", ".z-treerow"));
	}

	private Executable frozenColumnsStaySideBySide(String id, String body, String head, String row) {
		String column4Left = "jq('$" + id + " " + head + "')[0].cells[3].getBoundingClientRect().left";
		double column4Before = Double.parseDouble(getEval(column4Left));

		jq("$" + id + " .z-frozen-inner").scrollLeft(100000);
		waitResponse();

		double column4After = Double.parseDouble(getEval(column4Left));
		double bodyLeft = Double.parseDouble(getEval("jq('$" + id + " " + body + "')[0].getBoundingClientRect().left"));
		// one line per row, "left right" of each frozen cell
		String[] rows = getEval("jq('$" + id + " " + head + ", $" + id + " " + row + "').get().map(function (tr) {"
				+ "return [0, 1, 2].map(function (i) {"
				+ "var r = tr.cells[i].getBoundingClientRect(); return r.left + ' ' + r.right;"
				+ "}).join(',');"
				+ "}).join(';')").split(";");

		return () -> {
			assertNotEquals(column4Before, column4After, 1, id + ": not scrolled");
			assertEquals(4, rows.length, id + ": header and body rows");
			for (int r = 0; r < rows.length; r++) {
				String[] cells = rows[r].split(",");
				double expectedLeft = bodyLeft;
				for (int i = 0; i < cells.length; i++) {
					String[] edges = cells[i].split(" ");
					assertEquals(expectedLeft, Double.parseDouble(edges[0]), 1,
							id + " row " + r + " cell " + i + " left, body left " + bodyLeft + ", cells " + rows[r]);
					expectedLeft = Double.parseDouble(edges[1]);
				}
			}
		};
	}
}
