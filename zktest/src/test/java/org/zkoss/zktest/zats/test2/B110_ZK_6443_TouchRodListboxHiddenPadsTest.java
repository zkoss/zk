/* B110_ZK_6443_TouchRodListboxHiddenPadsTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 21:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6443_TouchRodListboxHiddenPadsTest extends WebDriverTestCase {
	private static final String LAST_ROW = "zk.Widget.$('$lb').lastItem.getLabel()";

	@Test
	public void rowsLoadAfterTheModelChangedWhileHidden() {
		connect();
		waitResponse();
		waitForTheFirstLoad("lb");
		click(jq("$hide"));
		waitResponse();
		click(jq("$add"));
		waitResponse();
		click(jq("$show"));
		waitResponse();
		scrollToTheEnd("New item");
	}

	@Test
	public void endOfTheListStaysInViewAfterTheModelChangedWhileHidden() {
		connect();
		waitResponse();
		waitForTheFirstLoad("lb");
		scrollToTheEnd("Item 299");
		String shown = rowsInView("lb", ".z-listitem");
		assertTrue(shown.endsWith("Item 299"), "in view: " + shown);
		click(jq("$hide"));
		waitResponse();
		click(jq("$add"));
		waitResponse();
		sleep(500); // a load that the hidden listbox must not ask for
		click(jq("$show"));
		waitResponse();
		sleep(500);
		waitResponse();
		String shownAgain = rowsInView("lb", ".z-listitem"); // the new item may fit, too
		assertTrue(shownAgain.startsWith(shown), "in view: " + shownAgain);
		scrollToTheEnd("New item");
	}

	@Test
	public void nodesLoadAfterTheTreeChangedWhileHidden() {
		connect();
		waitResponse();
		waitForTheFirstLoad("tree");
		assertEquals("true", getEval("'' + zk.Widget.$('$tree').isClientRodEnabled()"), "the tree must be in ROD");
		click(jq("$hideTree"));
		waitResponse();
		click(jq("$addNode"));
		waitResponse();
		click(jq("$showTree"));
		waitResponse();
		for (int i = 0; i < 10 && rowsInView("tree", ".z-treerow").isEmpty() || i == 0; i++) {
			eval("zk.Widget.$('$tree').ebody.scrollTop = 6000");
			sleep(500);
			waitResponse();
		}
		assertTrue(rowsInView("tree", ".z-treerow").startsWith("Node 1"), "in view: " + rowsInView("tree", ".z-treerow"));
	}

	private void waitForTheFirstLoad(String id) {
		String firstLoad = "'' + zk.Widget.$('$" + id + "')._firstLoad";
		for (int i = 0; i < 50 && !"false".equals(getEval(firstLoad)); i++)
			sleep(100);
	}

	private void scrollToTheEnd(String last) {
		for (int i = 0; i < 20 && !last.equals(getEval(LAST_ROW)); i++) {
			eval("zk.Widget.$('$lb').ebody.scrollTop = 1e6");
			sleep(500);
			waitResponse();
		}
		assertEquals(last, getEval(LAST_ROW), "the last row after scrolling to the end");
	}

	private String rowsInView(String id, String row) {
		return getEval("(function () { var b = zk.Widget.$('$" + id + "').ebody.getBoundingClientRect();"
				+ " return jq('$" + id + "').find('" + row + "').get().filter(function (n) { var r = n.getBoundingClientRect();"
				+ " return r.height && r.bottom > b.top + 2 && r.top < b.bottom - 2; })"
				+ ".map(function (n) { return jq(n).text().trim(); }).join(); })()");
	}
}
