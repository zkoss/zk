/* F110_ZK_6464_G3_DateboxPopupStubTest.java

		Purpose:

		Description:

		History:
				Thu Dec 31 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G3_DateboxPopupStubTest extends WebDriverTestCase {
	@Test
	public void overriddenRenderFunctionRuns() {
		connect();
		waitResponse();
		assertEquals("function", getEval("typeof (zkmax.datebox_rod_ || {})._renderpp"));
		eval("function () { var o = zkmax.datebox_rod_._renderpp; window.zk6464Calls = 0;"
				+ " zkmax.datebox_rod_._renderpp = function (wgt) { window.zk6464Calls++; o(wgt); }; }()");
		assertFalse(jq(".z-calendar").exists());

		click(jq("$db").find(".z-datebox-button"));
		waitResponse();

		assertNotEquals("0", getEval("window.zk6464Calls"));
		assertTrue(jq(".z-datebox-popup .z-calendar").isVisible());
		assertNoAnyError();
	}

	@Test
	public void overriddenRedrawFunctionRuns() {
		connect();
		waitResponse();
		assertEquals("function", getEval("typeof (zkmax.datebox_rod_ || {})._redrawpp"));
		eval("function () { var o = zkmax.datebox_rod_._redrawpp; window.zk6464Calls = 0;"
				+ " zkmax.datebox_rod_._redrawpp = function (wgt, out) { window.zk6464Calls++; return o(wgt, out); }; }()");

		eval("zk.Widget.$('$db').rerender()");
		waitResponse();

		assertNotEquals("0", getEval("window.zk6464Calls"));
		assertNoAnyError();
	}
}
