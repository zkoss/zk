/* B110_ZK_6442_ChosenboxStateAfterRerenderTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:10:00 CST 2026, Created by jumperchen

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

public class B110_ZK_6442_ChosenboxStateAfterRerenderTest extends WebDriverTestCase {
	private static final String CHOSENBOX = "zk.Widget.$('$cb')";

	@Test
	public void listIsShownAfterRedraw() {
		connect();
		waitResponse();
		redrawChosenbox();

		click(jq("$cb"));
		waitResponse(true);
		sleep(500);
		assertEquals("350px", getEval(CHOSENBOX + ".$n('pp').style.maxHeight"));
		assertTrue(Integer.parseInt(getEval(CHOSENBOX + ".$n('pp').offsetHeight")) > 50);
	}

	@Test
	public void separatorKeySelectsAfterRedraw() {
		connect();
		waitResponse();
		redrawChosenbox();

		click(jq("$cb"));
		waitResponse();
		getActions().sendKeys(Keys.DOWN).perform();
		waitResponse();
		getActions().sendKeys(",").perform();
		waitResponse();
		assertNotEquals(",", jq("$cb input").val());
		assertEquals(1, jq(".z-chosenbox-item").length());
	}

	@Test
	public void separatorCanBeSetAfterRedraw() {
		connect();
		waitResponse();
		redrawChosenbox();

		click(jq("$dot"));
		waitResponse();
		assertFalse(jq(".z-error").exists());
		assertEquals("46", getEval("'' + " + CHOSENBOX + "._separatorCode"));
	}

	// a caption added to the groupbox makes it redraw, which unbinds and binds the chosenbox widget
	private void redrawChosenbox() {
		eval(CHOSENBOX + ".$n().b110E6 = true");
		click(jq("$caption"));
		waitResponse();
		assertTrue(jq("@caption").exists());
		assertEquals("undefined", getEval("typeof " + CHOSENBOX + ".$n().b110E6"));
	}
}
