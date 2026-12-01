/* F110_ZK_5409_ResponsiveGridFeaturesTest.java

        Purpose:
                
        Description:
                
        History:
                Sat Apr 25 22:23:08 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/


package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_5409_ResponsiveGridFeaturesTest extends WebDriverTestCase {

	@Test
	public void testCustomSclassPreserved() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertTrue(jq("$gridFeatures").hasClass("my-custom-grid"),
				"Custom sclass 'my-custom-grid' should exist in table mode");

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridFeatures").hasClass("my-custom-grid"),
				"Custom sclass should be preserved in stacking mode");
		assertTrue(jq("$gridFeatures").hasClass("z-grid--stacking"),
				"Grid should also have stacking class");
	}

	@Test
	public void testColumnWidthHflexAlign() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertFalse(jq("$gridFeatures").hasClass("z-grid--stacking"),
				"Grid should be in table mode");

		// Stacking mode — column widths don't apply; responsive layout takes over
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridFeatures").hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		assertEquals(2, jq("$gridFeatures").find(".z-grid-body tbody > tr.z-row").length(),
				"Stacking zone should contain 2 rows");

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertFalse(jq("$gridFeatures").hasClass("z-grid--stacking"),
				"Grid should return to table mode");
	}

	@Test
	public void testRowRightClickAndDoubleClick() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1200, size.height));
		waitResponse();

		assertFalse(jq("$gridFeatures").hasClass("z-grid--stacking"),
				"Grid should be in table mode");

		getActions().contextClick(toElement(jq("$gridFeatures .z-row:eq(0)"))).perform();
		waitResponse();

		assertEquals("right: row0", jq("$rightClickStatus").text(),
				"onRightClick should fire in table mode");

		getActions().doubleClick(toElement(jq("$gridFeatures .z-row:eq(0)"))).perform();
		waitResponse();

		assertEquals("double: row0", jq("$dblClickStatus").text(),
				"onDoubleClick should fire in table mode");
	}

	@Test
	public void testImageAndLongTextStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridImageLong").hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		JQuery stackingRows = jq("$gridImageLong").find(".z-grid-body tbody > tr.z-row");
		assertEquals(2, stackingRows.length(),
				"Stacking zone should contain 2 rows");

		JQuery firstRowCells = stackingRows.eq(0).find("td");
		assertEquals(2, firstRowCells.length(),
				"Each row should have Icon + Description cells");

		assertTrue(stackingRows.eq(0).find("img").length() > 0,
				"Image should be rendered in stacking zone");

		String longText = stackingRows.eq(0).find("td:eq(1)").text();
		assertTrue(longText.length() > 100,
				"Long description text should be preserved in stacking (length=" + longText.length() + ")");
	}

	@Test
	public void testRowVisibleToggleInStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridRowVisible").hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		JQuery rows = jq("$gridRowVisible").find(".z-grid-body tbody > tr.z-row");
		// 3 rows are rendered but rowB has display:none
		assertEquals(3, rows.length(),
				"Stacking zone should contain 3 row divs");
		int visibleCount = 0;
		for (int i = 0; i < rows.length(); i++) {
			if (!"none".equals(rows.eq(i).css("display")))
				visibleCount++;
		}
		assertEquals(2, visibleCount,
				"Only 2 rows should be visible (rowB is hidden)");

		click(jq("$btnToggleVis"));
		waitResponse();
		waitResponse();

		JQuery rowsAfter = jq("$gridRowVisible").find(".z-grid-body tbody > tr.z-row");
		int visibleAfter = 0;
		for (int i = 0; i < rowsAfter.length(); i++) {
			if (!"none".equals(rowsAfter.eq(i).css("display")))
				visibleAfter++;
		}
		assertEquals(3, visibleAfter,
				"After toggle, all 3 rows should be visible");
	}

	@Test
	public void testDynamicAddColumnStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$gridDynCol").hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		JQuery firstRow = jq("$gridDynCol").find(".z-grid-body tbody > tr.z-row:eq(0)");
		assertEquals(2, firstRow.find("td").length(),
				"Initially should have 2 cells in stacking");

		click(jq("$btnAddCol"));
		waitResponse();
		waitResponse();

		JQuery firstRowAfter = jq("$gridDynCol").find(".z-grid-body tbody > tr.z-row:eq(0)");
		assertEquals(3, firstRowAfter.find("td").length(),
				"After add column, should have 3 cells in stacking");

		boolean col3Found = false;
		JQuery labels = firstRowAfter.find("td[data-label]");
		for (int i = 0; i < labels.length(); i++) {
			if ("Col3".equals(labels.eq(i).attr("data-label"))) {
				col3Found = true;
				break;
			}
		}
		assertTrue(col3Found, "New column 'Col3' should appear in stacking");
	}

	@Test
	public void testDynamicRemoveColumnStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-features.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertEquals(2, jq("$gridDynCol").find(".z-grid-body tbody > tr.z-row:eq(0) td").length(),
				"Initially should have 2 cells");

		click(jq("$btnRemoveCol"));
		waitResponse();
		waitResponse();

		assertEquals(1, jq("$gridDynCol").find(".z-grid-body tbody > tr.z-row:eq(0) td").length(),
				"After remove column, should have 1 cell in stacking");
	}
}
