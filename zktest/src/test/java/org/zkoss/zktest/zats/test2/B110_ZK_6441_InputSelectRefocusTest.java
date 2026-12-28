/* B110_ZK_6441_InputSelectRefocusTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:40:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_InputSelectRefocusTest extends WebDriverTestCase {
	private static final String FOCUSED = "(function () { var e = document.activeElement;"
			+ " return e == zk.Widget.$('$a').getInputNode() ? 'a' : e == zk.Widget.$('$b').getInputNode() ? 'b' : 'other'; })()";
	private static final String SELECTION_OF_A = "(function (n) { return n.selectionStart + ':' + n.selectionEnd; })"
			+ "(zk.Widget.$('$a').getInputNode())";

	// puts the caret of the first textbox at 2, runs the call on its widget w and
	// returns how often its input was asked to take the focus meanwhile
	private static String countFocus(String call) {
		return "(function () { var w = zk.Widget.$('$a'), n = w.getInputNode(), count = 0, focus = n.focus;"
				+ " n.setSelectionRange(2, 2);"
				+ " n.focus = function () { count++; return focus.apply(this, arguments); };"
				+ " try { " + call + "; } finally { delete n.focus; }"
				+ " return '' + count; })()";
	}

	@Test
	public void selectDoesNotFocusAnInputThatHasTheFocus() {
		connect();
		waitResponse();
		click(jq("$a"));
		waitResponse();
		assertEquals("a", getEval(FOCUSED));
		assertEquals("0", getEval(countFocus("w.select(0, 1)")));
		assertEquals("0:1", getEval(SELECTION_OF_A));
	}

	@Test
	public void setInsertedTextDoesNotFocusAnInputThatHasTheFocus() {
		connect();
		waitResponse();
		click(jq("$a"));
		waitResponse();
		assertEquals("a", getEval(FOCUSED));
		assertEquals("0", getEval(countFocus("w.setInsertedText('XY')")));
		waitResponse();
		assertEquals("abXYcd", getEval("zk.Widget.$('$a').getInputNode().value"));
	}

	@Test
	public void selectDuringAnAnimationDoesNotTakeTheFocusBackLater() {
		connect();
		waitResponse();
		click(jq("$a"));
		waitResponse();
		assertEquals("a", getEval(FOCUSED));
		eval("window.z19SelectWhileAnimating()");
		assertEquals("true", getEval("'' + zk.animating()"), "the bar must be fading for this test");
		click(jq("$b"));
		assertEquals("b", getEval(FOCUSED));
		sleep(3500);
		assertEquals("false", getEval("'' + zk.animating()"));
		assertEquals("b", getEval(FOCUSED), "the focus must stay where the user put it");
	}

	@Test
	public void selectStillFocusesAnInputWithoutTheFocus() {
		connect();
		waitResponse();
		click(jq("$b"));
		waitResponse();
		assertEquals("b", getEval(FOCUSED));
		eval("zk.Widget.$('$a').select(1, 3)");
		assertEquals("a", getEval(FOCUSED));
		assertEquals("1:3", getEval(SELECTION_OF_A));
	}
}
