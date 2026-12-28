/* B110_ZK_6443_AriaHiddenFalseFocusoutTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:45:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_AriaHiddenFalseFocusoutTest extends WebDriverTestCase {
	private String ariaHidden(String id) {
		return jq("$" + id).attr("aria-hidden");
	}

	@Test
	public void focusOutRestoresOnlyWhatFocusInChanged() {
		connect();
		waitResponse();
		assertEquals("false", ariaHidden("shown"), "as written in the page");
		assertEquals("true", ariaHidden("hidden"), "as written in the page");

		click(jq("$in1"));
		waitResponse();
		assertEquals("in1", getEval("zk.Widget.$(document.activeElement).id"), "the first text box must have the focus");
		click(jq("$in2"));
		waitResponse();
		assertEquals("in2", getEval("zk.Widget.$(document.activeElement).id"), "the second text box must have the focus");
		assertEquals("false", ariaHidden("shown"), "after the focus left the first text box");

		// ZK-5787: an ancestor that hides the focused element is shown while the focus is inside
		assertEquals("false", ariaHidden("hidden"), "while the focus is inside");
		click(jq("$out"));
		waitResponse();
		assertEquals("true", ariaHidden("hidden"), "after the focus left the second text box");
	}
}
