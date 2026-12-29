/* B110_ZK_6441_ListboxScrollTopmostSelectionTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:35:10 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_ListboxScrollTopmostSelectionTest extends WebDriverTestCase {
	private static final String LISTBOX = "zk.Widget.$('$lb')";

	private int number(String js) {
		return (int) Math.round(Double.parseDouble(getEval("'' + " + js)));
	}

	private void check(int index) {
		eval("zk.Widget.$(jq('@listitem')[" + index + "]).$n().scrollIntoView()");
		click(jq(".z-listitem-checkable").eq(index));
		waitResponse();
	}

	// the indexes of the items whose top edge is at the top of the body
	private String itemAtTheTopOfTheBody() {
		return getEval("(function (lb) { var out = [];"
				+ " for (var w = lb.firstItem; w; w = lb.nextItem(w))"
				+ " if (Math.abs(w.$n().offsetTop - lb.ebody.scrollTop) <= 1) out.push(w._index);"
				+ " return out.join(','); })(" + LISTBOX + ")");
	}

	@Test
	public void scrollsToTheTopmostSelectedItemAfterRerender() {
		connect();
		waitResponse();
		// the listbox scrolls to the selection 300 ms after it is sized
		sleep(600);
		// a ROD listbox restores its scroll position instead of scrolling to the selection
		assertEquals("false", getEval("'' + !!" + LISTBOX + "._listbox$rod"), "the listbox must not use ROD");

		check(15);
		check(3);
		assertEquals("15,3", getEval(LISTBOX + "._selItems.map(function (item) { return item._index; }).join(',')"),
				"the items in the order they were selected");

		eval(LISTBOX + ".ebody.scrollTop = " + LISTBOX + ".ebody.scrollHeight");
		waitResponse();
		sleep(500);
		assertTrue(number(LISTBOX + ".ebody.scrollTop") > number(LISTBOX + "._selItems[0].$n().offsetTop") + 1,
				"the body is scrolled below both selected items");

		click(jq("$rerender"));
		waitResponse();
		sleep(1000);

		assertEquals("3", itemAtTheTopOfTheBody(), "the selected item with the smallest index is at the top");
	}
}
