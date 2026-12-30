/* B95_ZK_4714Test.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 1 12:47:36 CST 2020, Created by jameschu

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B95_ZK_4714Test extends WebDriverTestCase {
	@Test
	public void test() throws Exception {
		connect();
		waitResponse();
		assertNoJSError();
		JQuery test04 = jq("@test04");
		Assertions.assertEquals("700", test04.css("font-weight"));
		Assertions.assertEquals("rgb(255, 0, 0)", test04.css("color"));
	}

	@Override
	protected int getTimeout() {
		return 20000; // the page loads four scripts one after another, 2 seconds each
	}
}
