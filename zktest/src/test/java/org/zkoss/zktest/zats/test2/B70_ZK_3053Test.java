/* B70_ZK_3053Test.java

	Purpose:
		
	Description:
		
	History:
		Mon Apr 08 14:40:52 CST 2019, Created by rudyhuang

Copyright (C) 2019 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B70_ZK_3053Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();

		click(jq("@button"));
		// the page sends its last request 2700 ms after the click, and the processing bar shows zk.procDelay (900 ms) after one
		sleep(3600);
		waitResponse();

		Assertions.assertFalse(isZKLogAvailable());
	}
}
