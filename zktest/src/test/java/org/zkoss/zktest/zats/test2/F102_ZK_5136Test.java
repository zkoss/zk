/* F102_ZK_5136Test.java

	Purpose:

	Description:

	History:
		Mon Mar 31 14:23:21 CST 2025, Created by jameschu

Copyright (C) 2025 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

/**
 * @author jameschu
 */
public class F102_ZK_5136Test extends WebDriverTestCase {

	@Test
	public void test() {
		connect();
		waitResponse();
		JQuery searchbox = jq(".z-searchbox");
		JQuery showBtn = jq("$showBtn");
		click(showBtn);
		waitResponse();
		assertEquals("A", getZKLog());
		closeZKLog();
		click(searchbox);
		waitResponse();
		assertTrue(jq(".z-searchbox-item").isVisible());
		JQuery searchField = jq(".z-searchbox-search");
		type(searchField, "B");
		waitResponse();
		click(showBtn);
		waitResponse();
		assertEquals("B", getZKLog());
		closeZKLog();

		click(jq("$clearBtn"));
		click(searchbox);
		waitResponse();
		assertFalse(jq(".z-searchbox-item").isVisible());
		assertEquals("", searchField.val());
		click(showBtn);
		waitResponse();
		assertEquals("", getZKLog());
		closeZKLog();

		click(jq("$changeBtn"));
		click(searchbox);
		waitResponse();
		assertTrue(jq(".z-searchbox-item").isVisible());
		click(showBtn);
		waitResponse();
		assertEquals("A", getZKLog());
	}

	@Test
	public void testMVVM() {
		connect("/test2/F102-ZK-5136-mvvm.zul");
		waitResponse();
		JQuery searchbox = jq(".z-searchbox");
		JQuery searchTextLabel = jq("$searchTextLabel");
		assertEquals("A", searchTextLabel.text());
		click(searchbox);
		waitResponse();
		assertTrue(jq(".z-searchbox-item").isVisible());
		JQuery searchField = jq(".z-searchbox-search");
		type(searchField, "B");
		waitResponse();
		assertEquals("B", searchTextLabel.text());

		click(jq("$clearBtn"));
		click(searchbox);
		waitResponse();
		assertFalse(jq(".z-searchbox-item").isVisible());
		assertEquals("", searchField.val());
		assertEquals("", searchTextLabel.text());

		click(jq("$changeBtn"));
		click(searchbox);
		waitResponse();
		assertTrue(jq(".z-searchbox-item").isVisible());
		assertEquals("A", searchTextLabel.text());
	}
}
