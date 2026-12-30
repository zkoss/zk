/* B110_ZK_6443_RowAriaLabelStaleTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 20:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_RowAriaLabelStaleTest extends WebDriverTestCase {
	private String rowName(String id) {
		return getEval("'' + zk.Widget.$('$" + id + "').$n().getAttribute('aria-label')");
	}

	private void assertRowName(String expected, String id, String when) {
		String name = rowName(id);
		assertTrue(name.contains(expected) && !name.contains("old"), when + ", the row is named: " + name);
	}

	private void rename() {
		click(jq("$rename"));
		waitResponse();
		assertTrue(jq("$cell").text().contains("new name"), "the list cell must show its new label");
		assertTrue(jq("$tc").text().contains("new node"), "the tree cell must show its new label");
	}

	@Test
	public void itemNameFollowsItsLabel() {
		connect();
		waitResponse();
		assertTrue(rowName("item").contains("old name"), "za11y names a row after its text");
		rename();
		assertRowName("new name", "item", "after the label changed");
	}

	@Test
	public void selectedItemNameFollowsItsLabel() {
		connect();
		waitResponse();
		click(jq("$item2"));
		waitResponse();
		assertEquals("true", jq("$item2").attr("aria-selected"), "the second item must be selected");
		rename();
		assertRowName("new second", "item2", "after the label changed while the item is selected");
		click(jq("$item"));
		waitResponse();
		assertEquals("false", jq("$item2").attr("aria-selected"), "the second item must have lost the selection");
		assertRowName("new second", "item2", "after the item lost the selection");
	}

	@Test
	public void treeitemNameFollowsItsLabel() {
		connect();
		waitResponse();
		assertTrue(rowName("ti").contains("old node"), "za11y names a row after its text");
		rename();
		assertRowName("new node", "ti", "after the label changed");
	}

	@Test
	public void nameGivenToARedrawnTreerowIsKept() {
		connect();
		waitResponse();
		click(jq("$nameRow"));
		waitResponse();
		assertEquals("my node", rowName("ti"));
		rename();
		assertEquals("my node", rowName("ti"));
	}

	@Test
	public void nameGivenByAScriptIsKept() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$item').$n().setAttribute('aria-label', 'my item')");
		rename();
		assertEquals("my item", rowName("item"));
	}

	@Test
	public void nameGivenToASelectedItemIsKept() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$item2').$n().setAttribute('aria-label', 'my item')");
		click(jq("$item2"));
		waitResponse();
		String selectedName = rowName("item2");
		assertTrue(selectedName.contains("my item") && !selectedName.equals("my item"), "the row is named: " + selectedName);
		rename();
		assertEquals(selectedName, rowName("item2"));
		click(jq("$item"));
		waitResponse();
		assertEquals("my item", rowName("item2"));
	}

	@Test
	public void nameGivenToASelectedItemIsKeptWhenItIsRedrawn() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$item2').$n().setAttribute('aria-label', 'my item')");
		click(jq("$item2"));
		waitResponse();
		String selectedName = rowName("item2");
		assertTrue(selectedName.contains("my item"), "the row is named: " + selectedName);
		click(jq("$disable"));
		waitResponse();
		assertTrue(jq("$item2").hasClass("z-listitem-disabled"), "the item must be redrawn as disabled");
		assertEquals(selectedName, rowName("item2"));
	}

	@Test
	public void selectedItemKeepsItsNameAfterItsLabelIsClearedAndRestored() {
		selectClearRestore("item", "item2", "old name");
	}

	@Test
	public void selectedTreeitemKeepsItsNameAfterItsLabelIsClearedAndRestored() {
		selectClearRestore("ti", "ti2", "old node");
	}

	private void selectClearRestore(String row, String other, String name) {
		connect();
		waitResponse();
		click(jq("$" + row));
		waitResponse();
		String selectedName = rowName(row);
		assertTrue(selectedName.contains(name) && !selectedName.equals(name), "the row is named: " + selectedName);
		click(jq("$clear"));
		waitResponse();
		assertEquals("", rowName(row).replace('\u00a0', ' ').trim());
		click(jq("$restore"));
		waitResponse();
		assertEquals(selectedName, rowName(row));
		click(jq("$" + other));
		waitResponse();
		assertEquals(name, rowName(row));
	}

	@Test
	public void nameGivenBetweenTwoSelectionsIsKept() {
		connect();
		waitResponse();
		click(jq("$item"));
		waitResponse();
		click(jq("$item2"));
		waitResponse();
		eval("zk.Widget.$('$item').$n().setAttribute('aria-label', 'my item')");
		click(jq("$item"));
		waitResponse();
		assertTrue(rowName("item").contains("my item"), "the selected row is named: " + rowName("item"));
		click(jq("$item2"));
		waitResponse();
		assertEquals("my item", rowName("item"));
	}
}
