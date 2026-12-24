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

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.lang.Library;
import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.zk.ui.WebApps;
import org.zkoss.zk.ui.util.Configuration;
import org.zkoss.zk.ui.util.DesktopRecycle;
import org.zkoss.zktest.zats.wcag.BackgroundLuminance;

public class F110_ZK_6361Test extends WebDriverTestCase {
	private static final String COLOR_SCHEME = "org.zkoss.theme.marble.colorScheme";
	private static final String CLEANUP_SCHEME = "zk6361Cleanup";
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
	public void testForwardedPageRendersItsOwnScheme() {
		connect("/test2/F110-ZK-6361-4.zul");
		waitResponse();
		assertEquals("null", rawRootAttribute());
		assertEquals("LIGHT LIGHT", jq("$initial").text());
		assertNoAnyError();
	}

	@Test
	public void testAnInitiatorOfAForwardedPageReadsItsOwnScheme() {
		connect("/test2/F110-ZK-6361-4.zul?to=-6");
		waitResponse();
		assertEquals("null", rawRootAttribute());
		assertEquals("LIGHT", jq("$read").text());
		assertNoAnyError();
	}

	@Test
	public void testApplyBeforeAForwardYieldsToTheSchemeOfTheTarget() {
		connect("/test2/F110-ZK-6361-4.zul?to=-1&apply=dark");
		waitResponse();
		assertEquals("light", rawRootAttribute());
		assertEquals("light", rootAttribute());
		assertEquals("LIGHT", jq("$initial").text());
		assertEquals("LIGHT", query());
		assertNoAnyError();
	}

	@Test
	public void testApplyBeforeAForwardRendersOnATargetWithoutAScheme() {
		connect("/test2/F110-ZK-6361-4.zul?apply=auto");
		waitResponse();
		assertEquals("auto", rawRootAttribute());
		assertEquals("AUTO null", jq("$initial").text());
		assertTrue(query().startsWith("AUTO "));
		assertNoAnyError();
	}

	@Test
	public void testRecycledDesktopRendersTheSchemeAppliedElsewhere() {
		Configuration config = WebApps.getCurrent().getConfiguration();
		DesktopRecycle old = config.setDesktopRecycle(new org.zkoss.zkmax.ui.util.DesktopRecycle());
		try {
			connect();
			waitResponse();
			String desktopId = getEval("zk.Desktop._dt.id");
			assertEquals("null", rootAttribute());
			connect("/test2/F110-ZK-6361-2.zul"); // applies DARK
			waitResponse();
			connect();
			waitResponse();
			assertEquals(desktopId, getEval("zk.Desktop._dt.id"), "the desktop is recycled");
			assertEquals("dark", rootAttribute());
			assertNoAnyError();
		} finally {
			config.setDesktopRecycle(old);
		}
	}

	@Test
	public void testFirstCookieOfTheNameWins() {
		connect();
		waitResponse();
		driver.manage().addCookie(new Cookie("zkColorScheme", "light", "/"));
		driver.manage().addCookie(new Cookie("zkColorScheme", "dark", "/zktest/test2"));
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertEquals("DARK DARK", jq("$initial").text());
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
		assertEquals("true true", getEval("zAu.getAuRequests(zk.Desktop._dt).filter(function (r) {"
				+ " return r.name == 'z_colorScheme'; }).map(function (r) {"
				+ " return !!r.opts.implicit + ' ' + !!r.opts.ignorable; }).join()"),
				"the report is implicit and ignorable");
		assertEquals("AUTO DARK", query());

		emulatePreferredScheme("light");
		// the media query change is dispatched with the next frame, which a click can outrun
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> "light".equals(pendingReport()));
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

	@Test
	public void testResolvedSchemeAfterApplyAutoOnAPageThatOwnsItsHtmlTag() {
		connect("/test2/F110-ZK-6361-3.zul");
		waitResponse();
		emulatePreferredScheme("dark");
		connect("/test2/F110-ZK-6361-3.zul");
		waitResponse();
		assertEquals("dark", pendingReport(), "reported before the server listens");
		click(jq("$auto"));
		waitResponse();
		assertEquals("AUTO DARK", query());
		assertNoAnyError();
	}

	@Test
	public void testResolvedSchemeAfterAReloadOfAPageThatOwnsItsHtmlTag() {
		connect("/test2/F110-ZK-6361-3.zul");
		waitResponse();
		emulatePreferredScheme("dark");
		connect("/test2/F110-ZK-6361-3.zul");
		waitResponse();
		click(jq("$auto"));
		waitResponse();
		connect("/test2/F110-ZK-6361-3.zul");
		waitResponse();
		assertEquals("AUTO DARK", query());
		assertNoAnyError();
	}

	@Test
	public void testApplyAutoForgetsTheOlderReport() {
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		click(jq("$auto"));
		waitResponse();
		assertEquals("AUTO DARK", query());
		click(jq("$light"));
		waitResponse();
		emulatePreferredScheme("light");
		click(jq("$autoAndQuery"));
		waitResponse();
		assertEquals("AUTO null", jq("$queried").text());
		assertEquals("AUTO LIGHT", query());
		assertNoAnyError();
	}

	@Test
	public void testAPartBuiltWithoutAPageReadsThePageScheme() {
		connect("/test2/F110-ZK-6361-5.zul");
		waitResponse();
		assertEquals("DARK", jq("$part").text());
		assertNoAnyError();
	}

	@Test
	public void testAPageIncludedByCodeKeepsTheScheme() {
		connect("/test2/F110-ZK-6361-5.zul");
		waitResponse();
		click(jq("$include"));
		waitResponse();
		assertEquals("DARK DARK", jq("$included").text());
		assertNoAnyError();
	}

	@Test
	public void testAnInvalidCookieDoesNotHideAValidOne() {
		connect();
		waitResponse();
		driver.manage().addCookie(new Cookie("zkColorScheme", "dark", "/"));
		driver.manage().addCookie(new Cookie("zkColorScheme", "night", "/zktest/test2"));
		connect();
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertEquals("DARK DARK", jq("$initial").text());
		assertNoAnyError();
	}

	@Test
	public void testTheReportGoesAheadOfAnEchoedEvent() {
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		click(jq("$autoAndEcho"));
		waitResponse();
		assertEquals("AUTO DARK", jq("$queried").text());
		assertNoAnyError();
	}

	@Test
	public void testARequestWithItsOwnUriIsSentAfterTheQueuedReport() {
		Library.setProperty(COLOR_SCHEME, "auto");
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		connect();
		waitResponse();
		assertEquals("dark", pendingReport(), "only the report is queued");
		eval("zk.$('$query').fire('onClick', {}, {toServer: true,"
				+ " uri: zk.ajaxURI(undefined, {au: true, desktop: zk.Desktop._dt}) + '?own'})");
		waitResponse(true);
		assertEquals("AUTO DARK", jq("$queried").text(), "still queued: " + getEval(
				"zAu.getAuRequests(zk.Desktop._dt).map(function (r) { return r.name; }).join()"));
		assertNoAnyError();
	}

	@Test
	public void testANewerReportReplacesTheWaitingOne() {
		Library.setProperty(COLOR_SCHEME, "auto");
		connect();
		waitResponse();
		emulatePreferredScheme("light");
		connect();
		waitResponse();
		assertEquals("light", pendingReport());
		emulatePreferredScheme("dark");
		new WebDriverWait(getWebDriver(), Duration.ofSeconds(5)).until(d -> pendingReport().contains("dark"));
		assertEquals("AUTO DARK", query());
		assertNoAnyError();
	}

	@Test
	public void testAReportOfAFailedRequestIsSentAgain() {
		Library.setProperty(COLOR_SCHEME, "auto");
		connect();
		waitResponse();
		emulatePreferredScheme("dark");
		connect();
		waitResponse();
		assertEquals("dark", pendingReport());
		eval("(function () { var fetch = zAu._fetch; zAu._fetch = function () { zAu._fetch = fetch;"
				+ " window.zk6361Failed = true; return Promise.reject(new TypeError('offline')); };"
				+ " zAu.send(new zk.Event(zk.$('$queried'), 'onTick', null, {ignorable: true})); }())");
		waitResponse();
		assertEquals("true", getEval("String(window.zk6361Failed)"), "the request failed");
		assertEquals("false", getEval("String(jq('.z-messagebox-window').length > 0)"), "no message box");
		assertEquals("", pendingReport(), "the report left with the failed request");
		query(); // its own listener runs before the report sent again with it
		assertEquals("AUTO DARK", query());
		assertNoAnyError();
	}

	@Test
	public void testGetSchemeInADesktopCleanup() {
		connect("/test2/F110-ZK-6361-6.zul?cleanup");
		waitResponse();
		try {
			connect(); // leaving the page destroys its desktop
			new WebDriverWait(getWebDriver(), Duration.ofSeconds(10))
					.until(d -> WebApps.getCurrent().getAttribute(CLEANUP_SCHEME) != null);
			assertEquals("LIGHT LIGHT", WebApps.getCurrent().getAttribute(CLEANUP_SCHEME));
		} finally {
			WebApps.getCurrent().removeAttribute(CLEANUP_SCHEME);
		}
	}

	@Test
	public void testApplyBeforeTwoForwardsRendersTheAppliedScheme() {
		connect("/test2/F110-ZK-6361-4.zul?to=-7&apply=dark");
		waitResponse();
		assertEquals("dark", rawRootAttribute());
		assertEquals("dark", rootAttribute());
		assertEquals("DARK DARK", jq("$initial").text());
		assertNoAnyError();
	}

	private String query() {
		click(jq("$query"));
		waitResponse();
		return jq("$queried").text();
	}

	private static String pendingReport() {
		return getEval("String(zAu.getAuRequests(zk.Desktop._dt).filter(function (r) {"
				+ " return r.name == 'z_colorScheme'; }).map(function (r) { return r.data.scheme; }))");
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
		return Double.parseDouble(getEval(BackgroundLuminance.script("jq('" + selector + "')[0]")));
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
