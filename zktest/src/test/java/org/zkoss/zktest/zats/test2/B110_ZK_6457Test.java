/* B110_ZK_6457Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 00:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6457Test extends WebDriverTestCase {
	@Test
	public void testAutodisable() {
		connect();

		for (String type : new String[] {"btn", "tb", "a", "cb", "mi"}) {
			for (boolean keep : new boolean[] {true, false}) {
				String id = type + (keep ? "Off" : "On");
				getActions().click(toElement(jq("cb".equals(type) ? "$" + id + " input" : "$" + id))).perform();
				assertDisabled(true, type, id); // the response is still pending
				waitResponse();
				// Checkbox uses onCheck (no onClick), so an 800 ms timer re-enables it, not the response
				if ("cb".equals(type) && !keep) {
					new WebDriverWait(driver, Duration.ofSeconds(5)).withMessage(id + " is enabled again")
							.until(d -> !isDisabled(id));
					assertDisabled(true, type, "cbOff"); // its own timer has fired by now
				}
				assertDisabled(keep, type, id);
			}
		}
	}

	@Test
	public void testHrefOpensNewWindow() {
		connect();
		String main = driver.getWindowHandle();

		for (String id : new String[] {"btnHref", "tbHref"}) {
			getActions().click(toElement(jq("$" + id))).perform();
			new WebDriverWait(driver, Duration.ofSeconds(5)).withMessage(id + " opens a new window")
					.until(d -> d.getWindowHandles().size() == 2);
			List<String> handles = new ArrayList<>(driver.getWindowHandles());
			handles.remove(main);
			driver.switchTo().window(handles.get(0)).close();
			driver.switchTo().window(main);
		}
	}

	private void assertDisabled(boolean expected, String type, String id) {
		assertEquals(expected, isDisabled(id), id + ": widget");
		boolean dom = "mi".equals(type) ? jq("$" + id).hasClass("z-menuitem-disabled")
				: jq("cb".equals(type) ? "$" + id + " input" : "$" + id).is("[disabled]");
		assertEquals(expected, dom, id + ": DOM");
	}

	private boolean isDisabled(String id) {
		return Boolean.parseBoolean(getEval("zk.Widget.$('$" + id + "').isDisabled()"));
	}
}
