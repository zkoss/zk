/* B110_ZK_6459Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 10:25:44 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6459Test extends WebDriverTestCase {
	private static final String HIDDEN = "z-cell-hide-stacking";
	private static final String[] LABELS = {"Name", "Email", "Note"};

	@Test
	public void footerWithoutRowsIsLabelled() {
		connect();
		waitResponse();
		assertTrue(jq("$noItemsBox").hasClass("z-listbox--stacking"));
		assertTrue(jq("$noRowsGrid").hasClass("z-grid--stacking"));
		for (int i = 0; i < LABELS.length; i++)
			assertEquals(LABELS[i], label("boxFoot" + i), "listbox footer " + i);
		for (int i = 0; i < LABELS.length; i++)
			assertEquals(LABELS[i], label("gridFoot" + i), "grid footer " + i);
	}

	@Test
	public void footerKeepsItsLabelAfterSetLabel() {
		connect();
		waitResponse();
		assertTrue(jq("$rowsGrid").hasClass("z-grid--stacking"));
		assertEquals("Name", label("footCell"));

		click(jq("$updateFoot"));
		waitResponse();
		sleep(200);
		assertEquals("Total: 2", jq("$footCell").text());
		assertEquals("Name", label("footCell"));
	}

	@Test
	public void cellKeepsItsLabelAfterRerender() {
		connect();
		waitResponse();
		assertEquals("Name", label("nameCell"));

		click(jq("$rerenderName"));
		waitResponse();
		sleep(200);
		assertEquals("Name", label("nameCell"));
	}

	@Test
	public void hiddenCellStaysHiddenAfterRerender() {
		connect();
		waitResponse();
		assertEquals("true", hidden("emailCell"));

		click(jq("$rerenderEmail"));
		waitResponse();
		sleep(200);
		assertEquals("true", hidden("emailCell"));
	}

	@Test
	public void footerKeepsItsLabelAfterFootRerender() {
		connect();
		waitResponse();
		assertEquals("Name", label("footCell"));
		remember("footCell");

		click(jq("$zclassFoot"));
		waitResponse();
		sleep(200);
		assertEquals("true", replaced("footCell"));
		assertEquals("Name", label("footCell"));
	}

	@Test
	public void cellsKeepTheirStampsAfterRowsRerender() {
		connect();
		waitResponse();
		assertEquals("Name", label("nameCell"));
		assertEquals("true", hidden("emailCell"));
		remember("nameCell");

		click(jq("$zclassRows"));
		waitResponse();
		sleep(200);
		assertEquals("true", replaced("nameCell"));
		assertEquals("Name", label("nameCell"));
		assertEquals("true", hidden("emailCell"));
	}

	@Test
	public void breakpointsAreSeparatePerWidget() {
		connect();
		waitResponse();
		assertEquals("false", getEval("zul.grid.Grid.RESPONSIVE_BREAKPOINTS === zul.sel.Listbox.RESPONSIVE_BREAKPOINTS"));

		eval("zul.grid.Grid.RESPONSIVE_BREAKPOINTS.md = 800");
		assertEquals("800", getEval("'' + zul.grid.Grid.RESPONSIVE_BREAKPOINTS.md"));
		assertEquals("768", getEval("'' + zul.sel.Listbox.RESPONSIVE_BREAKPOINTS.md"));

		eval("zul.sel.Listbox.RESPONSIVE_BREAKPOINTS.md = 900");
		assertEquals("900", getEval("'' + zul.sel.Listbox.RESPONSIVE_BREAKPOINTS.md"));
		assertEquals("800", getEval("'' + zul.grid.Grid.RESPONSIVE_BREAKPOINTS.md"));
	}

	// a footer and a cell render the td itself, so their own node carries the stamps
	private String label(String id) {
		return getEval("'' + zk.Widget.$('$" + id + "').$n().getAttribute('data-label')");
	}

	private void remember(String id) {
		eval("window.oldNode = zk.Widget.$('$" + id + "').$n()");
	}

	// proves the rerender happened, so the stamps read afterwards are on a new td
	private String replaced(String id) {
		return getEval("'' + (window.oldNode !== zk.Widget.$('$" + id + "').$n())");
	}

	private String hidden(String id) {
		return getEval("'' + zk.Widget.$('$" + id + "').$n().classList.contains('" + HIDDEN + "')");
	}
}
