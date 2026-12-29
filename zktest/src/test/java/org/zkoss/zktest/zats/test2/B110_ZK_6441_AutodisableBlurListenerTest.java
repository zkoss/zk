/* B110_ZK_6441_AutodisableBlurListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:40:22 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_AutodisableBlurListenerTest extends WebDriverTestCase {
	private void clickA() {
		connect();
		waitResponse();
		assertEquals("true", getEval("'' + !!zk.chrome"), "the listener is only touched in Chrome");
		click(jq("$a"));
		waitResponse();
		assertEquals("clicked", jq("$clicks").text());
		assertEquals("false", getEval("'' + zk.Widget.$('$b').isDisabled()"), "b is enabled again");
	}

	@Test
	public void clickedButtonStillFiresOnBlur() {
		clickA();
		click(jq("$other"));
		waitResponse();
		assertEquals("1", jq("$aBlur").text());
	}

	@Test
	public void autodisabledButtonFiresOnBlurOnce() {
		clickA();
		click(jq("$b"));
		waitResponse();
		click(jq("$other"));
		waitResponse();
		assertEquals("1", jq("$bBlur").text());
	}

	@Test
	public void redrawnButtonFiresOnBlurOnce() {
		clickThenLeave("redrawn");
		assertEquals("1", jq("$redrawnBlur").text());
	}

	@Test
	public void renamedToolbarbuttonFiresOnBlurOnce() {
		clickThenLeave("tb");
		assertEquals("renamed", jq("$tb").text().trim());
		assertEquals("1", jq("$tbBlur").text());
	}

	private void clickThenLeave(String id) {
		connect();
		waitResponse();
		click(jq("$" + id));
		waitResponse();
		eval("zk.Widget.$('$" + id + "').$n().focus()");
		click(jq("$other"));
		waitResponse();
	}

	@Test
	public void focusReturnsToThePermanentlyDisabledOpener() {
		connect();
		waitResponse();
		click(jq("$opener"));
		waitResponse();
		assertEquals("true", getEval("'' + zk.Widget.$('$opener').isDisabled()"));
		click(jq("$close"));
		waitResponse();
		sleep(500);
		assertEquals("opener", getEval("(zk.Widget.$(document.activeElement) || {}).id || 'none'"));
	}
}
