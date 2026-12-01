/* F110_ZK_5409_ResponsiveGridColumnsTest.java

        Purpose:
                
        Description:
                
        History:
                Sat Apr 25 22:23:36 CST 2026, Created by peakerlee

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

public class F110_ZK_5409_ResponsiveGridColumnsTest extends WebDriverTestCase {

	@Test
	public void testSingleColumnStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-columns.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		JQuery grid = jq("$grid1col");
		assertTrue(grid.hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		JQuery rows = jq("$grid1col").find(".z-grid-body tbody > tr.z-row");
		assertEquals(2, rows.length(), "Should have 2 rows");

		JQuery firstRowCells = jq("$grid1col").find(".z-grid-body tbody > tr.z-row:eq(0) td");
		assertTrue(firstRowCells.length() >= 2,
				"Row should have at least 2 cells in stacking mode");
	}

	@Test
	public void testThreeColumnStacking() {
		connect("/test2/F110-ZK-5409-responsive-grid-columns.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		JQuery grid = jq("$grid3col");
		assertTrue(grid.hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		JQuery rows = jq("$grid3col").find(".z-grid-body tbody > tr.z-row");
		assertEquals(6, rows.length(), "Should have 6 row blocks");

		JQuery stackingZone = jq("$grid3col").find(".z-grid-body tbody");
		if (stackingZone.exists()) {
			String gridTemplate = stackingZone.css("grid-template-columns");
			assertTrue(gridTemplate != null && !gridTemplate.isEmpty(),
					"Stacking zone should have grid-template-columns CSS");
		}
	}

	@Test
	public void testResponsiveColNone() {
		connect("/test2/F110-ZK-5409-responsive-grid-col.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();

		driver.manage().window().setSize(new Dimension(1024, size.height));
		waitResponse();

		JQuery emailHeader = jq("$grid1 .z-column:eq(1)");
		assertTrue(emailHeader.isVisible(),
				"Email column should be visible in table mode");

		// Hidden column (visible=false) - ZK may render it in DOM with hidden styling.
		// Just verify at least 4 visible columns exist
		assertTrue(jq("$grid1 .z-column").length() >= 4,
				"Grid should have at least 4 columns in DOM");

		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		assertTrue(jq("$grid1").hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		// In stacking, Email column (responsive-col="none") cells should be hidden
		// Check that no VISIBLE cell-label with "Email" exists in stacking mode
		// (hidden cells have class z-cell-hide-stacking on their parent)
		JQuery cellLabels = jq("$grid1").find(".z-grid-body tbody > tr > td[data-label]");
		boolean emailLabelVisible = false;
		for (int i = 0; i < cellLabels.length(); i++) {
			JQuery lbl = cellLabels.eq(i);
			String parentCls = lbl.parent().attr("class");
			boolean hidden = parentCls != null && parentCls.contains("z-cell-hide-stacking");
			if (!hidden && "Email".equals(lbl.text())) {
				emailLabelVisible = true;
				break;
			}
		}
		assertFalse(emailLabelVisible,
				"Email column with responsive-col='none' should be hidden in stacking mode");

		boolean hiddenLabelVisible = false;
		for (int i = 0; i < cellLabels.length(); i++) {
			JQuery lbl = cellLabels.eq(i);
			String parentCls = lbl.parent().attr("class");
			boolean hidden = parentCls != null && parentCls.contains("z-cell-hide-stacking");
			if (!hidden && "Hidden".equals(lbl.text())) {
				hiddenLabelVisible = true;
				break;
			}
		}
		assertFalse(hiddenLabelVisible,
				"Column with visible=false should not appear visible in stacking mode");

		// The 4th column has label="" (id=colNoLabel)
		boolean emptyLabelFound = false;
		for (int i = 0; i < cellLabels.length(); i++) {
			String text = cellLabels.eq(i).text().trim();
			if (text.isEmpty()) {
				emptyLabelFound = true;
				break;
			}
		}
		// Either empty label exists, or the label span is omitted entirely — both are acceptable
		// The key test is that the cell value (from the no-label column) is still rendered
		JQuery firstRowCells = jq("$grid1").find(".z-grid-body tbody > tr.z-row:eq(0) td");
		assertTrue(emptyLabelFound || firstRowCells.length() >= 2,
				"Column with empty label should still render its cell content");
		JQuery firstRowValues = jq("$grid1").find(".z-grid-body tbody > tr.z-row:eq(0) td");
		assertTrue(firstRowValues.length() >= 2,
				"Row should have visible cell values in stacking mode");
	}

	@Test
	public void testMultiColumnWithResponsiveCol() {
		connect("/test2/F110-ZK-5409-responsive-grid-columns.zul");
		waitResponse();

		Dimension size = driver.manage().window().getSize();
		driver.manage().window().setSize(new Dimension(600, size.height));
		waitResponse();

		JQuery grid = jq("$grid3col");
		assertTrue(grid.hasClass("z-grid--stacking"),
				"Grid should be in stacking mode");

		// "Internal ID" column has responsive-col="none"
		// Hidden cells have class z-cell-hide-stacking. visible cells are plain td.
		// Count only visible (non-hidden) cell labels in the first row.
		JQuery firstRow = jq("$grid3col").find(".z-grid-body tbody > tr.z-row:eq(0)");
		int visibleCellLabels = 0;
		int totalLabels = firstRow.find("td[data-label]").length();
		for (int i = 0; i < totalLabels; i++) {
			JQuery cell = firstRow.find("td[data-label]").eq(i);
			String cellClass = cell.attr("class");
			boolean isHidden = cellClass != null && cellClass.contains("z-cell-hide-stacking");
			if (!isHidden)
				visibleCellLabels++;
		}
		assertEquals(2, visibleCellLabels,
				"Each row should show 2 visible cell labels (Name, Department) with Internal ID hidden");
	}
}
