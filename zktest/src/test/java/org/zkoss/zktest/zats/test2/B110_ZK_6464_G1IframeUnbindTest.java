/* B110_ZK_6464_G1IframeUnbindTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:17:30 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6464_G1IframeUnbindTest extends WebDriverTestCase {
	private static final String SAFARI_USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)"
			+ " AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15";
	private static final String FIREFOX_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:120.0)"
			+ " Gecko/20100101 Firefox/120.0";

	private String _userAgent;

	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions().setExperimentalOption("mobileEmulation", Map.of(
				"userAgent", _userAgent,
				"deviceMetrics", Map.of("width", 1280, "height", 800, "pixelRatio", 1,
						"touch", false, "mobile", false)));
	}

	@Test
	public void safariResetsTheIframeOfADetachedWindow() {
		_userAgent = SAFARI_USER_AGENT;
		connect();
		waitResponse();
		assertEquals("true", getEval("'' + !!zk.safari"), "must be Safari");
		assertIframeReset();
	}

	@Test
	public void firefoxResetsTheIframeOfADetachedWindow() {
		_userAgent = FIREFOX_USER_AGENT;
		connect();
		waitResponse();
		assertEquals("true", getEval("'' + !!zk.gecko"), "must be Firefox");
		assertIframeReset();
	}

	private void assertIframeReset() {
		assertNotEquals("", jq("$win").find("iframe").attr("src"));
		click(jq("$detach"));
		waitResponse();
		assertEquals("0", getEval("'' + jq('$win').length"), "the window is detached");
		assertEquals("", getEval("g1Iframe.getAttribute('src')"));
	}
}
