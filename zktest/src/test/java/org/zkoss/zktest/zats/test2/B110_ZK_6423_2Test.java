/* B110_ZK_6423_2Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 16:35:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_2Test extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Collections.singletonMap("deviceName", "iPad Mini"));
	}

	@Test
	public void testLeftOffsetsDoNotMeasureEveryRow() {
		connect();
		waitResponse();
		sleep(500);
		assertEquals(200, jq("$left .z-row").length(), "rendered rows");

		countReads("zUtl.fireSized(zk.Widget.$(jq('$left')[0]))");

		int reads = count("reads");
		assertTrue(reads > 0 && reads < 100, "layout reads for 200 rows: " + reads);
	}

	@Test
	public void testRightOffsetsReadBeforeWrite() {
		connect();
		waitResponse();
		sleep(500);
		assertEquals(200, jq("$right .z-row").length(), "rendered rows");

		countReads("zUtl.fireSized(zk.Widget.$(jq('$right')[0]))");

		int reads = count("reads"), dirty = count("dirty");
		assertTrue(reads > 0 && dirty < 50, "layout reads after a write: " + dirty + " of " + reads);
	}

	// counts layout reads; a read is "dirty" if the DOM was written since the previous one
	private void countReads(String script) {
		eval("(function () {"
				+ "var count = window.zk6423 = {reads: 0, dirty: 0},"
				+ "observer = new MutationObserver(function () {}),"
				+ "rect = Element.prototype.getBoundingClientRect, outerWidth = jq.fn.outerWidth;"
				+ "function read() { count.reads++; if (observer.takeRecords().length) count.dirty++; }"
				+ "Element.prototype.getBoundingClientRect = function () { read(); return rect.apply(this, arguments); };"
				+ "jq.fn.outerWidth = function () { read(); return outerWidth.apply(this, arguments); };"
				+ "observer.observe(document.body, {subtree: true, childList: true, attributes: true});"
				+ script + ";"
				+ "setTimeout(function () {"
				+ "Element.prototype.getBoundingClientRect = rect; jq.fn.outerWidth = outerWidth;"
				+ "observer.disconnect(); count.done = true;"
				+ "}, 500);"
				+ "})()");
		sleep(1000);
		assertEquals("true", getEval("window.zk6423.done"), "measurement finished");
	}

	private int count(String name) {
		return Integer.parseInt(getEval("window.zk6423." + name));
	}
}
