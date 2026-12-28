/* B110_ZK_6443_VisibleSiblingEndlessLoopTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:25:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_VisibleSiblingEndlessLoopTest extends WebDriverTestCase {
	// jq.fn.is runs once per turn of the loop: it throws on the 200th call, so an endless loop ends the script
	private static final String BOUNDED = "var n = 0, is = jq.fn.is;"
			+ "jq.fn.is = function () { if (++n > 200) throw new Error('endless loop'); return is.apply(this, arguments); };";

	private String visibleSibling(String id, int step) {
		return getEval("(function () {" + BOUNDED
				+ "try { var w = za11y.a11yMeshUtil.getVisibleSibling(zk.Widget.$('$" + id + "'), " + step + ");"
				+ "return w ? w.id : 'none'; } catch (e) { return e.message; } finally { jq.fn.is = is; } })()");
	}

	@Test
	public void hiddenSiblingIsSkipped() {
		connect();
		waitResponse();
		assertEquals("c", visibleSibling("a", 1));
		assertEquals("a", visibleSibling("c", -1));
		assertEquals("none", visibleSibling("c", 1));
	}

	@Test
	public void arrowKeySkipsHiddenHeader() {
		connect();
		waitResponse();
		eval("(function () { var u = za11y.a11yMeshUtil, f = u.getVisibleSibling;"
				+ "u.getVisibleSibling = function (w, step) {" + BOUNDED
				+ "try { return f(w, step); } finally { jq.fn.is = is; } }; })()");
		eval("zk.Widget.$('$a')._focusContent()");
		assertEquals("a", getEval("zk.Widget.$(document.activeElement).id"));
		getActions().sendKeys(Keys.ARROW_RIGHT).perform();
		waitResponse();
		assertEquals("c", getEval("zk.Widget.$(document.activeElement).id"));
	}
}
