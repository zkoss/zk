/* B110_ZK_6443_TouchMenuitemColorpickerForks_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6443_TouchMenuitemColorpickerForks_TabletTest extends TabletWebDriverTestCase {
	private void open() {
		connect("/test2/B110-ZK-6443-TouchMenuitemColorpickerForks.zul");
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
	}

	@Test
	public void keepOpenColumnMenuStaysOpen() {
		open();
		// hiding a column rerenders the listbox, which gives the listhead a new menu: keep the opened one
		String menuOpen = "'' + window.b110T5Menu.isOpen()";
		eval("(function () { var h = zk.Widget.$('$author'); window.b110T5Menu = h.parent._mpop;"
				+ "h._doMenuClick(new zk.Event(h, 'onClick')); })()");
		waitResponse();
		assertEquals("true", getEval(menuOpen), "the column menu must be open");

		click(jq(".z-menuitem-checkable:visible:last"));
		waitResponse();
		assertEquals("false", getEval("'' + zk.Widget.$('$publisher').isVisible()"), "the tap must hide the column");
		assertEquals("true", getEval(menuOpen), "the column menu after the tap");
	}

	@Test
	public void hexFieldDropsInvalidCharacter() {
		open();
		assertEquals("#1", getEval("(function () { var inp = zk.Widget.$('$cb')._picker.$n('hex-inp');"
				+ "inp.value = '#1z'; inp.dispatchEvent(new Event('input', {bubbles: true}));"
				+ "return inp.value; })()"));
	}
}
