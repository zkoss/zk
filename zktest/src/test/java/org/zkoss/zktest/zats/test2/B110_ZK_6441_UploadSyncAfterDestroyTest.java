/* B110_ZK_6441_UploadSyncAfterDestroyTest.java

		Purpose:

		Description:

		History:
				Sat Dec 26 09:14:21 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_UploadSyncAfterDestroyTest extends WebDriverTestCase {
	@Test
	public void redrawRightAfterRedrawThrowsNoError() {
		connect();
		waitResponse();
		eval("(function () { window.b110n1 = []; window.addEventListener('error',"
				+ " function (e) { window.b110n1.push(e.message); }); })()");

		click(jq("$chg"));
		waitResponse();
		// the upload button syncs its file input 50 ms after each redraw
		sleep(500);
		assertEquals("Upload a file", jq("$up").text().trim());
		assertEquals("", getEval("window.b110n1.join(' | ')"));
		assertNoJSError();
	}
}
