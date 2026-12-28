/* B110_ZK_6423_4Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 16:35:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_4Test extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Collections.singletonMap("deviceName", "iPad Mini"));
	}

	@Test
	public void test() {
		connect();
		waitResponse();
		sleep(500);

		jq("$grid .z-frozen-inner").scrollLeft(100000);
		waitResponse();

		// per row, the left of each frozen cell from the body's left edge
		String lefts = getEval("jq('$grid .z-row').get().map(function (tr) {"
				+ "var body = jq('$grid .z-grid-body')[0].getBoundingClientRect().left;"
				+ "return [0, 1, 2].map(function (i) {"
				+ "return Math.round(tr.cells[i].getBoundingClientRect().left - body);"
				+ "}).join(' ');"
				+ "}).join(',')");
		assertEquals("0 150 250,0 150 250,0 150 250", lefts);
	}

	@Test
	public void testNoHead() {
		connect();
		waitResponse();
		sleep(500);

		assertEquals(3, jq("$headless .z-row").length(), "rendered rows");
		assertEquals(0, jq("$headless .z-frozen-sticky").length(), "sticky cells without a head");
	}

	@Test
	public void testShortFirstRow() {
		connect();
		waitResponse();
		sleep(500);

		jq("$shortFirstRow .z-frozen-inner").scrollLeft(100000);
		waitResponse();
		sleep(500);

		// per full row, the left of each frozen cell from the body's left edge
		String lefts = getEval("jq('$shortFirstRow .z-row').get().slice(1).map(function (tr) {"
				+ "var body = jq('$shortFirstRow .z-grid-body')[0].getBoundingClientRect().left;"
				+ "return [0, 1].map(function (i) {"
				+ "return Math.round(tr.cells[i].getBoundingClientRect().left - body);"
				+ "}).join(' ');"
				+ "}).join(',')");
		assertEquals("0 150,0 150", lefts);
	}
}
