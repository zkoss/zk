/* F110_ZK_6464_G4_SetMoldTouchOnlyTest.java

	Purpose:

	Description:

	History:
		Wed Dec 30 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.Map;
import java.util.logging.Level;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G4_SetMoldTouchOnlyTest extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		ChromeOptions options = super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Map.of(
						"userAgent", "Mozilla/5.0 (Linux; Android 13; SM-X710)"
								+ " AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
						"deviceMetrics", Map.of("width", 1024, "height", 768,
								"pixelRatio", 2, "touch", true)));
		options.setCapability("goog:loggingPrefs", Collections.singletonMap(LogType.BROWSER, Level.ALL));
		return options;
	}

	@Test
	public void meshWidgetStillRerenders() {
		connect("/test2/F110-ZK-6464-G4-SetMold.zul");
		waitResponse();
		assertEquals("true false", getEval("zk.touchEnabled + ' ' + zk.tabletUIEnabled"));
		assertEquals("function 1 false", getEval("(function () {"
				+ "var w = {_mold: 'default', count: 0, rerender: function () { this.count++; }};"
				+ "zul.mesh.MeshWidget.prototype.setMold.call(w, 'x');"
				+ "return typeof zul.grid.Grid.prototype.setMold + ' ' + w.count"
				+ "	+ ' ' + zul.mesh.MeshWidget.prototype.hasOwnProperty('setMold');"
				+ "}())"));
		assertNoJSError();
	}
}
