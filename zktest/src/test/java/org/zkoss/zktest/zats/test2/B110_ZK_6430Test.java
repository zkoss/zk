/* B110_ZK_6430Test.java

		Purpose:

		Description:

		History:
				Fri Dec 18 15:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6430Test extends WebDriverTestCase {
	@Test
	public void tabBarAndPanelsShareOneOutline() {
		connect();
		assertAll(
				() -> assertEquals("1/1/1/1", borders("top", ""), "top: tabbox outline"),
				() -> assertEquals("0/0/0/0", borders("top", " > .z-tabpanels"), "top: tabpanels frame"),
				() -> assertEquals("0/0/1/0", borders("top", " > .z-tabs"), "top: tab bar divider"),
				() -> assertEquals("1/1/1/1", borders("bottom", ""), "bottom: tabbox outline"),
				() -> assertEquals("0/0/0/0", borders("bottom", " > .z-tabpanels"), "bottom: tabpanels frame"),
				() -> assertEquals("1/1/1/1", borders("left", ""), "left: tabbox outline"),
				() -> assertEquals("0/0/0/0", borders("left", " > .z-tabpanels"), "left: tabpanels frame"),
				() -> assertEquals("1/1/1/1", borders("right", ""), "right: tabbox outline"),
				() -> assertEquals("0/0/0/0", borders("right", " > .z-tabpanels"), "right: tabpanels frame"));
	}

	private String borders(String id, String child) {
		return getEval("(function(){var n=zk.$('$" + id + "').$n(),e=" + (child.isEmpty() ? "n" : "n.querySelector(':scope" + child + "')")
				+ ",s=getComputedStyle(e);return ['top','right','bottom','left'].map(function(d){return parseFloat(s['border-'+d+'-width'])}).join('/')})()");
	}
}
