/* F110_ZK_6464_G3_SliderMarksTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:47:09 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G3_SliderMarksTest extends WebDriverTestCase {
	@Test
	public void rangesliderDrawsOneDotFirstInEachMark() {
		open();
		assertThroughRedraws(
				"0:dot+label,25:dot+label,50:dot+label,75:dot+label,100:dot+label",
				"0:dot+label,50:dot+label,100:dot+label",
				"0:dot+label,50:dot+label,100:dot+label,150:dot+label,200:dot+label",
				"range", MARK_PARTS);
	}

	@Test
	public void multisliderDrawsNoDot() {
		open();
		assertThroughRedraws(
				"0:label,25:label,50:label,75:label,100:label",
				"0:label,50:label,100:label",
				"0:label,50:label,100:label,150:label,200:label",
				"multi", MARK_PARTS);
	}

	@Test
	public void rangesliderHidesMarkLabelsFromAssistiveTechnology() {
		open();

		// the NO_A11Y variant intentionally renders no aria-hidden
		if (!Boolean.parseBoolean(getEval("!!window.za11y")))
			return;

		assertThroughRedraws(
				"0:true,25:true,50:true,75:true,100:true",
				"0:true,50:true,100:true",
				"0:true,50:true,100:true,150:true,200:true",
				"range", LABEL_HIDDEN);
	}

	@Test
	public void multisliderHidesMarkLabelsFromAssistiveTechnology() {
		open();

		// the NO_A11Y variant intentionally renders no aria-hidden
		if (!Boolean.parseBoolean(getEval("!!window.za11y")))
			return;

		assertThroughRedraws(
				"0:true,25:true,50:true,75:true,100:true",
				"0:true,50:true,100:true",
				"0:true,50:true,100:true,150:true,200:true",
				"multi", LABEL_HIDDEN);
	}

	// each mark as text:its child parts in DOM order
	private static final String MARK_PARTS = "jq.map(jq(m).children(), function (c) {"
			+ " return c.className.replace(/^z-\\w+-mark-/, ''); }).join('+')";

	// each mark as text:aria-hidden of its label
	private static final String LABEL_HIDDEN = "String(jq(m).children('[class$=-mark-label]').attr('aria-hidden'))";

	private void open() {
		connect();
		waitResponse();
	}

	// the marks as first rendered, after a new mark scale, and after a new maximum
	private void assertThroughRedraws(String initial, String rescaled, String extended, String id, String value) {
		assertEquals(initial, marks(id, value));

		click(jq("$scale"));
		waitResponse();
		assertEquals(rescaled, marks(id, value));

		click(jq("$max"));
		waitResponse();
		assertEquals(extended, marks(id, value));
	}

	private String marks(String id, String value) {
		return getEval("jq.map(jq(zk.Widget.$('$" + id + "').$n('marks')).children(), function (m) {"
				+ " return jq(m).text() + ':' + " + value + "; }).join(',')");
	}
}
