/* B110_ZK_6442_CameraRecordTimerUnbindTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_CameraRecordTimerUnbindTest extends WebDriverTestCase {
	private static final String TICKS = "'' + b110E17.ticks()";

	@Test
	public void recordTimerStopsWhenTheCameraIsDetached() {
		connect();
		waitResponse();
		click(jq("$start"));
		waitResponse();
		sleep(1500);
		assertEquals("recording", getEval("(zk.Widget.$('$cam')._mediaRecorder || {}).state"),
				"the camera records the canvas stream of the page");
		assertEquals("true", getEval("'' + (zk.Widget.$('$cam')._timer != null)"));

		click(jq("$detach"));
		waitResponse();
		assertFalse(jq("$cam").exists());
		String ticks = getEval(TICKS);
		sleep(2500);
		assertEquals(ticks, getEval(TICKS), "ticks of the record timer after the camera is detached");
	}
}
