/* B110_ZK_6404Test.java

	Purpose:

	Description:

	History:
		Thu Dec 24 15:14:06 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;
import org.openqa.selenium.chrome.ChromeDriver;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6404Test extends WebDriverTestCase {
	private static final String TIMEBOX = ".z-datebox-popup:visible .z-timebox-input";

	@Test
	public void testEnter() {
		openPopup("$db");
		String shown = retypeShownHour();
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
		assertCommitted(shown);
	}

	@Test
	public void testClickOutside() {
		openPopup("$db");
		String shown = retypeShownHour();
		click(jq("body"));
		waitResponse();
		assertCommitted(shown);
	}

	@Test
	public void testClickOutsideWithoutTyping() {
		openPopup("$db");
		click(jq(TIMEBOX));
		waitResponse();
		click(jq("body"));
		waitResponse();
		assertFalse(jq(".z-datebox-popup:visible").exists());
		assertEquals("", jq("$db").find(".z-datebox-input").val());
		assertEquals("0", jq("$changes").val());
	}

	@Test
	public void testEraseAndStepBack() {
		openPopup("$fixed");
		click(jq(TIMEBOX));
		waitResponse();
		setCursorPosition(jq(TIMEBOX), 2);
		getActions().sendKeys(Keys.BACK_SPACE, Keys.ARROW_UP).perform();
		waitResponse();
		assertEquals("01:15", jq(TIMEBOX).val());
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
		assertEquals("2026/01/02 01:15", jq("$fixed").find(".z-datebox-input").val());
	}

	@Test
	public void testClickAfterClearing() {
		openPopup("$db");
		click(jq(TIMEBOX));
		waitResponse();
		setCursorPosition(jq(TIMEBOX), 0);
		getActions().sendKeys("0305").perform();
		waitResponse();
		click(jq("$db").find(".z-datebox-input"));
		waitResponse();
		assertTrue(jq("$db").find(".z-datebox-input").val().endsWith(" 03:05"));
		selectAll();
		getActions().sendKeys(Keys.BACK_SPACE).perform();
		waitResponse();
		click(jq(TIMEBOX));
		waitResponse();
		click(jq("body"));
		waitResponse();
		assertEquals("", jq("$db").find(".z-datebox-input").val());
	}

	@Test
	public void testPasteSameTime() {
		connect();
		JQuery input = jq("$tb").find(".z-timebox-input");
		click(input);
		waitResponse();
		selectAll();
		copy();
		paste();
		blur(input);
		waitResponse();
		assertEquals("00:00", input.val());
	}

	@Test
	public void testInputMethodCharacter() {
		connect();
		JQuery input = jq("$tb").find(".z-timebox-input");
		click(input);
		waitResponse();
		((ChromeDriver) driver).executeCdpCommand("Input.imeSetComposition",
				Map.of("text", "\u3105", "selectionStart", 1, "selectionEnd", 1));
		waitResponse();
		assertTrue(input.val().contains("\u3105"));
		blur(input);
		waitResponse();
		assertEquals("", input.val());
	}

	@Test
	public void testEraseWithUnformater() {
		connect();
		click(jq("$unformater"));
		waitResponse();
		JQuery input = jq("$tb2").find(".z-timebox-input");
		assertEquals("01:15", input.val());
		click(input);
		waitResponse();
		getActions().sendKeys(Keys.END, Keys.BACK_SPACE, Keys.BACK_SPACE, Keys.BACK_SPACE, Keys.BACK_SPACE,
				Keys.BACK_SPACE).perform();
		blur(input);
		waitResponse();
		assertEquals("", input.val());
	}

	@Test
	public void testRetypeWithUnformater() {
		connect();
		click(jq("$unformater"));
		waitResponse();
		click(jq("$db").find(".z-datebox-button"));
		waitResponse();
		String shown = jq(TIMEBOX).val();
		click(jq(TIMEBOX));
		waitResponse();
		selectAll();
		getActions().sendKeys(shown, Keys.ENTER).perform();
		waitResponse();
		assertCommitted(shown);
	}

	private void openPopup(String datebox) {
		connect();
		click(jq(datebox).find(".z-datebox-button"));
		waitResponse();
		assertTrue(jq(".z-datebox-popup:visible").exists());
	}

	private String retypeShownHour() {
		String shown = jq(TIMEBOX).val();
		click(jq(TIMEBOX));
		waitResponse();
		setCursorPosition(jq(TIMEBOX), 0);
		getActions().sendKeys(shown.substring(0, 2)).perform();
		waitResponse();
		assertEquals(shown, jq(TIMEBOX).val());
		return shown;
	}

	private void assertCommitted(String time) {
		assertFalse(jq(".z-datebox-popup:visible").exists());
		String value = jq("$db").find(".z-datebox-input").val();
		assertTrue(value.endsWith(" " + time), "should end with " + time + " but was \"" + value + "\"");
		assertEquals("1", jq("$changes").val());
	}
}
