/* B110_ZK_6441_ToolbarbuttonAnchorFocusListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:55:41 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_ToolbarbuttonAnchorFocusListenerTest extends WebDriverTestCase {
	private void enableThenFocusAndBlur(String id) {
		connect();
		waitResponse();
		click(jq("$enable"));
		waitResponse();
		assertEquals("false", getEval("'' + zk.Widget.$('$" + id + "').isDisabled()"));
		click(jq("$" + id));
		waitResponse();
		assertEquals("true", getEval("'' + (document.activeElement === zk.Widget.$('$" + id + "').$n())"),
				"the click gives it the focus");
		click(jq("$other"));
		waitResponse();
	}

	@Test
	public void toolbarbuttonEnabledLater() {
		enableThenFocusAndBlur("tb");
		assertEquals("focus 1, blur 1", "focus " + jq("$tbFocus").text() + ", blur " + jq("$tbBlur").text());
	}

	@Test
	public void anchorEnabledLater() {
		enableThenFocusAndBlur("anchor");
		assertEquals("focus 1, blur 1", "focus " + jq("$aFocus").text() + ", blur " + jq("$aBlur").text());
	}
}
