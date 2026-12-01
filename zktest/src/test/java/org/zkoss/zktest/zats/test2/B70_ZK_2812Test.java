package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B70_ZK_2812Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		assertFalse(jq(".z-notification").exists());
		click(jq(".z-group-icon").eq(0));
		waitResponse();
		assertTrue(jq(".z-notification").exists());
		click(jq(".z-group-icon").eq(0));
		waitResponse();
		assertTrue(jq(".z-notification").exists());
		click(jq(".z-group-icon").eq(1));
		waitResponse();
		assertTrue(jq(".z-notification").exists());
		click(jq(".z-group-icon").eq(1));
		waitResponse();
		assertTrue(jq(".z-notification").exists());
	}
}
