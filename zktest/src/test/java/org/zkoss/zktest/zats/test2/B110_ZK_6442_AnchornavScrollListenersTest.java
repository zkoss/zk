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
		assertEquals("1", timesFollowed("window", "nav"));

		eval("zk.Widget.$('$nav').rerender(-1)");
		assertEquals("1", timesFollowed("window", "nav"));

		click(jq("$detach"));
		waitResponse();
		assertEquals("0", timesFollowed("window", "nav"));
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
		assertEquals("1", timesFollowed(BOX_A, "nav2"));
		assertEquals("0", timesFollowed(BOX_B, "nav2"));

		click(jq("$rename"));
		waitResponse();
		assertEquals("0", timesFollowed(BOX_A, "nav2"));
		assertEquals("1", timesFollowed(BOX_B, "nav2"));
	}

	@Test
	public void containerAddedLaterReplacesTheWindowListener() {
		connect();
		waitResponse();
		assertEquals("1", timesFollowed("window", "nav3"));

		click(jq("$addC"));
		waitResponse();
		assertEquals("1", timesFollowed("zk.Widget.$('$boxC').$n()", "nav3"));
		assertEquals("0", timesFollowed("window", "nav3"));
	}

	@Test
	public void containerOfTheNewNameReplacesTheWindow() {
		connect();
		waitResponse();
		assertEquals("1", timesFollowed("window", "nav"));

		click(jq("$renameNav"));
		waitResponse();
		assertEquals("1", timesFollowed(BOX_B, "nav"));
		assertEquals("0", timesFollowed("window", "nav"));
	}

	@Test
	public void windowIsFollowedWhenTheNewNameHasNoContainer() {
		connect();
		waitResponse();
		click(jq("$renameNone"));
		waitResponse();
		assertEquals("0", timesFollowed(BOX_A, "nav2"));
		assertEquals("1", timesFollowed("window", "nav2"));
	}

	@Test
	public void containerListenerIsRemovedWithTheAnchornav() {
		connect();
		waitResponse();
		assertEquals("1", timesFollowed(BOX_A, "nav2"));

		click(jq("$detach2"));
		waitResponse();
		assertEquals("0", timesFollowed(BOX_A, "nav2"));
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
		assertEquals("1", timesFollowed(BOX_A, "nav2"));

		click(jq("$redraw2"));
		waitResponse();
		assertEquals("1", timesFollowed(BOX_A, "nav2"));
		assertEquals("0", timesFollowed("window", "nav2"));
	}

	@Test
	public void redrawnContainerKeepsOneListenerOfTheAnchornav() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$boxA').rerender(-1)");
		assertEquals("1", timesFollowed(BOX_A, "nav2"));
		assertEquals("0", timesFollowed("window", "nav2"));
	}

	@Test
	public void containerBeforeTheAnchornavIsFollowed() {
		connect();
		waitResponse();
		assertEquals("1", timesFollowed("zk.Widget.$('$boxD').$n()", "nav4"));
		assertEquals("0", timesFollowed("window", "nav4"));
	}

	// how many times the anchornav of the given id reacts to one scroll of the node; "window" is the page
	private String timesFollowed(String node, String navId) {
		return getEval("(function (n) { followers = [];"
				+ " if (n == window) document.dispatchEvent(new Event('scroll', {bubbles: true}));"
				+ " else n.dispatchEvent(new Event('scroll'));"
				+ " return '' + followers.filter(function (id) { return id == '" + navId + "'; }).length; })(" + node + ")");
	}

	@Test
	public void centerRegionOfTheNewNameIsFollowed() {
		connect();
		waitResponse();
		String scrollNode = "zk.Widget.$('$centerE').getCaveNode()";
		assertEquals("0", timesFollowed(scrollNode, "nav5"));

		click(jq("$renameE"));
		waitResponse();
		assertEquals("1", timesFollowed(scrollNode, "nav5"));
		assertEquals("0", timesFollowed("window", "nav5"));

		click(jq("$renameE2"));
		waitResponse();
		assertEquals("0", timesFollowed(scrollNode, "nav5"));
		assertEquals("1", timesFollowed("window", "nav5"));
	}

	@Test
	public void windowIsFollowedAgainAfterTheContainerIsRemoved() {
		connect();
		waitResponse();
		click(jq("$addC"));
		waitResponse();
		assertEquals("0", timesFollowed("window", "nav3"));

		click(jq("$removeC"));
		waitResponse();
		assertEquals("1", timesFollowed("window", "nav3"));
	}

	@Test
	public void centerRegionAfterTheAnchornavIsFollowed() {
		connect();
		waitResponse();
		String scrollNode = "zk.Widget.$('$centerF').getCaveNode()";
		assertEquals("1", timesFollowed(scrollNode, "nav6"));
		assertEquals("0", timesFollowed("window", "nav6"));

		eval("zk.Widget.$('$layoutF').rerender(-1)");
		assertEquals("1", timesFollowed(scrollNode, "nav6"));
		assertEquals("0", timesFollowed("window", "nav6"));
	}

	@Test
	public void nativeContainerIsFollowed() {
		connect();
		waitResponse();
		String box = "jq('[data-anchornav-scroll=g]')[0]";
		assertEquals("1", timesFollowed(box, "nav8"));
		assertEquals("0", timesFollowed("window", "nav8"));

		click(jq("$renameG"));
		waitResponse();
		assertEquals("1", timesFollowed(box, "nav7"));
		assertEquals("0", timesFollowed("window", "nav7"));

		click(jq("$redrawG"));
		waitResponse();
		assertEquals("1", timesFollowed(box, "nav7"));
		assertEquals("1", timesFollowed(box, "nav8"));

		click(jq("$removeG"));
		waitResponse();
		assertEquals("1", timesFollowed("window", "nav7"));
		assertEquals("1", timesFollowed("window", "nav8"));
	}

	@Test
	public void containerWithoutAWidgetOfItsOwnIsFollowed() {
		connect();
		waitResponse();
		click(jq("$renameH"));
		waitResponse();
		assertEquals("1", timesFollowed("jq('#boxH')[0]", "nav7"));
		assertEquals("0", timesFollowed("window", "nav7"));
	}

	@Test
	public void groupboxIsFollowedAfterItIsOpened() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$boxJ').setOpen(true)");
		waitResponse();
		sleep(500); // the slide-down
		assertEquals("1", timesFollowed("zk.Widget.$('$boxJ').$n('cave')", "nav9"));
		assertEquals("0", timesFollowed("window", "nav9"));
	}

	@Test
	public void containerIsFollowedAfterTheAnchornavAloneIsRedrawn() {
		connect();
		waitResponse();
		String box = "zk.Widget.$('$boxK').$n()";
		assertEquals("1", timesFollowed(box, "nav10"));
		for (int i = 0; i < 2; i++) {
			click(jq("$closable"));
			waitResponse();
			assertEquals("1", timesFollowed(box, "nav10"));
			assertEquals("0", timesFollowed("window", "nav10"));
		}
	}

	@Test
	public void pageIsFollowedWhenTheContainerHasNoDom() {
		connect();
		waitResponse();
		assertEquals("1", timesFollowed("window", "nav11"));
	}
}
