/* B110_ZK_6417FirefoxTest.java

		Purpose:

		Description:

		History:
				Mon Dec 28 12:24:14 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.FirefoxWebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6417FirefoxTest extends FirefoxWebDriverTestCase {
	@Test
	public void listbox() {
		clickInPopup("listbox");
		assertBlurredOnce("listbox");
	}

	@Test
	public void tree() {
		clickInPopup("tree");
		assertBlurredOnce("tree");
	}

	@Test
	public void checkbox() {
		clickInPopup("checkbox");
		assertBlurredOnce("checkbox");
	}

	@Test
	public void closedByServer() {
		clickInPopup("closing");
		assertFalse(jq("$closingBandbox").hasClass("z-bandbox-open"));
		assertBlurredOnce("closing");
	}

	@Test
	public void searchboxClosedByTab() {
		openSecondPage();
		click(jq("$tabSearchbox"));
		waitResponse();
		assertSearchFocused("$tabSearchbox");
		getActions().sendKeys(Keys.TAB).perform();
		waitResponse();
		assertFalse(jq("$tabSearchbox").hasClass("z-searchbox-open"));
		assertBlurCount("tab", 1);
	}

	@Test
	public void searchboxClosedByServer() {
		openSecondPage();
		click(jq("$serverSearchbox"));
		waitResponse();
		assertSearchFocused("$serverSearchbox");
		getActions().sendKeys("i").perform();
		sleep(1000);
		waitResponse();
		assertFalse(jq("$serverSearchbox").hasClass("z-searchbox-open"));
		assertBlurredOnce("server");
	}

	@Test
	public void popupInBandpopupClosedByServer() {
		openSecondPage();
		openBandbox("$popupBandbox");
		click(jq("$popupOpener"));
		waitResponse();
		click(jq("$popupItem"));
		waitResponse();
		sleep(500);
		waitResponse();
		assertFalse(jq("$innerPopup").isVisible(), "precondition: the server closed the inner popup");
		assertTrue(jq("$popupBandbox").hasClass("z-bandbox-open"), "the bandbox should stay open");
	}

	@Test
	public void codeeditorInBandpopup() {
		openSecondPage();
		openBandbox("$editorBandbox");
		click(jq("$editor .cm-content"));
		waitResponse();
		getActions().sendKeys("abc").perform();
		waitResponse();
		click(jq("$outside"));
		waitResponse();
		String log = getZKLog();
		assertEquals(1, StringUtils.countMatches(log, "editor change abc"), log);
	}

	@Test
	public void ariaHiddenRestored() {
		openSecondPage();
		openBandbox("$hiddenBandbox");
		click(jq("$hiddenItem"));
		waitResponse();
		assertFalse(jq("$hiddenBandbox").hasClass("z-bandbox-open"), "precondition: the server closed the bandbox");
		assertEquals("true", jq("$hiddenBox").attr("aria-hidden"));
	}

	@Test
	public void panelMaximizedByServer() {
		openSecondPage();
		click(jq("$maxTextbox"));
		waitResponse();
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
		assertEquals("true", getEval("zk.Widget.$(jq('$maxPanel')).isMaximized()"),
				"precondition: the server maximized the panel");
		assertBlurCount("maximize", 1);
	}

	// counted before any other click: where Tab leaves the focus differs per browser
	private void assertBlurCount(String name, int count) {
		sleep(500);
		waitResponse();
		String log = getZKLog();
		assertEquals(count, StringUtils.countMatches(log, name + " blur"), log);
		assertEquals(count, StringUtils.countMatches(log, name + " client blur"), log);
	}

	private void openSecondPage() {
		connect("/test2/B110-ZK-6417-2.zul");
		waitResponse();
	}

	private void openBandbox(String selector) {
		JQuery bandbox = jq(selector);
		click(bandbox.find(".z-bandbox-input"));
		waitResponse();
		click(bandbox.find(".z-bandbox-button"));
		waitResponse();
	}

	private void assertSearchFocused(String selector) {
		assertEquals("true", getEval("document.activeElement.id == zk.Widget.$(jq('" + selector + "')).uuid + '-search'"),
				"precondition: the search field has the focus");
	}

	private void clickInPopup(String name) {
		connect("/test2/B110-ZK-6417.zul");
		JQuery bandbox = jq("$" + name + "Bandbox");
		click(bandbox.find(".z-bandbox-input"));
		waitResponse();
		click(bandbox.find(".z-bandbox-button"));
		waitResponse();
		click(jq("$" + name + "Item"));
		waitResponse();
	}

	private void assertBlurredOnce(String name) {
		click(jq("$outside"));
		waitResponse();
		String log = getZKLog();
		assertEquals(1, StringUtils.countMatches(log, name + " blur"), log);
		assertEquals(1, StringUtils.countMatches(log, name + " client blur"), log);
	}
}
