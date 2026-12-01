package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B70_ZK_2664Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		click(jq("button").eq(1));
		waitResponse();
		assertFalse(jq("input").eq(0).is(":focus"));
	}
}
