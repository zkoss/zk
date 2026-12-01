package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B80_ZK_2906Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		JQuery cb = jq(".z-chosenbox-input");
		click(cb);
		waitResponse(true);

		focus(cb);
		sendKeys(cb, "'`&<>\"");
		blur(cb);
		waitResponse(true);

		String itemText = jq(".z-chosenbox-empty span").text();
		assertEquals("Create new contact ''`&<>\"'", itemText, "expecting '`&<>\", got: " + itemText);
	}
}
