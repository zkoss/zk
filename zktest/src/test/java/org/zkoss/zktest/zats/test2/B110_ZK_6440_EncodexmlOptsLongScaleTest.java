/* B110_ZK_6440_EncodexmlOptsLongScaleTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 22:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_EncodexmlOptsLongScaleTest extends WebDriverTestCase {
	@Test
	public void encodeXMLKeepsTheOptionsOfTheCaller() {
		connect();
		waitResponse();
		click(jq("$encode"));
		waitResponse();
		assertEquals("abc...|abc...|3", jq("$encoded").text());
	}

	@Test
	public void longScaleAppendsZeros() {
		connect();
		waitResponse();
		click(jq("$scale"));
		waitResponse();
		assertEquals("500|0|12", jq("$scaled").text());
	}
}
