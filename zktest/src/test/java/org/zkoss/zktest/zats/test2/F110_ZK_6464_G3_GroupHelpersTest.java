/* F110_ZK_6464_G3_GroupHelpersTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 17:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_6464_G3_GroupHelpersTest extends WebDriverTestCase {
	private static final String ALL_OPEN = "group A/4+, a1, a2, foot A/3+, group B/4+, b1, b2, group C/4+, c1, foot C/3+";
	private static final String A_CLOSED = "group A/4, foot A/3, group B/4+, b1, b2, group C/4+, c1, foot C/3+";
	private static final String B_CLOSED = "group A/4+, a1, a2, foot A/3+, group B/4, group C/4+, c1, foot C/3+";

	@Test
	public void grid() {
		run("gs", "group", "3:row,row,groupfoot", "2:row,row",
				"group A/4+, a1, a2, foot A/3+, group B/4, c1",
				"group B/4, c1");
	}

	@Test
	public void pagingGrid() {
		run("gp", "group", "3:row,row,groupfoot", "2:row,row",
				"group A/4+, a1, a2, foot A/3+, group B/4",
				"a1, a2, group B/4");
	}

	@Test
	public void listbox() {
		run("ls", "listgroup", "3:listitem,listitem,listgroupfoot", "2:listitem,listitem",
				"group A/4+, a1, a2, foot A/3+, group B/4, foot C/3+",
				"foot A/3, group B/4, foot C/3+");
	}

	@Test
	public void pagingListbox() {
		run("lp", "listgroup", "3:listitem,listitem,listgroupfoot", "2:listitem,listitem",
				"group A/4+, a1, a2, foot A/3+, group B/4, foot C/3",
				"a1, foot A/3, group B/4, foot C/3");
	}

	@Test
	public void rodModelGrid() {
		connect();
		waitResponse();
		assertEquals("group M/1, group N/1+, n1", visibleRows("gm"));
		assertEquals("close", icon(modelGroup(), "group"));

		click(modelGroup().find(".z-group-icon"));
		waitResponse();
		assertEquals("group M/1+, m1, m2, group N/1+, n1", visibleRows("gm"));
		assertEquals("open", icon(modelGroup(), "group"));
		assertEquals("true", serverOpen());

		click(modelGroup().find(".z-group-icon"));
		waitResponse();
		assertEquals("group M/1, group N/1+, n1", visibleRows("gm"));
		assertEquals("close", icon(modelGroup(), "group"));
		assertEquals("false", serverOpen());
		assertNoAnyError();
	}

	private JQuery modelGroup() {
		return jq("$gm .z-group:eq(0)");
	}

	private String serverOpen() {
		click(jq("$check"));
		waitResponse();
		return jq("$open").text();
	}

	private void run(String id, String group, String aItems, String bItems, String cRemoved, String aRemoved) {
		connect();
		waitResponse();
		assertEquals(aItems, items(id + "A"));
		assertEquals(bItems, items(id + "B"));
		assertEquals(ALL_OPEN, visibleRows(id));
		toggle(id + "A", group);
		assertEquals(A_CLOSED, visibleRows(id));
		assertEquals("close", icon(jq("$" + id + "A"), group));
		toggle(id + "A", group);
		assertEquals(ALL_OPEN, visibleRows(id));
		assertEquals("open", icon(jq("$" + id + "A"), group));
		toggle(id + "B", group);
		assertEquals(B_CLOSED, visibleRows(id));
		assertEquals("close", icon(jq("$" + id + "B"), group));
		toggle(id + "B", group);
		assertEquals(ALL_OPEN, visibleRows(id));
		assertEquals("open", icon(jq("$" + id + "B"), group));

		toggle(id + "B", group);
		click(jq("$" + id + "RemoveC"));
		waitResponse();
		assertEquals(cRemoved, visibleRows(id));
		assertNoAnyError();
		toggle(id + "A", group);
		click(jq("$" + id + "RemoveA"));
		waitResponse();
		assertEquals(aRemoved, visibleRows(id));
		assertNoAnyError();
	}

	private void toggle(String groupId, String group) {
		click(jq("$" + groupId).find(".z-" + group + "-icon"));
		waitResponse();
	}

	// "open" or "close" only when both classes of that state are there and neither of the other
	private String icon(JQuery groupRow, String group) {
		return groupRow.find(".z-" + group + "-icon").children().attr("class").trim()
				.replace("z-icon-angle-down z-" + group + "-icon-open", "open")
				.replace("z-icon-angle-right z-" + group + "-icon-close", "close");
	}

	private String items(String groupId) {
		return getEval("(function (w) { return w.getItemCount() + ':' + w.getItems().map(function (c) {"
				+ " return c.widgetName; }).join(); })(zk.$('$" + groupId + "'))");
	}

	// each visible row: its first label, and for a group or a foot the last colSpan and "+" when open
	private String visibleRows(String id) {
		return getEval("jq('$" + id + "')"
				+ ".find('.z-row, .z-group, .z-groupfoot, .z-listitem, .z-listgroup, .z-listgroupfoot')"
				+ ".filter(':visible').toArray().map(function (tr) {"
				+ " var text = jq(tr.cells[0]).text().trim().replace(/\\s+/g, ' ');"
				+ " if (!/z-(list)?group/.test(tr.className)) return text;"
				+ " return text + '/' + tr.cells[tr.cells.length - 1].colSpan"
				+ " + (/z-(list)?group(foot)?-open/.test(tr.className) ? '+' : '');"
				+ "}).join(', ')");
	}
}
