/* B110_ZK_6443_TouchRodListboxHiddenPadsTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 21:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6443_TouchRodListboxHiddenPadsTest extends WebDriverTestCase {
	private static final String LAST_ROW = "zk.Widget.$('$lb').lastItem.getLabel()";

	@Test
	public void rowsLoadAfterTheModelChangedWhileHidden() {
		connect();
		waitResponse();
		String firstLoad = "'' + zk.Widget.$('$lb')._firstLoad";
		for (int i = 0; i < 50 && !"false".equals(getEval(firstLoad)); i++)
			sleep(100);
		click(jq("$hide"));
		waitResponse();
		click(jq("$add"));
		waitResponse();
		click(jq("$show"));
		waitResponse();
		for (int i = 0; i < 20 && !"New item".equals(getEval(LAST_ROW)); i++) {
			eval("zk.Widget.$('$lb').ebody.scrollTop = 1e6");
			sleep(500);
			waitResponse();
		}
		assertEquals("New item", getEval(LAST_ROW), "the last row after scrolling to the end");
	}
}
