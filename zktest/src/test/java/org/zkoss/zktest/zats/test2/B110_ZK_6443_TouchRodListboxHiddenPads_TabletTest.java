/* B110_ZK_6443_TouchRodListboxHiddenPads_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6443_TouchRodListboxHiddenPads_TabletTest extends TabletWebDriverTestCase {
	@Test
	public void padsOfHiddenRodListbox() {
		connect("/test2/B110-ZK-6443-TouchRodListboxHiddenPads.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		assertEquals("true", getEval("'' + !!zk.Widget.$('$lb')._listbox$rod"), "the listbox must be in ROD");
		String firstLoad = "'' + zk.Widget.$('$lb')._firstLoad";
		for (int i = 0; i < 50 && !"false".equals(getEval(firstLoad)); i++)
			sleep(100);
		assertEquals("false", getEval(firstLoad), "the pads must be set once before the listbox is hidden");

		click(jq("$hide"));
		waitResponse();
		assertEquals("0", getEval("'' + zk.Widget.$('$lb').$n().offsetHeight"), "the listbox must be hidden");
		click(jq("$add"));
		waitResponse();
		assertEquals("301", getEval("'' + zk.Widget.$('$lb')._totalSize"), "the new size must have arrived");
		int limit = Integer.parseInt(getEval("'' + zk.Widget.$('$lb')._limit"));
		assertTrue(limit > 2, "rows to ask for per load: " + limit);

		click(jq("$show"));
		waitResponse();
		int bottomPad = Integer.parseInt(getEval("'' + zk.Widget.$('$lb').$n('bpad').offsetHeight"));
		assertTrue(bottomPad > 0, "height of the pad that stands for the rows not loaded yet: " + bottomPad);

		String lastRow = "zk.Widget.$('$lb').lastItem.getLabel()";
		for (int i = 0; i < 20 && !"New item".equals(getEval(lastRow)); i++) {
			eval("zk.Widget.$('$lb').ebody.scrollTop = 1e6");
			sleep(500);
			waitResponse();
		}
		assertEquals("New item", getEval(lastRow), "the last row after scrolling to the end");
	}
}
