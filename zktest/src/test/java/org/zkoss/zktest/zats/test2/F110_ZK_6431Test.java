/* F110_ZK_6431Test.java

		Purpose:

		Description:

		History:
				Fri Dec 18 15:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6431Test extends WebDriverTestCase {
	private static final String SUCCESS = "rgb(0, 125, 76)";
	private static final String WARNING = "rgb(186, 74, 0)";

	@Test
	public void successAndWarningColors() {
		connect();
		assertAll(
				() -> assertEquals(SUCCESS, style("success", "backgroundColor"), "filled success fill"),
				() -> assertEquals("rgb(255, 255, 255)", style("success", "color"), "filled success label"),
				() -> assertEquals(SUCCESS, style("outlinedSuccess", "color"), "outlined success label"),
				() -> assertEquals(SUCCESS, style("outlinedSuccess", "borderTopColor"), "outlined success border"),
				() -> assertEquals("rgb(255, 255, 255)", style("warning", "color"), "filled warning label"),
				() -> assertEquals(WARNING, style("outlinedWarning", "color"), "outlined warning label"),
				() -> assertEquals(WARNING, style("outlinedWarning", "borderTopColor"), "outlined warning border"),
				() -> assertEquals(WARNING, style("textWarning", "color"), "text warning label"));
	}

	private String style(String id, String property) {
		return getEval("getComputedStyle(zk.$('$" + id + "').$n())." + property);
	}
}
