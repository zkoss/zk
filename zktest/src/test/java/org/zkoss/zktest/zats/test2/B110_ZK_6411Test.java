/* B110_ZK_6411Test.java

	Purpose:

	Description:

	History:
		Mon Dec 28 16:55:00 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6411Test extends WebDriverTestCase {
	private String log = "log:";

	@Test
	public void test() {
		connect();
		clickAndWait("$sbx");
		assertLogAdded("sbx.onFocus");
		clickAndWait("$sbx option:eq(1)");
		assertLogAdded("sbx.onSelect");
		clickAndWait("$leave");
		assertLogAdded("sbx.onBlur");

		clickAndWait("$sbx");
		clickAndWait("$tbx");
		assertLogAdded("sbx.onFocus sbx.onBlur tbx.onFocus");

		clickAndWait("$empty");
		assertLogAdded("empty.onFocus empty.onClick");
		clickAndWait("$leave");
		assertLogAdded("empty.onBlur");

		clickAndWait("$lbx");
		assertLogAdded("lbx.onFocus");
		clickAndWait("$lbx option:eq(1)");
		assertLogAdded("lbx.onSelect");
		clickAndWait("$leave");
		clickAndWait("$lbx");
		clickAndWait("$leave");
		assertLogAdded("lbx.onFocus");

		eval("zk.Widget.$('$sbx').focus()");
		waitResponse();
		assertLogAdded("sbx.onFocus");
		sendKeysAndWait(Keys.SPACE);
		sendKeysAndWait(Keys.ESCAPE);
		sendKeysAndWait(Keys.TAB);
		assertLogAdded("sbx.onBlur empty.onFocus");
	}

	private void clickAndWait(String selector) {
		// WebElement.click() on an <option> selects it by script and leaves the list open
		clickAt(jq(selector), 0, 0);
		waitResponse(true);
	}

	private void sendKeysAndWait(Keys key) {
		getActions().sendKeys(key).perform();
		waitResponse(true);
	}

	private void assertLogAdded(String events) {
		log += " " + events;
		Assertions.assertEquals(log, jq("$msg").text());
		assertNoJSError();
	}
}
