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
