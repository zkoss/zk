/* B110_ZK_6442_DropuploadBrowserDropBanTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:50:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_DropuploadBrowserDropBanTest extends WebDriverTestCase {
	private static final String DRAG_OVER_OUTSIDE = "(function () {"
			+ " var e = new DragEvent('dragover', {bubbles: true, cancelable: true, dataTransfer: new DataTransfer()});"
			+ " jq('$outside')[0].dispatchEvent(e);"
			+ " return '' + e.defaultPrevented; })()";

	private static final String DRAG_TEXT_OVER_OUTSIDE = "(function () {"
			+ " function over() {"
			+ "  var dt = new DataTransfer();"
			+ "  dt.setData('text/plain', 'x');"
			+ "  jq('$outside')[0].dispatchEvent(new DragEvent('dragover', {bubbles: true, cancelable: true, dataTransfer: dt}));"
			+ "  return jq._data(document, 'events').dragover.length; }"
			+ " var first = over(); over();"
			+ " return first + ',' + over(); })()";

	@Test
	public void browserDropStaysBannedWhileADropuploadIsLeft() {
		connect();
		waitResponse();
		assertEquals("true", getEval(DRAG_OVER_OUTSIDE), "two dropuploads ban the browser drop");

		click(jq("$detachFirst"));
		waitResponse();
		assertFalse(jq("$first").exists());
		assertEquals("true", getEval(DRAG_OVER_OUTSIDE), "the dropupload that is left bans the browser drop");

		click(jq("$detachSecond"));
		waitResponse();
		assertFalse(jq("$second").exists());
		assertEquals("false", getEval(DRAG_OVER_OUTSIDE), "no dropupload is left to ban the browser drop");
	}

	@Test
	public void draggingTextDoesNotAddAListenerEachTime() {
		connect();
		waitResponse();
		click(jq("$add"));
		waitResponse();
		assertTrue(jq("$third").exists());

		String[] listeners = getEval(DRAG_TEXT_OVER_OUTSIDE).split(",");
		assertEquals(listeners[0], listeners[1],
				"dragover listeners of the document after one and after three drags of text");
	}
}
