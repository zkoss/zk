/* F110_ZK_6373Test.java

		Purpose:

		Description:

		History:
				Mon Dec 21 16:11:48 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6373Test extends WebDriverTestCase {
	private static final String PAGE = "/test2/F110-ZK-6373.zul";

	@AfterEach
	public void restoreTheme() {
		connect(PAGE + "?zktheme=default");
	}

	private String rootVar(String name) {
		return getEval("getComputedStyle(document.documentElement).getPropertyValue('" + name + "').trim().toLowerCase()");
	}

	private String imageStatus(String selector, String expectedPath) {
		return getEval("(function () {var u = getComputedStyle(document.querySelector('" + selector
				+ "')).backgroundImage.slice(5, -2), x = new XMLHttpRequest();"
				+ "x.open('GET', u, false); x.send(); return u.indexOf('" + expectedPath + "') >= 0 ? x.status : u;})()");
	}

	private void assertWcag(String theme, String primary, String accent, String ring) {
		connect(PAGE + "?zktheme=" + theme);
		waitResponse();
		assertEquals(theme, getEval("zk.themeName"));
		assertEquals(primary, rootVar("--zk-color-primary"));
		assertEquals(accent, rootVar("--zk-color-accent"));
		assertEquals("1", getEval("document.querySelectorAll('link[href*=\"/zkmax/css/themepack/"
				+ theme.replaceAll("_c$", "") + ".css\"]').length"));
		assertEquals("200", imageStatus(".z-apply-loading-icon", "/" + theme + "/zul/img/misc/progress-48-noanim.png"));
		assertEquals("200", imageStatus(".z-loading-icon", "/" + theme + "/zul/img/misc/progress-72-noanim.png"));
		assertEquals("none", getEval("getComputedStyle(document.querySelector('.z-progressmeter')).backgroundImage"));
		click(jq("$btn"));
		assertEquals("BUTTON", getEval("document.activeElement.tagName"));
		assertEquals(ring, getEval("getComputedStyle(document.activeElement).boxShadow"));
		click(jq("$tb"));
		assertEquals("INPUT", getEval("document.activeElement.tagName"));
		assertEquals(ring, getEval("getComputedStyle(document.activeElement).boxShadow"));
		String accentRgb = ring.substring(0, ring.indexOf(" 0px"));
		// the bar must still paint: its image is not hidden together with the track's
		assertTrue(Integer.parseInt(getEval("document.querySelector('.z-progressmeter-image').offsetWidth")) > 0);
		assertNotEquals("rgba(0, 0, 0, 0)",
				getEval("getComputedStyle(document.querySelector('.z-progressmeter-image')).backgroundColor"));
		click(jq("$sp").find("input"));
		assertSixPartRing(accentRgb);
		click(jq("$cb").find("input"));
		assertSixPartRing(accentRgb);
	}

	private void assertSixPartRing(String accentRgb) {
		String shadow = getEval("getComputedStyle(document.activeElement.nextElementSibling).boxShadow");
		assertEquals(6, shadow.split("inset", -1).length - 1, shadow);
		assertTrue(shadow.contains(accentRgb), shadow);
	}

	@Test
	public void testThemeAppliesItsPalette() {
		connect(PAGE + "?zktheme=amber");
		waitResponse();
		assertEquals("amber", getEval("zk.themeName"));
		assertEquals("#ffa706", rootVar("--zk-color-primary"));
		assertEquals("1", getEval("document.querySelectorAll('link[href*=\"/zkmax/css/themepack/amber.css\"]').length"));
		assertEquals("16px", rootVar("--zk-base-font-size"));
		// the aliased Font Awesome sheet must be linked and must resolve
		assertEquals("200", getEval("(function () {var l = document.querySelector('link[href*=\"/zul/font/font-awesome.css\"]');"
				+ "if (!l) return 'no link'; var x = new XMLHttpRequest(); x.open('GET', l.href, false); x.send(); return x.status;})()"));
	}

	@Test
	public void testSwitchAtRuntime() {
		connect(PAGE + "?zktheme=amber");
		waitResponse();
		assertEquals("#ffa706", rootVar("--zk-color-primary"));
		click(jq("$toEmerald"));
		// sendRedirect reloads the page; wait until the new page reports the theme
		new WebDriverWait(driver, Duration.ofSeconds(10)).withMessage("theme did not switch to emerald")
				.ignoring(WebDriverException.class).until(d -> "emerald".equals(getEval("zk.themeName")));
		waitResponse();
		assertEquals("#8ac73f", rootVar("--zk-color-primary"));
	}

	@Test
	public void testCompactVariant() {
		connect(PAGE + "?zktheme=amber_c");
		waitResponse();
		assertEquals("amber_c", getEval("zk.themeName"));
		assertEquals("#ffa706", rootVar("--zk-color-primary"));
		assertEquals("12px", rootVar("--zk-base-font-size"));
	}

	@Test
	public void testDarkThemeImagesResolve() {
		connect(PAGE + "?zktheme=spaceblack");
		waitResponse();
		assertEquals("#9ca0a1", rootVar("--zk-color-primary"));
		assertEquals("200", imageStatus(".z-apply-loading-icon", "/spaceblack/zul/img/misc/progress-dark-32.gif"));
		assertEquals("200", imageStatus(".z-loading-icon", "/spaceblack/zul/img/misc/progress-dark-72.gif"));
		assertEquals("200", imageStatus(".z-slider-scale", "/spaceblack/zul/img/slider/scale-ticks-dark.png"));
	}

	@Test
	public void testWcagBlue() {
		assertWcag("wcag", "#2547cc", "#e67626",
				"rgb(230, 118, 38) 0px 0px 0px 2px inset, rgb(255, 255, 255) 0px 0px 0px 3px inset");
		assertEquals("0px", rootVar("--zk-button-border-width"));
		assertEquals("16px", rootVar("--zk-base-font-size"));
	}

	@Test
	public void testWcagPurple() {
		assertWcag("wcag_purple", "#6137ad", "#c08600",
				"rgb(192, 134, 0) 0px 0px 0px 2px inset, rgb(255, 255, 255) 0px 0px 0px 3px inset");
	}

	@Test
	public void testWcagNavyCompact() {
		assertWcag("wcag_navy_c", "#005694", "#e66326",
				"rgb(230, 99, 38) 0px 0px 0px 2px inset, rgb(255, 255, 255) 0px 0px 0px 3px inset");
		assertEquals("12px", rootVar("--zk-base-font-size"));
	}

	@Test
	public void testProgressmeterKeepsItsImageInOtherThemes() {
		connect(PAGE + "?zktheme=amber");
		waitResponse();
		assertTrue(getEval("getComputedStyle(document.querySelector('.z-progressmeter')).backgroundImage")
				.contains("prgmeter-anim"));
	}

	@Test
	public void testNonWcagThemeHasNoInsetFocusRing() {
		connect(PAGE + "?zktheme=amber");
		waitResponse();
		assertEquals("amber", getEval("zk.themeName"));
		click(jq("$btn"));
		assertEquals("BUTTON", getEval("document.activeElement.tagName"));
		assertFalse(getEval("getComputedStyle(document.activeElement).boxShadow").contains("inset"));
		click(jq("$tb"));
		assertEquals("INPUT", getEval("document.activeElement.tagName"));
		assertFalse(getEval("getComputedStyle(document.activeElement).boxShadow").contains("inset"));
	}
}
