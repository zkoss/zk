/* F110_ZK_6361Test.java

		Purpose:

		Description:

		History:
				Wed Dec  9 17:17:28 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.chrome.ChromeDriver;

import org.zkoss.lang.Library;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6361Test extends WebDriverTestCase {
	private static final String COLOR_SCHEME = "org.zkoss.theme.marble.colorScheme";
	private static final double DARK_LUMINANCE = 0.05;
	private static final double LIGHT_LUMINANCE = 0.6;

	@AfterEach
	public void reset() {
		Library.setProperty(COLOR_SCHEME, null);
		emulatePreferredScheme(null);
	}

	@Test
	public void testPropertyRendersTheAttributeInTheFirstResponse() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertEquals("dark", rootAttribute());
		assertEquals("dark", getEval("getComputedStyle(document.documentElement).colorScheme"));
		assertDark("body");
		assertNoAnyError();
	}

	@Test
	public void testPageRootAttributeWinsOverTheProperty() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect("/test2/F110-ZK-6361-1.zul");
		waitResponse();
		assertEquals("light", rawRootAttribute());
		assertLight("body");
		assertNoAnyError();
	}

	@Test
	public void testInvalidPropertyRendersNothing() {
		Library.setProperty(COLOR_SCHEME, "night");
		connect();
		waitResponse();
		assertEquals("null", rawRootAttribute());
		assertEquals("null", rootAttribute());
		assertLight("body");
		assertNoAnyError();
	}

	@Test
	public void testApplySwitchesWithoutReload() {
		connect();
		waitResponse();
		eval("window.zk6361NotReloaded = true");
		click(jq("$dark"));
		waitResponse();
		assertEquals("dark", rootAttribute());
		assertEquals("true", getEval("String(window.zk6361NotReloaded)"));
		assertDark("body");

		click(jq("$light"));
		waitResponse();
		assertEquals("null", rootAttribute());
		assertLight("body");

		click(jq("$auto"));
		waitResponse();
		assertEquals("auto", rootAttribute());
		assertEquals("true", getEval("String(window.zk6361NotReloaded)"));
		assertNoAnyError();
	}

	@Test
	public void testPopupOpenedAfterTheSwitchIsDark() {
		connect();
		waitResponse();
		click(jq("$dark"));
		waitResponse();
		click(jq("$cb").find(".z-combobox-button"));
		waitResponse();
		assertTrue(jq(".z-combobox-popup").isVisible(), "the combobox pop-up opens");
		assertDark(".z-combobox-popup");
		assertNoAnyError();
	}

	@Test
	public void testOpenPopupFollowsTheSwitch() {
		connect();
		waitResponse();
		click(jq("$opener"));
		waitResponse();
		assertTrue(jq("$pp").isVisible(), "the pop-up opens");
		assertLight("$pp");
		click(jq("$darkInPopup"));
		waitResponse();
		assertTrue(jq("$pp").isVisible(), "the pop-up stays open");
		assertEquals("dark", rootAttribute());
		assertDark("$pp");
		assertNoAnyError();
	}

	@Test
	public void testApplyIsKeptAfterAReload() {
		connect();
		waitResponse();
		click(jq("$dark"));
		waitResponse();
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertEquals("dark", rootAttribute());
		assertDark("body");

		click(jq("$auto"));
		waitResponse();
		connect();
		waitResponse();
		assertEquals("auto", rawRootAttribute());
		assertNoAnyError();
	}

	@Test
	public void testAppliedLightWinsOverTheProperty() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		click(jq("$light"));
		waitResponse();
		connect();
		waitResponse();
		assertEquals("null", rawRootAttribute());
		assertEquals("null", rootAttribute());
		assertLight("body");
		assertNoAnyError();
	}

	@Test
	public void testPageRootAttributeWinsOverTheAppliedScheme() {
		connect();
		waitResponse();
		click(jq("$dark"));
		waitResponse();
		connect("/test2/F110-ZK-6361-1.zul");
		waitResponse();
		assertEquals("light", rawRootAttribute());
		assertLight("body");
		assertNoAnyError();
	}

	@Test
	public void testInvalidCookieIsIgnored() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect();
		waitResponse();
		driver.manage().addCookie(new Cookie("zkColorScheme", "night", "/"));
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertDark("body");
		assertNoAnyError();
	}

	@Test
	public void testApplyWhileThePageIsCreatedRendersWithThePage() {
		connect("/test2/F110-ZK-6361-2.zul");
		waitResponse();
		driver.manage().deleteCookieNamed("zkColorScheme");
		assertEquals("dark", rawRootAttribute());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeDefaultsToLight() {
		connect();
		waitResponse();
		assertEquals("LIGHT LIGHT", jq("$initial").text());
		assertEquals("LIGHT LIGHT", query());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeFromTheProperty() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect();
		waitResponse();
		assertEquals("DARK DARK", jq("$initial").text());
		assertEquals("DARK DARK", query());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeFromThePageRootAttributes() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect("/test2/F110-ZK-6361-1.zul");
		waitResponse();
		assertEquals("LIGHT", jq("$initial").text());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeFromTheCookie() {
		Library.setProperty(COLOR_SCHEME, "dark");
		connect();
		waitResponse();
		driver.manage().addCookie(new Cookie("zkColorScheme", "light", "/"));
		connect();
		waitResponse();
		assertEquals("LIGHT LIGHT", jq("$initial").text());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeAfterApply() {
		connect();
		waitResponse();
		click(jq("$dark"));
		waitResponse();
		assertEquals("DARK DARK", query());
		click(jq("$light"));
		waitResponse();
		assertEquals("LIGHT LIGHT", query());
		assertNoAnyError();
	}

	@Test
	public void testResolvedSchemeFollowsTheBrowserUnderAuto() {
		Library.setProperty(COLOR_SCHEME, "auto");
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		connect();
		waitResponse();
		assertEquals("true", getEval("String(matchMedia('(prefers-color-scheme: dark)').matches)"));
		assertEquals("AUTO null", jq("$initial").text(), "nothing is reported while the page is created");
		assertEquals("dark", pendingReport(), "the report waits for the next request");
		assertEquals("AUTO DARK", query());

		emulatePreferredScheme("light");
		assertEquals("AUTO LIGHT", query());
		assertNoAnyError();
	}

	@Test
	public void testResolvedSchemeAfterApplyAuto() {
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		click(jq("$auto"));
		waitResponse();
		assertEquals("AUTO DARK", query());
		assertNoAnyError();
	}

	private String query() {
		click(jq("$query"));
		waitResponse();
		return jq("$queried").text();
	}

	private static String pendingReport() {
		return getEval("String(zAu.getAuRequests(zk.Desktop._dt).filter(function (r) {"
				+ " return r.name == 'colorScheme'; }).map(function (r) { return r.data.scheme; }))");
	}

	private void emulatePreferredScheme(String value) {
		if (!(getWebDriver() instanceof ChromeDriver))
			return;
		Map<String, Object> media = new HashMap<>();
		if (value != null) {
			Map<String, Object> feature = new HashMap<>();
			feature.put("name", "prefers-color-scheme");
			feature.put("value", value);
			media.put("features", List.of(feature));
		} else {
			media.put("features", List.of());
		}
		((ChromeDriver) getWebDriver()).executeCdpCommand("Emulation.setEmulatedMedia", media);
	}

	private static String rootAttribute() {
		return getEval("String(document.documentElement.getAttribute('data-color-scheme'))");
	}

	private static String rawRootAttribute() {
		return getEval("(function () { var x = new XMLHttpRequest(); x.open('GET', location.href, false); x.send();"
				+ " var m = /<html\\b[^>]*\\sdata-color-scheme=\"([^\"]*)\"/i.exec(x.responseText);"
				+ " return m ? m[1] : 'null'; })()");
	}

	private double luminance(String selector) {
		return Double.parseDouble(getEval("(function () {"
				+ " var c = document.createElement('canvas').getContext('2d');"
				+ " for (var e = jq('" + selector + "')[0]; e; e = e.parentElement) {"
				+ "  c.clearRect(0, 0, 1, 1); c.fillStyle = getComputedStyle(e).backgroundColor; c.fillRect(0, 0, 1, 1);"
				+ "  var d = c.getImageData(0, 0, 1, 1).data;"
				+ "  if (d[3] < 255) continue;"
				+ "  var l = function (v) { v /= 255; return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); };"
				+ "  return String(0.2126 * l(d[0]) + 0.7152 * l(d[1]) + 0.0722 * l(d[2]));"
				+ " }"
				+ " return '1'; })()"));
	}

	private void assertDark(String selector) {
		double l = luminance(selector);
		assertTrue(l < DARK_LUMINANCE, selector + " background luminance " + l + " is dark");
	}

	private void assertLight(String selector) {
		double l = luminance(selector);
		assertTrue(l > LIGHT_LUMINANCE, selector + " background luminance " + l + " is light");
	}
}
