/* B110_ZK_6442_DropuploadStaleDragListenersTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_DropuploadStaleDragListenersTest extends WebDriverTestCase {
	private static final String AREA = "zk.Widget.$('$area').$n()";
	private static final String DOCUMENT_TYPES = "dragenter,dragover,dragleave,drop";
	private static final String AREA_TYPES = "dragenter,dragover,dragleave";

	@Test
	public void removedDropuploadLeavesNoListenerOnDocument() {
		connect();
		waitResponse();
		String before = handlers("document", DOCUMENT_TYPES);

		click(jq("$addBrowser"));
		waitResponse();
		assertTrue(jq("@dropupload").exists());
		assertNotEquals(before, handlers("document", DOCUMENT_TYPES));

		click(jq("$remove"));
		waitResponse();
		assertFalse(jq("@dropupload").exists());
		assertEquals(before, handlers("document", DOCUMENT_TYPES));
		assertEquals("false", dragOverIsStopped("document.body"));
	}

	@Test
	public void removedDropuploadLeavesNoListenerOnDetectionArea() {
		connect();
		waitResponse();
		String before = handlers(AREA, AREA_TYPES);

		click(jq("$addArea"));
		waitResponse();
		assertTrue(jq("@dropupload").exists());
		assertNotEquals(before, handlers(AREA, AREA_TYPES));

		click(jq("$remove"));
		waitResponse();
		assertFalse(jq("@dropupload").exists());
		assertEquals(before, handlers(AREA, AREA_TYPES));
		assertEquals("false", dragOverIsStopped(AREA));
	}

	@Test
	public void dropuploadWhoseDetectionChangedLeavesNoListenerOnDocument() {
		noListenerIsLeftOnDocument("addBrowser", "none");
	}

	@Test
	public void dropuploadWhoseAreaIsAddedLaterLeavesNoListenerOnDocument() {
		noListenerIsLeftOnDocument("addLater", "addLaterArea");
	}

	private void noListenerIsLeftOnDocument(String add, String change) {
		connect();
		waitResponse();
		String before = handlers("document", DOCUMENT_TYPES);
		for (String button : new String[] {add, change, "remove"}) {
			click(jq("$" + button));
			waitResponse();
		}
		assertFalse(jq("@dropupload").exists());
		assertEquals(before, handlers("document", DOCUMENT_TYPES));
		assertEquals("false", dragOverIsStopped("document.body"));
	}

	@Test
	public void fileStaysBannedForTheDropuploadThatIsLeft() {
		connect();
		waitResponse();
		click(jq("$addSelf"));
		waitResponse();
		assertEquals("true", fileDragIsStopped("dragover"));
		click(jq("$addBrowser"));
		waitResponse();
		fileDragIsStopped("dragenter");
		assertEquals("true", fileDragIsStopped("dragover"));
		fileDragIsStopped("dragleave");
		click(jq("$remove"));
		waitResponse();
		assertEquals("true", fileDragIsStopped("dragover"), "the browser must not open a file dropped beside the box");
	}

	private String fileDragIsStopped(String type) {
		return getEval("(function () { var d = new DataTransfer(); d.items.add(new File(['x'], 'x.txt'));"
				+ " var e = new DragEvent('" + type + "', {bubbles: true, cancelable: true, dataTransfer: d});"
				+ " document.body.dispatchEvent(e); return '' + e.defaultPrevented; })()");
	}

	private String handlers(String node, String types) {
		return getEval("(function (n) { var ev = jq._data(n, 'events') || {};"
				+ " return jq.map('" + types + "'.split(','), function (t) { return (ev[t] || []).length; }).join(','); })("
				+ node + ")");
	}

	private String dragOverIsStopped(String node) {
		return getEval("(function (n) { var e = new DragEvent('dragover',"
				+ " {bubbles: true, cancelable: true, dataTransfer: new DataTransfer()});"
				+ " n.dispatchEvent(e); return '' + e.defaultPrevented; })(" + node + ")");
	}
}
