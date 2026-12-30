/* B110_ZK_6443_ToolbarArrowKeyEndlessLoopTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class B110_ZK_6443_ToolbarArrowKeyEndlessLoopTest extends WebDriverTestCase {
	// the loop reads _disabled of b1 once per round: the 200th read throws, so an endless loop ends the script
	private static final String COUNT_READS = "var b1 = zk.Widget.$('$b1'), v = b1._disabled, n = 0;"
			+ "Object.defineProperty(b1, '_disabled', {configurable: true, set: function (x) { v = x; },"
			+ "get: function () { if (++n > 200) { n = 0; window.b110T8 = 'endless loop'; throw new Error('endless loop'); }"
			+ "return v; }});";

	private String arrowKeyOnDisabledButton(String key) {
		return arrowKeyOn("b1", key);
	}

	private String arrowKeyOn(String target, String key) {
		return getEval("(function () {" + COUNT_READS
				+ "try { zk.Widget.$('$tb').doKeyDown_(new zk.Event(" + target + ", 'onKeyDown', {key: '" + key + "'}));"
				+ "return 'returned'; } catch (e) { return e.message; }"
				+ "finally { delete b1._disabled; b1._disabled = v; } })()");
	}

	@Test
	public void arrowKeyHandlerReturns() {
		connect();
		waitResponse();
		assertEquals("returned", arrowKeyOnDisabledButton("ArrowRight"));
		assertEquals("returned", arrowKeyOnDisabledButton("ArrowLeft"));
	}

	@Test
	public void arrowKeyOnTheToolbarItselfReturns() {
		connect();
		waitResponse();
		assertEquals("returned", arrowKeyOn("zk.Widget.$('$tb')", "ArrowRight"));
		assertEquals("returned", arrowKeyOn("zk.Widget.$('$tb')", "ArrowLeft"));
	}

	@Test
	public void arrowKeySkipsUnusableButtons() {
		connect();
		waitResponse();
		eval("zk.Widget.$('$b2').setDisabled(false)");
		String focused = "zk.currentFocus && zk.currentFocus.id";
		for (String key : new String[] {"ArrowRight", "ArrowLeft"}) {
			for (String target : new String[] {"b1", "zk.Widget.$('$tb')", "zk.Widget.$('$b2')"}) {
				eval("zk.currentFocus = undefined");
				assertEquals("returned", arrowKeyOn(target, key));
				assertEquals("b2", getEval(focused), key + " on " + target);
			}
		}
	}

	@Test
	public void arrowKeyOnFocusedDisabledButton() {
		connect();
		waitResponse();
		eval("(function () {" + COUNT_READS
				+ "var tb = zk.Widget.$('$tb'), f = tb.doKeyDown_;"
				+ "tb.doKeyDown_ = function (e) { window.b110T8Key = e.key; return f.apply(this, arguments); };"
				+ "b1.$n().focus(); })()");
		getActions().sendKeys(Keys.ARROW_RIGHT).perform();
		waitResponse();
		assertEquals("ArrowRight", getEval("'' + window.b110T8Key"), "the key must reach the toolbar");
		assertEquals("undefined", getEval("'' + window.b110T8"), "the arrow key handler must return");
	}
}
