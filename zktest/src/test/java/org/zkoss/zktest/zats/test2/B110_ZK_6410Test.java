/* B110_ZK_6410Test.java

		Purpose:

		Description:

		History:
				Mon Dec 14 15:15:29 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.test.webdriver.WebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6410Test extends WebDriverTestCase {
	@Override
	protected ChromeOptions getWebDriverOptions() {
		return super.getWebDriverOptions()
				.setExperimentalOption("mobileEmulation", Collections.singletonMap("deviceName", "Pixel 9"));
	}

	@Test
	public void test() {
		connect();
		getActions().moveToElement(toElement(jq("$plus"))).click().click().perform();
		waitResponse();
		assertEquals("2", jq("$count").text());
	}
}
