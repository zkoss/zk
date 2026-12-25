/* B110_ZK_5840Test.java

		Purpose:

		Description:

		History:
				Fri Dec 25 11:37:25 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_5840Test extends WebDriverTestCase {
	static final String PAGE = "/test2/B110-ZK-5840.zul";
	private static final String CB = "zk.Widget.$('$cb')";

	static String js(WebDriver driver, String expr) {
		return String.valueOf(((JavascriptExecutor) driver).executeScript("return '' + (" + expr + ")"));
	}

	private static void pause() {
		try {
			Thread.sleep(1500);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	static void assertTreeAnchorLabelled(WebDriver driver, String id) {
		String tree = "zk.Widget.$('$" + id + "')";
		assertEquals(js(driver, tree + ".uuid"), js(driver, tree + ".$n('a').getAttribute('aria-labelledby')"), id);
	}

	static void assertComboboxAriaExpandedFollowsOpenAndClose(WebDriver driver) {
		String expanded = CB + ".$n().getAttribute('aria-expanded')";
		assertEquals("false", js(driver, expanded), "before open");
		js(driver, CB + ".open()");
		pause();
		assertEquals("true", js(driver, expanded), "while open");
		js(driver, CB + ".close()");
		pause();
		assertEquals("false", js(driver, expanded), "after close");
	}

	static void assertComboboxCloseResetsAriaExpanded(WebDriver driver) {
		js(driver, CB + ".open()");
		pause();
		js(driver, CB + ".$n().setAttribute('aria-expanded', 'true')");
		js(driver, CB + ".close()");
		pause();
		assertEquals("false", js(driver, CB + ".$n().getAttribute('aria-expanded')"));
	}

	@Test
	public void treeAnchorIsLabelled() {
		connect();
		waitResponse();
		assertTreeAnchorLabelled(driver, "tree");
	}

	@Test
	public void legacyTreeAnchorIsLabelled() {
		connect();
		waitResponse();
		assertEquals("true", js(driver, "zk.Widget.$('$legacy')._legacyBound"));
		assertTreeAnchorLabelled(driver, "legacy");
	}

	@Test
	public void comboboxAriaExpandedFollowsOpenAndClose() {
		connect();
		waitResponse();
		assertComboboxAriaExpandedFollowsOpenAndClose(driver);
	}

	@Test
	public void comboboxCloseResetsAriaExpanded() {
		connect();
		waitResponse();
		assertComboboxCloseResetsAriaExpanded(driver);
	}

	@Test
	public void dateboxTimeIconsHaveTooltips() {
		connect();
		waitResponse();
		click(jq("$db").find(".z-datebox-button"));
		waitResponse();
		String icons = "jq(zk.Widget.$('$db')._tm.$n()).find('i[class*=z-icon]')";
		assertNotEquals("0", js(driver, icons + ".length"));
		assertEquals("0", js(driver, icons + ".filter(function () { return this.getAttribute('title') == null; }).length"));
	}
}
