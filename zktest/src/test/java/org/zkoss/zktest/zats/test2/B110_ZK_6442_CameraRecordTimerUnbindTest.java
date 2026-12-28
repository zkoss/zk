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

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_CameraRecordTimerUnbindTest extends WebDriverTestCase {
	private static final String TICKS = "'' + b110E17.ticks()";
	private static final String ALL_TICKS = "'' + b110E17.allTicks()";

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

	@Test
	public void timerOfTheFirstRecordingStopsWithTheStream() {
		connect();
		waitResponse();
		click(jq("$start"));
		waitUntilRecordTimersAre(1);
		click(jq("$stopStreaming"));
		waitResponse();
		click(jq("$start"));
		waitUntilRecordTimersAre(2);
		noTimerTicksAfterTheDetach();
	}

	@Test
	public void startingTwiceLeavesOneTimer() {
		connect();
		waitResponse();
		click(jq("$startLater"));
		waitResponse();
		click(jq("$startLater"));
		waitUntilRecordTimersAre(2);
		noTimerTicksAfterTheDetach();
	}

	private void waitUntilRecordTimersAre(int count) {
		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(d -> String.valueOf(count).equals(getEval("'' + b110E17.records()")));
		waitResponse();
	}

	private void noTimerTicksAfterTheDetach() {
		click(jq("$detach"));
		waitResponse();
		assertFalse(jq("$cam").exists());
		String ticks = getEval(ALL_TICKS);
		sleep(2500);
		assertEquals(ticks, getEval(ALL_TICKS), "ticks of all record timers after the camera is detached");
	}
}
