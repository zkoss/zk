/* B110_ZK_6441_LayoutregionUnbindListenersTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:52:10 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_LayoutregionUnbindListenersTest extends WebDriverTestCase {
	private String documentClickListenersOfWest() {
		return getEval("(function (w) { return '' + jq.grep((jq._data(document, 'events') || {}).click || [],"
				+ " function (h) { return h.handler === w.proxy(w._docClick); }).length; })(window.b110z10west)");
	}

	@Test
	public void detachedSlidRegionLeavesNoDocumentClickListener() {
		connect();
		waitResponse();
		eval("window.b110z10west = zk.Widget.$('$west')");
		assertEquals("0", documentClickListenersOfWest());

		click(jq("$slide"));
		waitResponse(true);
		sleep(500);
		assertEquals("1", documentClickListenersOfWest(), "the slid region listens to a click on the document");

		// the button is inside the region, so the click does not slide it back
		click(jq("$detachWest"));
		waitResponse();
		assertEquals("false", getEval("'' + !!window.b110z10west.desktop"), "the west region is detached");
		assertEquals("0", documentClickListenersOfWest());
	}

	@Test
	public void detachedAutoscrollRegionIsNotCalledAfterAResponse() {
		connect();
		waitResponse();
		eval("window.b110z10east = zk.Widget.$('$east')");
		eval("window.b110z10calls = 0");

		click(jq("$autoscroll"));
		waitResponse();
		assertEquals("true", getEval("'' + window.b110z10east.isAutoscroll()"));
		click(jq("$detachEast"));
		waitResponse();
		sleep(300);
		assertEquals("false", getEval("'' + !!window.b110z10east.desktop"), "the east region is detached");

		// the watch looks the method up by name at each call
		eval("window.b110z10east.onResponse = function () { window.b110z10calls++; }");
		click(jq("$ping"));
		waitResponse();
		sleep(300);
		assertEquals("pong", jq("$pong").text());
		assertEquals("0", getEval("'' + window.b110z10calls"));
	}

	@Test
	public void redrawnAutoscrollRegionIsStillCalledAfterAResponse() {
		connect();
		waitResponse();
		eval("window.b110z10east = zk.Widget.$('$east')");
		eval("window.b110z10calls = 0");

		click(jq("$autoscroll"));
		waitResponse();
		// a new title redraws the region
		click(jq("$retitleEast"));
		waitResponse();
		sleep(300);
		assertEquals("East 2", getEval("window.b110z10east.getTitle()"));
		assertEquals("true", getEval("'' + !!window.b110z10east.desktop"), "the east region is still attached");

		eval("window.b110z10east.onResponse = function () { window.b110z10calls++; }");
		click(jq("$ping"));
		waitResponse();
		sleep(300);
		assertEquals("pong", jq("$pong").text());
		assertNotEquals("0", getEval("'' + window.b110z10calls"), "the redrawn region is called after a response");
	}

	@Test
	public void redrawnSlidRegionOpensByItsExpandButton() {
		connect();
		waitResponse();
		click(jq("$slide"));
		waitResponse(true);
		sleep(500);

		// the button is inside the region, so the click does not slide it back; a new title redraws the region
		click(jq("$retitle"));
		waitResponse();
		sleep(500);
		assertEquals("West 2", getEval("zk.Widget.$('$west').getTitle()"));
		assertEquals("false", getEval("'' + zk.Widget.$('$west').isOpen()"), "the redrawn region is collapsed");

		click(jq(widget("$west").$n("btned")));
		waitResponse(true);
		sleep(500);
		assertEquals("true", getEval("'' + zk.Widget.$('$west').isOpen()"), "the expand button opens the region");
	}

	@Test
	public void redrawnSlidRegionSlidesOutAgainByItsBar() {
		connect();
		waitResponse();
		click(jq("$slide"));
		waitResponse(true);
		sleep(500);
		click(jq("$retitle"));
		waitResponse();
		sleep(500);

		// the first click ends the slide state that the redraw left on, the second one slides the region out
		click(jq(widget("$west").$n("colled")));
		waitResponse(true);
		sleep(800);
		click(jq(widget("$west").$n("colled")));
		waitResponse(true);
		sleep(800);
		assertEquals("true", getEval("'' + jq(zk.Widget.$('$west').$n('real')).is(':visible')"), "the region slid out");
	}
}
