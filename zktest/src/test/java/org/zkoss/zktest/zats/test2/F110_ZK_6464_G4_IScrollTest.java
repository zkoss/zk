/* F110_ZK_6464_G4_IScrollTest.java

	Purpose:

	Description:

	History:
		Wed Dec 30 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class F110_ZK_6464_G4_IScrollTest extends TabletWebDriverTestCase {
	private static final String PAGE = "/test2/F110-ZK-6464-G4-IScroll.zul";

	private void open() {
		connect(PAGE);
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
	}

	private static String wgt(String id) {
		return "zk.Widget.$('$" + id + "')";
	}

	private String height(String content) {
		return getEval(content + ".style.height");
	}

	private void verify(String id, String nativebarOwner, String content) {
		open();
		assertEquals("false", getEval("'' + " + nativebarOwner + "._nativebar"), id + " nativebar");
		assertEquals("true", getEval("!!" + wgt(id) + "._scrollbar"), id + " has no iScroll");
		assertEquals("true", getEval("" + wgt(id) + "._scrollbar.scroller === " + content),
				id + " iScroll must be on the content node");
		assertSized(id, content);
		double before = Double.parseDouble(height(content).replace("px", ""));

		click(jq("$" + id + "Add"));
		waitResponse();
		assertSized(id, content);
		assertEquals("true", getEval("Math.abs(" + wgt(id) + "._scrollbar.scrollerH - " + content
				+ ".offsetHeight) <= 1"), id + " iScroll must be refreshed");
		double after = Double.parseDouble(height(content).replace("px", ""));
		assertTrue(after > before && after >= 630, id + " must grow with the content: " + before + " -> " + after);
		System.out.println(id + ": " + before + "px -> " + after + "px, width " + getEval(content + ".style.width"));

		eval("(function () { var w = " + wgt(id) + ", bar = w._scrollbar, destroy = bar.destroy;"
				+ "window.zk6464 = w; bar.destroy = function () { window.zk6464Destroyed = true;"
				+ "return destroy.apply(this, arguments); }; }())");
		click(jq("$" + id + "Detach"));
		waitResponse();
		assertEquals("true", getEval("'' + window.zk6464Destroyed"), id + " iScroll must be destroyed");
		assertEquals("undefined", getEval("'' + window.zk6464._scrollbar"), id + " _scrollbar must be cleared");
		assertNoJSError();
	}

	private void assertSized(String id, String content) {
		assertTrue(height(content).endsWith("px"), id + " height: " + height(content));
		assertTrue(getEval(content + ".style.width").endsWith("px"), id + " width");
		assertEquals("true", getEval("(function () { var c = " + content + ", p = c.parentNode,"
				+ "h = Math.max(c.scrollHeight, zk(c).revisedHeight(zk(p).revisedHeight(p.offsetHeight)));"
				+ "return Math.abs(parseFloat(c.style.height) - h) <= 1; }())"), id + " content height");
	}

	@Test
	public void groupbox() {
		verify("gb", wgt("gb"), wgt("gb") + ".$n('cave2')");
	}

	@Test
	public void window() {
		verify("win", wgt("win"), wgt("win") + ".$n('cave2')");
	}

	@Test
	public void panel() {
		verify("pnl", wgt("pnl"), wgt("pnl") + ".panelchildren.$n('cave')");
	}

	@Test
	public void tabpanel() {
		verify("tp", wgt("tp") + ".getTabbox()", wgt("tp") + ".$n('cave')");
	}

	@Test
	public void tabpanelNativebarFollowsTabbox() {
		open();
		assertEquals("true", getEval("'' + " + wgt("nb") + ".getTabbox()._nativebar"), "tabbox nativebar");
		assertEquals("false", getEval("'' + !!" + wgt("nb") + "._scrollbar"), "a native bar needs no iScroll");
		assertEquals("auto", jq("$nb").css("overflow"), "the tabpanel must scroll");
		assertNoJSError();
	}

	private void assertNativebar(String id, String tested) {
		open();
		assertEquals("auto", getEval("jq(" + tested + ").css('overflow')"), id + " must scroll");
		assertEquals("true", getEval("'' + " + wgt(id) + "._nativebar"), id + " nativebar");
		assertEquals("false", getEval("'' + !!" + wgt(id) + "._scrollbar"), id + ": a native bar needs no iScroll");
		assertNoJSError();
	}

	@Test
	public void groupboxNativebar() {
		assertNativebar("gbNb", wgt("gbNb") + ".$n('cave')");
	}

	@Test
	public void windowNativebar() {
		assertNativebar("winNb", wgt("winNb") + ".$n('cave')");
		assertEquals("false", getEval("'' + !!" + wgt("winNb") + ".$n('cave2')"), "winNb must not be wrapped");
	}

	@Test
	public void panelNativebar() {
		assertNativebar("pnlNb", wgt("pnlNb") + ".panelchildren.$n()");
	}

	@Test
	public void accordionTabpanel() {
		verify("ac", wgt("ac") + ".getTabbox()", wgt("ac") + ".$n('cave2')");
	}
}
