/* F110_ZK_6464_G2_9Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 18:04:43 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_6464_G2_9Test extends WebDriverTestCase {
	@Test
	public void testListcell() {
		assertDragHover("list");
	}

	@Test
	public void testTreecell() {
		assertDragHover("tree");
	}

	private void assertDragHover(String prefix) {
		connect();
		// the hover class is for Firefox only
		assertEquals("true", getEval("zk.gecko = true"));
		JQuery cell = jq("$" + prefix + "cell"),
				inputCell = jq("$" + prefix + "inputcell"),
				input = jq("$" + prefix + "input");
		assertFalse(cell.hasClass("z-draggable-over"));

		hover(cell);
		assertTrue(cell.hasClass("z-draggable-over"));
		hover(jq("$outside"));
		assertFalse(cell.hasClass("z-draggable-over"));

		hover(input);
		assertFalse(inputCell.hasClass("z-draggable-over"));
		hover(jq("$outside"));
		assertFalse(inputCell.hasClass("z-draggable-over"));

		// a draggable cell in a row that is not
		JQuery ownCell = jq("$" + prefix + "owncell"), plainCell = jq("$" + prefix + "plaincell");
		hover(ownCell);
		assertTrue(ownCell.hasClass("z-draggable-over"));
		hover(plainCell);
		assertFalse(ownCell.hasClass("z-draggable-over"));
		assertFalse(plainCell.hasClass("z-draggable-over"));
	}

	private void hover(JQuery target) {
		getActions().moveToElement(toElement(target)).perform();
		waitResponse();
	}
}
