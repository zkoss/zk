/* B110_ZK_6443_ChipCloseLabelDollarTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 21:00:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_ChipCloseLabelDollarTest extends WebDriverTestCase {
	private String closeButtonName(String id) {
		return getEval("'' + zk.Widget.$('$" + id + "').$n('close').getAttribute('aria-label')");
	}

	@Test
	public void closeButtonNamesTheChip() {
		connect();
		waitResponse();
		assertTrue(jq("$chip").text().contains("A$&B"), "the chip must show its label");
		String name = closeButtonName("chip");
		assertTrue(name.contains("A$&B"), "the close button is named: " + name);
	}

	@Test
	public void closeButtonNamesTheRenamedChip() {
		connect();
		waitResponse();
		String name = closeButtonName("chip2");
		assertTrue(name.contains("plain"), "za11y names the close button after the chip: " + name);
		click(jq("$rename"));
		waitResponse();
		assertTrue(jq("$chip2").text().contains("Cost $$5"), "the chip must show its new label");
		name = closeButtonName("chip2");
		assertTrue(name.contains("Cost $$5"), "the close button is named: " + name);
	}
}
