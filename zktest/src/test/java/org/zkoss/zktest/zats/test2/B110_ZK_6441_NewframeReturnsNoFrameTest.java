/* B110_ZK_6441_NewframeReturnsNoFrameTest.java

		Purpose:

		Description:

		History:
				Sat Dec 26 09:15:08 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_NewframeReturnsNoFrameTest extends WebDriverTestCase {
	// the button removes its frame at once or 100 ms later, so record what jq.newFrame returns
	private void recordNewFrame() {
		eval("(function () { window.b110n2 = []; var f = jq.newFrame; jq.newFrame = function () {"
				+ " var n = f.apply(this, arguments);"
				+ " window.b110n2.push(n ? n.tagName + ' ' + n.getAttribute('src') : 'none');"
				+ " return n; }; })()");
	}

	@Test
	public void newFrameAppendsAndReturnsAnIframe() {
		connect();
		waitResponse();
		assertEquals("IFRAME", getEval("(jq.newFrame('b110n2f') || {tagName: 'none'}).tagName"));
		assertEquals("1", getEval("'' + jq('iframe#b110n2f').length"));
		assertEquals("b110n2f", getEval("jq('iframe#b110n2f').attr('name')"));
		assertEquals("none", getEval("jq('iframe#b110n2f').css('display')"));
	}

	@Test
	public void newFrameDropsAScriptUrl() {
		connect();
		waitResponse();
		assertEquals("IFRAME false", getEval("(function () {"
				+ " var n = jq.newFrame('b110n2s', 'javascript:void(0)');"
				+ " return n ? n.tagName + ' ' + n.hasAttribute('src') : 'none'; })()"));
	}

	@Test
	public void newFrameKeepsTheSrcInOneAttribute() {
		connect();
		waitResponse();
		// a second frame, then the first one
		assertEquals("0 1", getEval("(function () {"
				+ " jq.newFrame('b110n2q', 'mailto:x\"></iframe><iframe id=\"b110n2x\" src=\"mailto:y');"
				+ " return jq('#b110n2x').length + ' ' + jq('iframe#b110n2q').length; })()"));
	}

	@Test
	public void mailtoButtonOpensThroughAFrame() {
		connect();
		waitResponse();
		recordNewFrame();
		click(jq("$btn"));
		waitResponse();
		assertEquals("IFRAME mailto:someone@example.com?subject=a&body=b",
				getEval("window.b110n2.join(' | ')"));
	}

	@Test
	public void imagemapAddsNoFrame() {
		connect();
		waitResponse();
		assertEquals("true", getEval("'' + !!zk.Widget.$('$map').$n()"), "the image map is drawn");
		assertEquals("0", getEval("'' + jq('iframe').length"));
	}

	@Test
	public void mailtoLinkIsLeftToTheBrowser() {
		connect();
		waitResponse();
		recordNewFrame();
		click(jq("$link"));
		waitResponse();
		assertEquals("", getEval("window.b110n2.join(' | ')"));
	}
}
