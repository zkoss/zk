/* B110_ZK_6442_SliderMarksFilteredByLabelTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_SliderMarksFilteredByLabelTest extends WebDriverTestCase {
	@Test
	public void rangesliderKeepsMarksByTheirValue() {
		connect();
		waitResponse();
		assertEquals("1@40,High@90", marks("range"));
	}

	@Test
	public void multisliderKeepsMarksByTheirValue() {
		connect();
		waitResponse();
		assertEquals("1@40,High@90", marks("multi"));
	}

	// each mark as label@position, the position in percent of the track
	private String marks(String id) {
		return getEval("jq.map(jq(zk.Widget.$('$" + id + "').$n('marks')).children(), function (n) {"
				+ " return jq(n).text() + '@' + Math.round(parseFloat(n.style.left)); }).join(',')");
	}
}
