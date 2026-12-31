/* F110_ZK_6464_G2_7Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 17:21:55 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.interactions.WheelInput;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_7Test extends WebDriverTestCase {
	private static final String[] MESHES = {"ntree", "nlb", "ngrid"};

	@Test
	public void testEmptyMessage() {
		connect();
		assertEmpty("lb", true, "<b>none</b> & co", 3, true);
		assertEmpty("grid", true, "<b>none</b> & co", 2, true);
		assertEmpty("lb0", true, "no head", 1, true);
		assertEmpty("grid0", true, "no columns", 1, true);

		clickAndWait("add");
		assertEmpty("lb", false, "<b>none</b> & co", 3, true);
		assertEmpty("grid", false, "<b>none</b> & co", 2, true);
		clickAndWait("remove");
		assertEmpty("lb", true, "<b>none</b> & co", 3, true);
		assertEmpty("grid", true, "<b>none</b> & co", 2, true);

		clickAndWait("message");
		assertEmpty("lb", true, "new <i>msg</i> & more", 3, true);
		assertEmpty("grid", true, "new <i>msg</i> & more", 2, true);
		clickAndWait("invalidate");
		assertEmpty("lb", true, "new <i>msg</i> & more", 3, true);
		assertEmpty("grid", true, "new <i>msg</i> & more", 2, true);

		clickAndWait("blank");
		assertEmpty("lb", true, "  ", 3, false);
		assertEmpty("grid", true, "  ", 2, false);
		clickAndWait("invalidate");
		assertEmpty("lb", true, "  ", 3, false);
		assertEmpty("grid", true, "  ", 2, false);
	}

	@Test
	public void testEmbeddedScrollbar() {
		connect();
		sleep(500);
		for (String mesh : MESHES)
			assertScrolls(mesh);

		// a client-side rerender has to destroy the old scrollbar, else the new body gets none
		for (String mesh : MESHES)
			eval("zk.$('$" + mesh + "').rerender()");
		sleep(500);
		for (String mesh : MESHES)
			assertScrolls(mesh);

		clickAndWait("detach");
		clickAndWait("attach");
		sleep(500);
		for (String mesh : MESHES)
			assertScrolls(mesh);
	}

	@Test
	public void testEmbeddedScrollbarAfterFrozenRemoved() {
		connect();
		sleep(500);
		assertScrolls("fgrid");
		assertTrue(horizontalBarStart("fgrid") > 0, "the horizontal bar starts after the frozen column");
		clickAndWait("unfreeze");
		sleep(500);
		assertScrolls("fgrid");
		assertEquals(0, horizontalBarStart("fgrid"), "the horizontal bar is rebuilt without the frozen column");
	}

	private int horizontalBarStart(String mesh) {
		return Integer.parseInt(getEval("parseInt(zk.$('$" + mesh + "')._scrollbar.$n('hor-left').style.left || 0, 10)"));
	}

	private void clickAndWait(String button) {
		click(jq("$" + button));
		waitResponse();
	}

	private void assertEmpty(String mesh, boolean visible, String text, int colSpan, boolean styled) {
		String empty = "zk.$('$" + mesh + "').$n('empty')", content = "zk.$('$" + mesh + "').$n('empty-content')";
		assertEquals(String.valueOf(visible), getEval("jq(" + empty + ").is(':visible')"), mesh);
		assertEquals(text, getEval(content + ".textContent"), mesh);
		assertEquals(text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"), getEval(content + ".innerHTML"), mesh);
		assertEquals(String.valueOf(styled), getEval("jq(" + content + ").hasClass(zk.$('$" + mesh + "').$s('emptybody-content'))"), mesh);
		if (visible)
			assertEquals(String.valueOf(colSpan), getEval(empty + ".colSpan"), mesh);
	}

	private void assertScrolls(String mesh) {
		assertEquals("true", getEval("!!zk.$('$" + mesh + "')._scrollbar"), mesh);
		String before = scrollTop(mesh);
		getActions().scrollFromOrigin(WheelInput.ScrollOrigin.fromElement(
				toElement(jq("$" + mesh).find(".z-tree-body, .z-listbox-body, .z-grid-body"))), 0, 100).perform();
		waitResponse();
		assertNotEquals(before, scrollTop(mesh), mesh);
	}

	private String scrollTop(String mesh) {
		return getEval("zul.mesh.Scrollbar.getScrollPosV(zk.$('$" + mesh + "'))");
	}
}
