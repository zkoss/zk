/* B110_ZK_6367_TabletTest.java

		Purpose:

		Description:

		History:
				Tue Dec 08 11:13:23 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.zktest.zats.TabletWebDriverTestCase;

public class B110_ZK_6367_TabletTest extends TabletWebDriverTestCase {
	@Test
	public void test() {
		connect("/test2/B110-ZK-6367.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
		for (String grid : new String[] {"comfortable", "compact", "nested"}) {
			assertEquals("8px", getEval("getComputedStyle(jq('$" + grid + " .z-paging')[0]).paddingTop"), grid);
			assertEquals("8px", getEval("getComputedStyle(jq('$" + grid + " .z-paging')[0]).paddingBottom"), grid);
		}
	}
}
