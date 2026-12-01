/* B96_ZK_5042Test.java

	Purpose:
		
	Description:
		
	History:
		10:18 AM 2021/11/16, Created by jumperchen

Copyright (C) 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

/**
 * @author jumperchen
 */
public class B96_ZK_5042Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();

		Assertions.assertEquals(0, jq(".z-tree-line").length());

		int scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight);
		waitResponse();

		click(jq("@button:contains(expand)"));
		waitResponse();

		scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight/2);

		waitResponse();

		Assertions.assertTrue(100 < jq(".z-tree-line").length());

		click(jq("@button:contains(collapse)"));
		waitResponse();
		Assertions.assertEquals(0, jq(".z-tree-line").length());
	}

	@Test
	public void test2() {
		connect();

		Assertions.assertEquals(0, jq(".z-tree-line").length());

		click(jq("@button:contains(expand)"));
		waitResponse();

		int scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight/2);
		waitResponse();

		Assertions.assertTrue(100 < jq(".z-tree-line").length());

		click(jq("@button:contains(collapse)"));
		waitResponse();
		Assertions.assertEquals(0, jq(".z-tree-line").length());
	}

	@Test
	public void test3() {
		connect();

		Assertions.assertEquals(0, jq(".z-tree-line").length());

		click(jq("@button:contains(expand)"));
		waitResponse();

		int scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight);
		waitResponse();

		Assertions.assertTrue(100 < jq(".z-tree-line").length());

		click(jq("@button:contains(collapse)"));
		waitResponse();
		Assertions.assertEquals(0, jq(".z-tree-line").length());
	}

	@Test
	public void test4() {
		connect();

		Assertions.assertEquals(0, jq(".z-tree-line").length());

		click(jq("@button:contains(expand)"));
		waitResponse();

		int scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight);
		waitResponse();

		Assertions.assertTrue(100 < jq(".z-tree-line").length());

		click(jq("@button:contains(collapse)"));
		waitResponse();
		Assertions.assertEquals(0, jq(".z-tree-line").length());

		click(jq("@button:contains(expand)"));
		waitResponse();

		scrollHeight = Integer.parseInt(jq(".z-tree-body").toElement().get("scrollHeight"));
		jq(".z-tree-body").scrollTop(scrollHeight);
		waitResponse();

		Assertions.assertEquals(100, jq(".z-tree-line").length());

		click(jq("@button:contains(collapse)"));
		waitResponse();
		Assertions.assertEquals(0, jq(".z-tree-line").length());
	}
}
