/* B110_ZK_6441_CombobuttonUnbindOpenPopupTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_CombobuttonUnbindOpenPopupTest extends WebDriverTestCase {
	@Test
	public void serverRemovesTheOpenCombobutton() {
		connect();
		waitResponse();
		click(jq("$cb1").find(".z-combobutton-button"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "error box: " + jq(".z-error").text());
		assertFalse(jq("$host1").find(".z-combobutton").exists());
	}

	@Test
	public void parentIsRedrawnWhileTheMenuIsOpen() {
		connect();
		waitResponse();
		click(jq("$cb2").find(".z-combobutton-button"));
		waitResponse();
		assertEquals("true", getEval("'' + zk.Widget.$('$cb2').isOpen()"));
		assertEquals("redrawn", getEval("(function () { try { zk.Widget.$('$host2').rerender(-1); }"
				+ " catch (e) { return 'error: ' + e; } return 'redrawn'; })()"));
		assertEquals("false", getEval("'' + zk.Widget.$('$cb2').isOpen()"));
		click(jq("$cb2").find(".z-combobutton-button"));
		waitResponse();
		assertEquals("true", getEval("'' + zk.Widget.$('$cb2').isOpen()"));
		assertFalse(jq(".z-error").exists(), "error box: " + jq(".z-error").text());
	}

	@Test
	public void menubarIsRedrawnWhileItsMenuIsOpen() {
		connect();
		waitResponse();
		for (int i = 0; i < 2; i++) {
			click(jq("$menu").find("a").eq(0));
			waitResponse();
			assertFalse(jq(".z-error").exists(), "error box: " + jq(".z-error").text());
			assertEquals("false", getEval("'' + zk.Widget.$('$menu').menupopup.isOpen()"));
			assertEquals("0", getEval("'' + (zul.menu._nOpen || 0)"), "no menupopup is counted as open");
		}
	}

	@Test
	public void serverRedrawsTheParentOfAFlexCombobutton() {
		connect();
		waitResponse();
		click(jq("$cb3").find(".z-combobutton-button"));
		waitResponse();
		click(jq("$redraw"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "error box: " + jq(".z-error").text());
		assertEquals("false", getEval("'' + zk.Widget.$('$cb3').isOpen()"));
		assertEquals("true", getEval("'' + (jq('$cb3').outerWidth() > 300)"), "the combobutton fills its parent");
	}

	@Test
	public void rootWidgetOfANativePageKeepsItsVflex() {
		connect("/test2/B110-ZK-6441-CombobuttonUnbindOpenPopup-native.zul");
		waitResponse();
		int height = jq("$fill").outerHeight();
		assertTrue(height > 300, "the block fills the body, its height is " + height);
	}
}
