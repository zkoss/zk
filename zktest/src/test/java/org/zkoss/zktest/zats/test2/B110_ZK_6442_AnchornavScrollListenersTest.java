/* B110_ZK_6442_AnchornavScrollListenersTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_AnchornavScrollListenersTest extends WebDriverTestCase {
	private static final String BOX_A = "zk.Widget.$('$boxA').$n()";
	private static final String BOX_B = "zk.Widget.$('$boxB').$n()";

	@Test
	public void windowListenerIsRemovedWithTheAnchornav() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners("window", "nav"));

		eval("zk.Widget.$('$nav').rerender(-1)");
		assertEquals("1", scrollListeners("window", "nav"));

		click(jq("$detach"));
		waitResponse();
		assertEquals("0", scrollListeners("window", "nav"));
		assertEquals("0:", getEval("(function () { var errs = [], f = function (e) { errs.push(e.message); };"
				+ " window.addEventListener('error', f);"
				+ " document.dispatchEvent(new Event('scroll', {bubbles: true}));"
				+ " window.removeEventListener('error', f);"
				+ " return errs.length + ':' + errs.join('|'); })()"));
	}

	@Test
	public void listenerMovesToTheContainerOfTheNewName() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners(BOX_A, "nav2"));
		assertEquals("0", scrollListeners(BOX_B, "nav2"));

		click(jq("$rename"));
		waitResponse();
		assertEquals("0", scrollListeners(BOX_A, "nav2"));
		assertEquals("1", scrollListeners(BOX_B, "nav2"));
	}

	@Test
	public void containerAddedLaterReplacesTheWindowListener() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners("window", "nav3"));

		click(jq("$addC"));
		waitResponse();
		assertEquals("1", scrollListeners("zk.Widget.$('$boxC').$n()", "nav3"));
		assertEquals("0", scrollListeners("window", "nav3"));
	}

	@Test
	public void containerOfTheNewNameReplacesTheWindow() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners("window", "nav"));

		click(jq("$renameNav"));
		waitResponse();
		assertEquals("1", scrollListeners(BOX_B, "nav"));
		assertEquals("0", scrollListeners("window", "nav"));
	}

	@Test
	public void windowIsFollowedWhenTheNewNameHasNoContainer() {
		connect();
		waitResponse();
		click(jq("$renameNone"));
		waitResponse();
		assertEquals("0", scrollListeners(BOX_A, "nav2"));
		assertEquals("1", scrollListeners("window", "nav2"));
	}

	@Test
	public void containerListenerIsRemovedWithTheAnchornav() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners(BOX_A, "nav2"));

		click(jq("$detach2"));
		waitResponse();
		assertEquals("0", scrollListeners(BOX_A, "nav2"));
		assertEquals("0:", getEval("(function () { var errs = [], f = function (e) { errs.push(e.message); };"
				+ " window.addEventListener('error', f);"
				+ " zk.Widget.$('$boxA').$n().dispatchEvent(new Event('scroll'));"
				+ " window.removeEventListener('error', f);"
				+ " return errs.length + ':' + errs.join('|'); })()"));
	}

	@Test
	public void redrawnAnchornavKeepsOneListenerOnItsContainer() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$nav2').rerender(-1)");
		assertEquals("1", scrollListeners(BOX_A, "nav2"));

		// the server draws a new widget: the listener must be the one of that widget
		click(jq("$redraw2"));
		waitResponse();
		assertEquals("1", scrollListeners(BOX_A, "nav2"));
		assertEquals("true", getEval("'' + jq._data(" + BOX_A + ", 'events').scroll.some(function (h) {"
				+ " return h.data && h.data.anchorwgt == zk.Widget.$('$nav2'); })"));
		assertEquals("0", scrollListeners("window", "nav2"));
	}

	@Test
	public void redrawnContainerKeepsOneListenerOfTheAnchornav() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$boxA').rerender(-1)");
		assertEquals("1", scrollListeners(BOX_A, "nav2"));
		assertEquals("0", scrollListeners("window", "nav2"));
	}

	@Test
	public void containerBeforeTheAnchornavIsFollowed() {
		connect();
		waitResponse();
		assertEquals("1", scrollListeners("zk.Widget.$('$boxD').$n()", "nav4"));
		assertEquals("0", scrollListeners("window", "nav4"));
	}

	// the number of scroll listeners that the anchornav of the given id has on the node
	private String scrollListeners(String node, String navId) {
		return getEval("(function (n) { return '' + jq.grep((jq._data(n, 'events') || {}).scroll || [], function (h) {"
				+ " return h.data && h.data.anchorwgt && h.data.anchorwgt.id == '" + navId + "'; }).length; })(" + node + ")");
	}

	@Test
	public void centerRegionOfTheNewNameIsFollowed() {
		connect();
		waitResponse();
		String scrollNode = "zk.Widget.$('$centerE').getCaveNode()";
		assertEquals("0", scrollListeners(scrollNode, "nav5"));

		click(jq("$renameE"));
		waitResponse();
		assertEquals("1", scrollListeners(scrollNode, "nav5"));
		assertEquals("0", scrollListeners("window", "nav5"));

		click(jq("$renameE2"));
		waitResponse();
		assertEquals("0", scrollListeners(scrollNode, "nav5"));
		assertEquals("1", scrollListeners("window", "nav5"));
	}

	@Test
	public void windowIsFollowedAgainAfterTheContainerIsRemoved() {
		connect();
		waitResponse();
		click(jq("$addC"));
		waitResponse();
		assertEquals("0", scrollListeners("window", "nav3"));

		click(jq("$removeC"));
		waitResponse();
		assertEquals("1", scrollListeners("window", "nav3"));
	}

	@Test
	public void centerRegionAfterTheAnchornavIsFollowed() {
		connect();
		waitResponse();
		String scrollNode = "zk.Widget.$('$centerF').getCaveNode()";
		assertEquals("1", scrollListeners(scrollNode, "nav6"));
		assertEquals("0", scrollListeners("window", "nav6"));

		eval("zk.Widget.$('$layoutF').rerender(-1)");
		assertEquals("1", scrollListeners(scrollNode, "nav6"));
		assertEquals("0", scrollListeners("window", "nav6"));
	}
}
