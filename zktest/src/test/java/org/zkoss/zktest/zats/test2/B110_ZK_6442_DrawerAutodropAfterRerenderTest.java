/* B110_ZK_6442_DrawerAutodropAfterRerenderTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:45:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_DrawerAutodropAfterRerenderTest extends WebDriverTestCase {
	private static final String IS_AUTODROP = "'' + zk.Widget.$('$dr').isAutodrop()";

	@Test
	public void autodropIsStillOnAfterRerender() {
		connect();
		waitResponse();
		assertEquals("true", getEval(IS_AUTODROP));

		click(jq("$rerender"));
		waitResponse();
		assertEquals("true", getEval(IS_AUTODROP));
	}

	@Test
	public void drawerOpensAtThePageEdgeAfterRerender() {
		connect();
		waitResponse();
		click(jq("$rerender"));
		waitResponse();
		assertFalse(jq(".z-drawer-open").exists());

		eval("document.dispatchEvent(new MouseEvent('mousemove', {bubbles: true,"
				+ " clientX: document.documentElement.clientWidth - 5, clientY: 100}))");
		waitResponse();
		assertTrue(jq(".z-drawer-open").exists(), "the drawer opens when the mouse is at the right edge");
	}
}
