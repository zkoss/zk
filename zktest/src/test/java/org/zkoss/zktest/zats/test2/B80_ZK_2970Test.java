/* B80_ZK_2970Test.java

	Purpose:
		
	Description:
		
	History:
		Sat Jun  4 14:00:31 CST 2016, Created by Chris

Copyright (C)  Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

/**
 *
 * @author Chris
 */
public class B80_ZK_2970Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		click(jq(".z-textbox:eq(0)"));
		waitResponse(true);
		assertTrue(jq(".z-textbox:eq(0):focus").exists());
	}
}
