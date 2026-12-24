/* B110_ZK_6430Test.java

		Purpose:

		Description:

		History:
				Fri Dec 18 15:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6430Test extends WebDriverTestCase {
	private static final String TRANSPARENT = "rgba(0, 0, 0, 0)";

	@Test
	public void tabBarAndPanelsShareOneOutline() {
		connect();
		assertAll(
				() -> assertEquals("0/0/0/0", borders("top", ""), "top: tabbox border"),
				() -> assertEquals("1/1/1/1", outline("top"), "top: tabbox outline"),
				() -> assertEquals("0/1/1/1", borders("top", " > .z-tabpanels"), "top: tabpanels frame"),
				() -> assertEquals(TRANSPARENT, frameColors("top"), "top: tabpanels frame colour"),
				() -> assertEquals("0/0/1/0", borders("top", " > .z-tabs"), "top: tab bar divider"),
				() -> assertEquals("0/0/0/0", borders("bottom", ""), "bottom: tabbox border"),
				() -> assertEquals("1/1/1/1", outline("bottom"), "bottom: tabbox outline"),
				() -> assertEquals("1/1/0/1", borders("bottom", " > .z-tabpanels"), "bottom: tabpanels frame"),
				() -> assertEquals(TRANSPARENT, frameColors("bottom"), "bottom: tabpanels frame colour"),
				() -> assertEquals("0/0/0/0", borders("left", ""), "left: tabbox border"),
				() -> assertEquals("1/1/1/1", outline("left"), "left: tabbox outline"),
				() -> assertEquals("1/1/1/0", borders("left", " > .z-tabpanels"), "left: tabpanels frame"),
				() -> assertEquals(TRANSPARENT, frameColors("left"), "left: tabpanels frame colour"),
				() -> assertEquals("0/0/0/0", borders("right", ""), "right: tabbox border"),
				() -> assertEquals("1/1/1/1", outline("right"), "right: tabbox outline"),
				() -> assertEquals("1/0/1/1", borders("right", " > .z-tabpanels"), "right: tabpanels frame"),
				() -> assertEquals(TRANSPARENT, frameColors("right"), "right: tabpanels frame colour"));
	}

	@Test
	public void tabsOnlyDividerLiesUnderTheOutline() {
		connect();
		assertAll(
				() -> assertEquals("0", edgeGap("topTabsOnly", "bottom"), "top: strip against tabbox"),
				() -> assertEquals("0", edgeGap("bottomTabsOnly", "top"), "bottom: strip against tabbox"));
	}

	@Test
	public void slideDownDoesNotWrapTheContent() {
		connect();
		assertEquals("animated=true wrapped=false", getEval("(function(){var w=zk.$('$slide'),n=w.$n();w.setVisible(false);w.setVisible(true);"
				+ "return 'animated='+jq(n).is(':animated')+' wrapped='+!!n.querySelector(':scope > .ui-effects-wrapper')})()"));
	}

	@Test
	public void toolbarDrawsTheTabBarDivider() {
		connect();
		assertAll(
				() -> assertEquals("0px -1px 0px 0px inset", toolbarShadow("topToolbar"), "top: toolbar divider"),
				() -> assertEquals("0px 1px 0px 0px inset", toolbarShadow("bottomToolbar"), "bottom: toolbar divider"));
	}

	@Test
	public void outlinePaintsOverTheToolbar() {
		connect();
		// ZK-6430: the outline ignores the pointer, so hit testing sees its paint order only once it takes it.
		assertEquals("true", getEval("(function(){var s=document.createElement('style');s.textContent='.z-tabbox::after{pointer-events:auto}';"
				+ "document.head.appendChild(s);var n=zk.$('$topToolbar').$n(),t=n.querySelector(':scope > .z-toolbar');t.scrollIntoView();"
				+ "var r=t.getBoundingClientRect();return document.elementFromPoint(r.x+r.width/2,r.y+r.height/2)===n})()"));
	}

	@Test
	public void panelContentStaysInsideTheOutline() {
		connect();
		assertEquals("left=1 right=1 bottom=1", getEval("(function(){var t=zk.$('$layout').$n().getBoundingClientRect(),"
				+ "b=zk.$('$borderlayout').$n().getBoundingClientRect();return 'left='+Math.round(b.left-t.left)"
				+ "+' right='+Math.round(t.right-b.right)+' bottom='+Math.round(t.bottom-b.bottom)})()"));
	}

	@Test
	public void panelOfATabboxWithAHeightDoesNotScroll() {
		connect();
		assertAll(
				() -> assertEquals("0", overflow("topHeight"), "top: tabpanels overflow"),
				() -> assertEquals("0", overflow("bottomHeight"), "bottom: tabpanels overflow"));
	}

	@Test
	public void longPanelOfATabboxSizedByCssKeepsItsBottomPadding() {
		connect();
		assertAll(
				() -> assertEquals("true", roomUnderTheLastLine("topCss"), "top: room under the last line"),
				() -> assertEquals("true", roomUnderTheLastLine("bottomCss"), "bottom: room under the last line"));
	}

	@Test
	public void panelHeightOfTheApplicationIsNotCapped() {
		connect();
		assertEquals("panel=600 childMatches=true scrolls=true", getEval("(function(){var n=zk.$('$topCssTallPanel').$n().querySelector(':scope > .z-tabpanels'),"
				+ "p=n.querySelector(':scope > .z-tabpanel'),s=getComputedStyle(p),h=p.clientHeight-parseFloat(s.paddingTop)-parseFloat(s.paddingBottom);"
				+ "return 'panel='+p.offsetHeight+' childMatches='+(Math.abs(zk.$('$tallChild').$n().offsetHeight-h)<=1)+' scrolls='+(n.scrollHeight>n.clientHeight)})()"));
	}

	@Test
	public void longPanelWithMaximalHeightKeepsItsBottomPadding() {
		connect();
		assertAll(
				() -> assertEquals("true", roomUnderTheLastLine("topCssMaximal"), "top: room under the last line"),
				() -> assertEquals("true", roomUnderTheLastLine("bottomCssMaximal"), "bottom: room under the last line"));
	}

	@Test
	public void panelKeepsALowerMaxHeightOfAClass() {
		connect();
		assertEquals("100px 100", getEval("(function(){var p=zk.$('$topHeightLowPanel').$n().querySelector(':scope > .z-tabpanels > .z-tabpanel');"
				+ "return getComputedStyle(p).maxHeight+' '+p.offsetHeight})()"));
	}

	@Test
	public void panelOfATabboxWithAHeightDoesNotScrollAtAZoomOf75() {
		connect();
		eval("document.documentElement.style.zoom='0.75'");
		assertAll(
				() -> assertEquals("", scrollingHeights("topHeight"), "top: heights with a scrollbar"),
				() -> assertEquals("", scrollingHeights("bottomHeight"), "bottom: heights with a scrollbar"));
	}

	private String scrollingHeights(String id) {
		return getEval("(function(){var w=zk.$('$" + id + "'),r=[];for(var h=200;h<399;h++){w.setHeight(h+'px');zUtl.fireSized(w);"
				+ "var n=w.$n().querySelector(':scope > .z-tabpanels');if(n.scrollHeight>n.clientHeight)r.push(h)}return r.join()})()");
	}

	private String overflow(String id) {
		return getEval("(function(){var n=zk.$('$" + id + "').$n().querySelector(':scope > .z-tabpanels');return n.scrollHeight-n.clientHeight})()");
	}

	private String roomUnderTheLastLine(String id) {
		return getEval("(function(){var n=zk.$('$" + id + "').$n().querySelector(':scope > .z-tabpanels'),p=n.querySelector(':scope > .z-tabpanel');"
				+ "n.scrollTop=n.scrollHeight;var room=n.getBoundingClientRect().bottom-parseFloat(getComputedStyle(n).borderBottomWidth)"
				+ "-p.querySelector('.z-html').getBoundingClientRect().bottom,pad=parseFloat(getComputedStyle(p).paddingBottom);"
				+ "return pad>0&&room>=pad-0.5?true:'room '+room+', padding '+pad})()");
	}

	private String frameColors(String id) {
		return getEval("(function(){var s=getComputedStyle(zk.$('$" + id + "').$n().querySelector(':scope > .z-tabpanels'));"
				+ "return Array.from(new Set(['top','right','bottom','left'].map(function(d){return s['border-'+d+'-color']}))).join()})()");
	}

	private String toolbarShadow(String id) {
		return getEval("getComputedStyle(zk.$('$" + id + "').$n().querySelector(':scope > .z-toolbar')).boxShadow.replace(/[a-z]+\\([^)]*\\)\\s*/, '').trim()");
	}

	private String edgeGap(String id, String side) {
		return getEval("(function(){var n=zk.$('$" + id + "').$n();return Math.round(Math.abs(n.getBoundingClientRect()." + side
				+ "-n.querySelector(':scope > .z-tabs').getBoundingClientRect()." + side + "))})()");
	}

	private String outline(String id) {
		return getEval("(function(){var s=getComputedStyle(zk.$('$" + id + "').$n(),'::after');"
				+ "return ['top','right','bottom','left'].map(function(d){return parseFloat(s['border-'+d+'-width'])}).join('/')})()");
	}

	private String borders(String id, String child) {
		return getEval("(function(){var n=zk.$('$" + id + "').$n(),e=" + (child.isEmpty() ? "n" : "n.querySelector(':scope" + child + "')")
				+ ",s=getComputedStyle(e);return ['top','right','bottom','left'].map(function(d){return parseFloat(s['border-'+d+'-width'])}).join('/')})()");
	}
}
