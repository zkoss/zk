/* B110_ZK_6441_AudioPlayAfterRerenderTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 18:10:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6441_AudioPlayAfterRerenderTest extends WebDriverTestCase {
	@Test
	public void playAfterTheSecondChangeOfTheSource() {
		connect();
		waitResponse();
		// records the source of the audio element that is asked to play, and plays nothing
		eval("(function () { window.z18Played = []; HTMLMediaElement.prototype.play = function () {"
				+ " var s = this.querySelector('source');"
				+ " window.z18Played.push(s ? s.getAttribute('src') : 'no source');"
				+ " return Promise.resolve(); }; })()");
		click(jq("$second"));
		waitResponse();
		sleep(600);
		assertTrue(lastPlayed().contains("n=2"), "the second source must play, asked to play: " + played());
		click(jq("$third"));
		waitResponse();
		sleep(600);
		assertTrue(lastPlayed().contains("n=3"), "the third source must play, asked to play: " + played());
	}

	private String lastPlayed() {
		return getEval("'' + window.z18Played[window.z18Played.length - 1]");
	}

	private String played() {
		return getEval("'[' + window.z18Played.join(', ') + ']'");
	}
}
