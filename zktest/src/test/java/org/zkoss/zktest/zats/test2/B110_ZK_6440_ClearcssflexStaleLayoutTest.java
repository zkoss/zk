/* B110_ZK_6440_ClearcssflexStaleLayoutTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:00:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_ClearcssflexStaleLayoutTest extends WebDriverTestCase {
	@Test
	public void vflexGoesBackToMin() {
		clickThenRedraw("1", "grow1", "min1");
	}

	@Test
	public void bothFlexesAreClearedInAHiddenTab() {
		clickThenRedraw("2", "tab2", "clear2", "tab1");
	}

	@Test
	public void blockWithHflexIsAddedBelowTheButtons() {
		clickThenRedraw("3", "add3");
	}

	@Test
	public void blockThatStackedTheButtonsIsRemoved() {
		clickThenRedraw("4", "show4", "invalidate4", "remove4");
	}

	@Test
	public void blockWithoutFlexIsAddedBelowTheButtons() {
		clickThenRedraw("5", "add5");
	}

	@Test
	public void vflexIsChangedTwiceWhileHidden() {
		clickThenRedraw("6", "hide6", "two6", "none6", "show6");
	}

	@Test
	public void minVflexFollowsItsContentAfterASiblingLostItsVflex() {
		clickThenRedraw("7", "min7", "none7", "add7");
	}

	@Test
	public void minVflexInAVlayoutBecomesANumber() {
		clickThenRedraw("8", "grow8");
	}

	/** The layout after the clicks is the one of a redrawn block. */
	private void clickThenRedraw(String row, String... buttons) {
		connect();
		waitResponse();
		String initial = layoutOf("row" + row);
		for (String button : buttons) {
			click(jq("$" + button));
			waitResponse();
		}
		String changed = layoutOf("row" + row);
		click(jq("$redraw" + row));
		waitResponse();
		String redrawn = layoutOf("row" + row);
		if (buttons.length == 1)
			assertNotEquals(initial, redrawn);
		assertEquals(redrawn, changed);
	}

	private String layoutOf(String id) {
		return getEval("Array.from(jq('$" + id + "')[0].children).map(function (n) {"
				+ " return [n.offsetLeft, n.offsetTop, n.offsetWidth, n.offsetHeight].join(); }).join(' ')");
	}
}
