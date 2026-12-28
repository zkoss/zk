/* B110_ZK_6441_MailtoFrameRemovedAtOnceTest.java

		Purpose:

		Description:

		History:
				Sat Dec 26 17:23:49 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_MailtoFrameRemovedAtOnceTest extends WebDriverTestCase {
	// the observer runs once the click has been handled: a frame removed in the handler is gone by then
	private void watchMailtoFrame() {
		eval("(function () { window.b110z15 = [];"
				+ " new MutationObserver(function (records) {"
				+ " records.forEach(function (r) { r.addedNodes.forEach(function (n) {"
				+ " if (n.id == 'mailtoFrame')"
				+ " window.b110z15.push(n.isConnected ? 'kept' : 'removed at once');"
				+ " }); }); }).observe(document.body, {childList: true}); })()");
	}

	private String framesLeft() {
		return getEval("'' + document.querySelectorAll('iframe[id=mailtoFrame]').length");
	}

	private void clickAndCheck(String selector) {
		connect();
		waitResponse();
		watchMailtoFrame();
		click(jq(selector));
		waitResponse();
		// only Chrome needs the frame for a moment
		assertEquals(getEval("zk.chrome ? 'kept' : 'removed at once'"), getEval("window.b110z15.join(' | ')"));
		sleep(500);
		assertEquals("0", framesLeft(), "the frame is removed afterwards");
	}

	@Test
	public void button() {
		clickAndCheck("$btn");
	}

	@Test
	public void toolbarbutton() {
		clickAndCheck("$tbtn");
	}

	@Test
	public void menuitem() {
		clickAndCheck("$item");
	}

	@Test
	public void twoClicksInARowLeaveNoFrame() {
		connect();
		waitResponse();
		watchMailtoFrame();
		for (String id : new String[] {"btn", "tbtn", "item"}) {
			// a topmost menuitem takes a click on its anchor only
			eval("(function () { window.b110z15 = []; var w = zk.Widget.$('$" + id + "'),"
					+ " n = w.$n('a') || w.$n(); n.click(); n.click(); })()");
			sleep(500);
			assertEquals("2", getEval("'' + window.b110z15.length"), id + ": each click asks for the mail");
			assertEquals("0", framesLeft(), id + ": no frame is left");
		}
	}
}
