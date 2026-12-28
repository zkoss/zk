/* B110_ZK_6423_5Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 16:35:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_5Test extends WebDriverTestCase {
	// desktop moves the frozen cells by the scroll offset only, so it needs no width
	@Test
	public void test() {
		connect("/test2/B110-ZK-6423-2.zul");
		waitResponse();
		sleep(500);
		assertEquals(200, jq("$left .z-row").length(), "rendered rows");

		countReads("zk.Widget.$(jq('$left .z-frozen')[0])._syncFrozenCellsPosition(30)");

		assertEquals(0, count("reads"), "layout reads");
		assertEquals("matrix(1, 0, 0, 1, 30, 0)", jq("$left .z-row:first .z-row-inner:first").css("transform"));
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
