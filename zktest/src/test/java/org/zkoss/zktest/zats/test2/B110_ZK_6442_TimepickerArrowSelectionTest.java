/* B110_ZK_6442_TimepickerArrowSelectionTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6442_TimepickerArrowSelectionTest extends WebDriverTestCase {
	private static final String POPUP = ".z-timepicker-popup";

	@Test
	public void upArrowStopsAtTheFirstOption() {
		connect();
		waitResponse();
		JQuery input = jq("$tp .z-timepicker-input");
		openList();
		String first = jq(".z-timepicker-option").eq(0).text();
		String second = jq(".z-timepicker-option").eq(1).text();
		assertNotEquals(first, second);

		press(Keys.ARROW_DOWN);
		press(Keys.ARROW_DOWN);
		assertEquals(second, input.val());

		press(Keys.ARROW_UP);
		assertEquals(first, input.val());
		press(Keys.ARROW_UP);
		assertEquals(first, input.val());
	}

	@Test
	public void closingAgainDoesNotSendTheOldSelection() {
		connect();
		waitResponse();
		JQuery input = jq("$tp .z-timepicker-input");
		openList();
		press(Keys.ARROW_DOWN);
		press(Keys.ARROW_DOWN);
		String selected = input.val();
		press(Keys.ENTER);
		waitResponse();
		assertFalse(jq(POPUP).isVisible());
		String changes = jq("$changes").text();
		assertTrue(changes.endsWith(selected + ";"));

		click(jq("$set"));
		waitResponse();
		String shown = input.val();
		assertNotEquals(selected, shown);

		openList();
		click(jq("$tp .z-timepicker-button"));
		waitResponse();
		assertFalse(jq(POPUP).isVisible());
		assertEquals(changes, jq("$changes").text());
		assertEquals(shown, input.val());
	}

	private void openList() {
		click(jq("$tp .z-timepicker-button"));
		waitResponse();
		assertTrue(jq(POPUP).isVisible());
	}

	private void press(Keys key) {
		getActions().sendKeys(toElement(jq("$tp .z-timepicker-input")), key).perform();
	}
}
