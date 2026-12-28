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
		assertEquals("1", scrollListeners("zk.Widget.$('$boxA').$n()", "nav2"));
		assertEquals("0", scrollListeners("zk.Widget.$('$boxB').$n()", "nav2"));

		click(jq("$rename"));
		waitResponse();
		assertEquals("0", scrollListeners("zk.Widget.$('$boxA').$n()", "nav2"));
		assertEquals("1", scrollListeners("zk.Widget.$('$boxB').$n()", "nav2"));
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

	// the number of scroll listeners that the anchornav of the given id has on the node
	private String scrollListeners(String node, String navId) {
		return getEval("(function (n) { return '' + jq.grep((jq._data(n, 'events') || {}).scroll || [], function (h) {"
				+ " return h.data && h.data.anchorwgt && h.data.anchorwgt.id == '" + navId + "'; }).length; })(" + node + ")");
	}
}
