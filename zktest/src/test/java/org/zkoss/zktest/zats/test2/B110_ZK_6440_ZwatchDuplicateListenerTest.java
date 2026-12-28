/* B110_ZK_6440_ZwatchDuplicateListenerTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 15:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ZwatchDuplicateListenerTest extends WebDriverTestCase {
	@Test
	public void sameListenerIsCalledOnce() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertEquals("1", jq("$out").text());
	}

	@Test
	public void oneUnlistenRemovesTheListener() {
		connect();
		waitResponse();
		String js = "(function () { var w = zk.Widget.$('$target'), n = 0, fn = function () { n++; };"
				+ "zWatch.listen({onB110ZkK5b: [w, fn]}); zWatch.listen({onB110ZkK5b: [w, fn]});"
				+ "zWatch.unlisten({onB110ZkK5b: [w, fn]}); zWatch.fire('onB110ZkK5b');"
				+ "zWatch.unlisten({onB110ZkK5b: [w, fn]}); return '' + n; })()";
		assertEquals("0", getEval(js));
	}
}
