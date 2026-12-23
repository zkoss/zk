/* B110_ZK_6422Test.java

	Purpose:

	Description:

	History:
		Tue Dec 22 15:21:24 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.FirefoxWebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6422Test extends FirefoxWebDriverTestCase {
	@Test
	public void test() {
		connect();
		waitResponse();
		assertCentred(jq("$odd"));
		assertCentred(jq("$even"));
	}

	private void assertCentred(JQuery window) {
		int left = (parseInt(getEval("jq.innerWidth()")) - window.outerWidth()) / 2;
		Assertions.assertEquals(left, window.offsetLeft());
	}
}
