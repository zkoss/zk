/* B110_ZK_6443_ToolbarRemoveFocusedLastChildTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_ToolbarRemoveFocusedLastChildTest extends WebDriverTestCase {
	@Test
	public void lastButtonRemovesItself() {
		connect();
		waitResponse();
		click(jq("$btn2"));
		waitResponse();
		assertTrue(jq("$btn2").is(":focus"), "a click must leave the focus on a toolbarbutton");
		click(jq("$btn"));
		waitResponse();
		assertFalse(jq("$btn").exists(), "the button must be gone");
		assertFalse(jq(".z-error").exists(), "no error message is expected: " + jq(".z-error").text());
	}

	@Test
	public void focusedLastButtonIsRemoved() {
		connect();
		waitResponse();
		assertEquals("removed", getEval("(function () { var tb = zk.Widget.$('$tb2'), btn = zk.Widget.$('$btn2');"
				+ "btn.$n().focus(); if (!jq(btn.$n()).is(':focus')) return 'the button did not get the focus';"
				+ "try { tb.removeChild(btn); return 'removed'; } catch (e) { return '' + e; } })()"));
	}
}
