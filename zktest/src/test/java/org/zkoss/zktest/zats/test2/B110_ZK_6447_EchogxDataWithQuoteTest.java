/* B110_ZK_6447_EchogxDataWithQuoteTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6447_EchogxDataWithQuoteTest extends WebDriverTestCase {
	@Test
	public void dataWithAQuoteIsEchoed() {
		connect();
		waitResponse();
		click(jq("$echo"));
		waitEcho();
		assertEquals("it's", jq("$result").text());
	}

	@Test
	public void dataIsNotRunAsCode() {
		connect();
		waitResponse();
		eval("zAu.cmd0.echoGx('onB110E1Echo', \"x'+(window.b110E1=1)+'\", zk.Desktop.$().id)");
		waitEcho();
		assertEquals("undefined", getEval("typeof window.b110E1"));
		assertEquals("x'+(window.b110E1=1)+'", jq("$result").text());
	}

	// the echo is a request of its own that starts after the response of the click
	private void waitEcho() {
		waitResponse();
		sleep(500);
		waitResponse();
	}

	@Test
	public void eventOfARemovedFrameArrives() {
		connect();
		waitResponse();
		String button = "jq('iframe')[0].contentWindow.jq('button')";
		waitUntil("jq('iframe').length && !!jq('iframe')[0].contentWindow.jq && " + button + ".length > 0");
		eval(button + "[0].click()");
		waitUntil("jq('iframe').length == 0");
		waitEcho();
		assertEquals("from the frame", jq("$published").text());
	}

	private void waitUntil(String condition) {
		for (int i = 0; i < 50 && !"true".equals(getEval("'' + !!(" + condition + ")")); i++)
			sleep(100);
		assertEquals("true", getEval("'' + !!(" + condition + ")"), condition);
	}
}
