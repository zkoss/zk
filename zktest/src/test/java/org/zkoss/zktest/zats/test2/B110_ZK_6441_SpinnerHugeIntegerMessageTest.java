/* B110_ZK_6441_SpinnerHugeIntegerMessageTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6441_SpinnerHugeIntegerMessageTest extends WebDriverTestCase {
	private static final String DIGITS = "12345678901234567890123";

	@Test
	public void hugeIntegerGetsTheSameErrorAsInIntbox() {
		connect();
		waitResponse();
		typeAndLeave(jq("$ib"));
		typeAndLeave(jq("$sp").find("input"));
		assertEquals(2, jq(".z-errorbox").length(), "both boxes must show an error");
		String intboxError = getEval("'' + zk.Widget.$('$ib').getErrorMessage()");
		assertNotEquals("undefined", intboxError);
		assertEquals(intboxError, getEval("'' + zk.Widget.$('$sp').getErrorMessage()"));
	}

	@Test
	public void parserReportsOutOfRangeAsIntboxDoes() {
		connect();
		waitResponse();
		for (String text : new String[] {DIGITS, "-" + DIGITS, "12345678901234567"}) {
			String intboxError = getEval("'' + zk.Widget.$('$ib').coerceFromString_('" + text + "').error");
			assertNotEquals("undefined", intboxError);
			assertEquals(intboxError, getEval("'' + zk.Widget.$('$sp').coerceFromString_('" + text + "').error"), text);
		}
	}

	@Test
	public void longTextWithAFractionIsNotAnInteger() {
		connect();
		waitResponse();
		// 17 characters or more: the text is not compared through zk.BigDecimal, which keeps the fraction
		for (String text : new String[] {"1.2345678901234567", "-1.2345678901234567", "12345678901234567.5"}) {
			assertEquals(getEval("zk.fmt.Text.format(msgzul.INTEGER_REQUIRED, '" + text + "')"),
					getEval("'' + zk.Widget.$('$sp').coerceFromString_('" + text + "').error"), text);
		}
	}

	private void typeAndLeave(JQuery input) {
		focus(input);
		selectAll();
		getActions().sendKeys(Keys.BACK_SPACE, DIGITS).perform();
		blur(input);
		waitResponse();
	}
}
