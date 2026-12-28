/* B110_ZK_6442_MultisliderRangeChangeTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_MultisliderRangeChangeTest extends WebDriverTestCase {
	@Test
	public void buttonsFollowANewMaximum() {
		connect();
		waitResponse();
		assertEquals("20,60", buttonPositions());

		click(jq("$max"));
		waitResponse();
		assertEquals("10,30", buttonPositions());
	}

	@Test
	public void buttonsFollowANewMinimum() {
		connect();
		waitResponse();
		assertEquals("20,60", buttonPositions());

		click(jq("$min"));
		waitResponse();
		assertEquals("0,50", buttonPositions());
	}

	@Test
	public void marksAreDrawnOnceWhenBound() {
		connect();
		waitResponse();
		assertEquals("1", getEval("(function () {"
				+ " var n = 0, proto = zkmax.slider.Multislider.prototype, draw = proto.redrawMarks_;"
				+ " proto.redrawMarks_ = function () { n++; return draw.apply(this, arguments); };"
				+ " try { zk.Widget.$('$multi').rerender(-1); } finally { proto.redrawMarks_ = draw; }"
				+ " return '' + n; })()"));
	}

	// the positions of the start and the end button, in percent of the track
	private String buttonPositions() {
		return getEval("(function (w) { return Math.round(parseFloat(w.$n('start-btn').style.left)) + ','"
				+ " + Math.round(parseFloat(w.$n('end-btn').style.left)); })(zk.Widget.$('$btns'))");
	}
}
