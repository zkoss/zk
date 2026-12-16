/* F110_ZK_6365_TabletTest.java

		Purpose:

		Description:

		History:
				Wed Dec 16 12:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.zkoss.zktest.zats.test2.F110_ZK_6365Test.assertConcentric;
import static org.zkoss.zktest.zats.test2.F110_ZK_6365Test.assertPx;
import static org.zkoss.zktest.zats.test2.F110_ZK_6365Test.clearRoot;
import static org.zkoss.zktest.zats.test2.F110_ZK_6365Test.measure;
import static org.zkoss.zktest.zats.test2.F110_ZK_6365Test.setRoot;

import java.util.Map;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.zkoss.zktest.zats.TabletWebDriverTestCase;

public class F110_ZK_6365_TabletTest extends TabletWebDriverTestCase {
	@BeforeEach
	public void marbleOnly() {
		Assumptions.assumeFalse("iceblue".equals(System.getProperty("zktest.theme")),
				"this asserts Marble's tablet checkbox geometry");
	}

	private void open() {
		connect("/test2/F110-ZK-6365.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
	}

	@Test
	public void testDefault() {
		open();
		Map<?, ?> cb = measure(driver, "cb");
		assertPx(48, cb, "wrapH", "cb row");
		assertPx(15, cb, "marginT", "cb");
		assertPx(44, cb, "ringW", "cb");
		assertPx(-15, cb, "ringTop", "cb");
		assertPx(0, measure(driver, "tg"), "marginT", "tg");
	}

	@Test
	public void testOverride() {
		open();
		// {size, border, margin}
		double[][] cases = {{24, 2, 12}, {16, 2, 16}, {16, 1, 16}};
		for (double[] c : cases) {
			String label = (int) c[0] + "/" + (int) c[1];
			setRoot(driver, (int) c[0] + "px", (int) c[1] + "px");
			Map<?, ?> cb = measure(driver, "cb");
			assertPx(48, cb, "wrapH", label + " row");
			assertPx(c[2], cb, "marginT", label);
			assertPx(44, cb, "ringW", label);
			assertPx((c[0] - 2 * c[1] - 44) / 2, cb, "ringTop", label);
			assertConcentric(cb, label);
			clearRoot(driver);
		}
	}
}
