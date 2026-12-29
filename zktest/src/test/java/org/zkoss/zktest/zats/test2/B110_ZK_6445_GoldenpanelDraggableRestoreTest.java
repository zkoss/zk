/* B110_ZK_6445_GoldenpanelDraggableRestoreTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelDraggableRestoreTest extends WebDriverTestCase {
	// a listener of the tab has the tab or its content item as context
	private static final String LISTENERS_ARE_OF_THE_TAB = "(function () { var w = zk.Widget.$('$pa'),"
			+ " tab = w._goldenComp.layoutManager.root.getItemsById(w.uuid)[0].tab, s = tab._dragListener._mSubscriptions,"
			+ " all = (s.dragStart || []).concat(s.dragStop || []);"
			+ " return '' + (all.length > 0 && all.every(function (l) { return l.ctx === tab || l.ctx === tab.contentItem; })); })()";

	@Test
	public void panelIsDraggableAgainAfterFalseThenTrue() {
		connect();
		waitResponse();
		click(jq("$off"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(false) fails on the client");
		dragPanelAOntoPanelB();
		assertEquals("", jq("$msg").text(), "a panel that is not draggable is dragged");

		click(jq("$on"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the client");
		dragPanelAOntoPanelB();
		assertEquals("dropped", jq("$msg").text());
	}

	@Test
	public void replacedTabDoesNotGetTheListenersOfTheOldTab() {
		connect();
		waitResponse();
		click(jq("$off"));
		waitResponse();
		// a change of closable replaces the stack of the panel and its tab
		click(jq("$closable"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setClosable(false) fails on the client");

		click(jq("$on"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the client");
		assertEquals("true", getEval(LISTENERS_ARE_OF_THE_TAB), "every drag listener belongs to the tab that is shown");

		click(jq("$off"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(false) fails on the new tab");
		click(jq("$on"));
		waitResponse();
		assertFalse(jq(".z-error").exists(), "setDraggable(true) fails on the new tab");
		assertEquals("true", getEval(LISTENERS_ARE_OF_THE_TAB), "every drag listener belongs to the tab that is shown");
	}

	private void dragPanelAOntoPanelB() {
		getActions().moveToElement(toElement(jq(".lm_title:contains(Panel A)")))
				.clickAndHold()
				.moveByOffset(15, 15)
				.moveToElement(toElement(jq(".lm_title:contains(Panel B)")))
				.release()
				.perform();
		waitResponse();
	}
}
