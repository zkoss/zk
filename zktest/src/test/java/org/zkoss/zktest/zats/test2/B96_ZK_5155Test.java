package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class B96_ZK_5155Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		
		openBandbox();
		assertBandboxOpen();

		clickOn(".z-paging-button.z-paging-next");
		assertBandboxOpen();

		clickOn(".z-paging-button.z-paging-previous");
		assertBandboxOpen();

		clickOn("$outerButton");
		assertBandboxClose();
	}

	void openBandbox() {
		click(jq(".z-bandbox-button"));
		waitResponse();
	}

	void clickOn(String selector) {
		click(jq(selector));
		waitResponse();
	}

	void assertBandboxOpen() {
		assertTrue(jq(".z-bandbox-open").exists());
	}

	void assertBandboxClose() {
		assertFalse(jq(".z-bandbox-open").exists());
	}
}
