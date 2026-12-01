/* F110_ZK_5409_ResponsiveGridContainerTest.java

        Purpose:
                
        Description:
                
        History:
                Sat Apr 25 22:23:40 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_5409_ResponsiveGridContainerTest extends WebDriverTestCase {

	@Test
	public void testGridInWindow() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertFalse(jq("$gridInWindow").hasClass("z-grid--stacking"),
				"Grid in Window should be table mode at wide width");

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridInWindow").hasClass("z-grid--stacking"),
				"Grid in Window should enter stacking at narrow width");

		assertTrue(jq("$gridInWindow").find(".z-grid-body tbody > tr.z-row").length() >= 2,
				"Stacking zone should contain 2 rows");

		assertNoJSError();
	}

	@Test
	public void testGridInGroupbox() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertFalse(jq("$gridInGroupbox").hasClass("z-grid--stacking"),
				"Grid in Groupbox should be table mode at wide width");

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridInGroupbox").hasClass("z-grid--stacking"),
				"Grid in Groupbox should enter stacking at narrow width");

		assertNoJSError();
	}

	@Test
	public void testGridInVisibleTab() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridInTab1").hasClass("z-grid--stacking"),
				"Grid in initially visible tab should enter stacking at narrow width");
	}

	/**
	 * Test 11.4: Grid inside an initially hidden Tabpanel — should enter stacking
	 * when the tab becomes visible (ResizeObserver should fire when display changes).
	 */
	@Test
	public void testGridInHiddenTab() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		click(jq("$tabboxContainer .z-tab:eq(1)"));
		waitResponse();

		assertTrue(jq("$gridInTab2").hasClass("z-grid--stacking"),
				"Grid in newly-visible tab should enter stacking at narrow width");
	}

	@Test
	public void testGridInNarrowSidebar() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1400, size.height));
		waitResponse();

		assertTrue(jq("$gridInSidebar").hasClass("z-grid--stacking"),
				"Grid in 300px sidebar should always be in stacking mode (300 < 768 md breakpoint)");

		assertTrue(jq("$gridInSidebar").find(".z-grid-body tbody > tr.z-row").length() >= 2,
				"Narrow sidebar grid should have stacking rows");
	}

	@Test
	public void testGridInPopup() {
		connect("/test2/F110-ZK-5409-responsive-grid-container.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		click(jq("$btnShowPopup"));
		waitResponse();
		waitResponse();

		assertTrue(jq("$gridInPopup").hasClass("z-grid--stacking"),
				"Grid in 400px popup should be in stacking mode");

		assertTrue(jq("$gridInPopup").find(".z-grid-body tbody > tr.z-row").length() >= 2,
				"Grid in popup should have stacking rows");

		assertNoJSError();
	}
}
