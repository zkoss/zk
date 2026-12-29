/* B110_ZK_6440_TouchCurrentPointerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 20:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_TouchCurrentPointerTest extends WebDriverTestCase {
	private static final String DESKTOP_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
			+ " AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

	// a touch screen behind a desktop user agent: zk.touchEnabled is on and zk.mobile is off
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions().setExperimentalOption("mobileEmulation", Map.of(
				"userAgent", DESKTOP_USER_AGENT,
				"deviceMetrics", Map.of("width", 1024, "height", 768, "pixelRatio", 1,
						"touch", true, "mobile", false)));
	}

	@Test
	public void touchStartSetsTheCurrentPointer() {
		connect();
		waitResponse();
		assertEquals("true", getEval("'' + !!zk.touchEnabled"), "touch must be on");
		assertEquals("false", getEval("'' + !!zk.mobile"), "must not be a mobile device");
		String js = "(function () { var n = zk.Widget.$('$target').$n(),"
				+ "t = new Touch({identifier: 1, target: n, clientX: 150, clientY: 100, pageX: 150, pageY: 100,"
				+ " screenX: 150, screenY: 100});"
				+ "n.dispatchEvent(new TouchEvent('touchstart', {bubbles: true, cancelable: true,"
				+ " touches: [t], targetTouches: [t], changedTouches: [t]}));"
				+ "return '' + zk.currentPointer; })()";
		assertEquals("150,100", getEval(js));
	}
}
