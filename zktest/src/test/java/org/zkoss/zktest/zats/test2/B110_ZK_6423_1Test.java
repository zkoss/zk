/* B110_ZK_6423_1Test.java

		Purpose:

		Description:

		History:
				Mon Dec 28 16:35:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6423_1Test extends WebDriverTestCase {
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
		eval("(function () {"
				+ "window.zk6423 = {_adjustStickyFrozenCols: 0, _freezeRightColumns: 0};"
				+ "var proto = zul.mesh.Frozen.prototype;"
				+ "Object.keys(window.zk6423).forEach(function (name) {"
				+ "var original = proto[name];"
				+ "proto[name] = function () { window.zk6423[name]++; return original.apply(this, arguments); };"
				+ "});"
				+ "})()");

		click(jq("$btn"));
		waitResponse();
		sleep(500);

		assertEquals("updated", jq("$out").text());
		assertAll(
				() -> assertEquals("1", getEval("window.zk6423._adjustStickyFrozenCols"), "left offset passes"),
				() -> assertEquals("1", getEval("window.zk6423._freezeRightColumns"), "right offset passes"));
	}
}
