/* B110_ZK_6262Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 13:30:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6262Test extends WebDriverTestCase {
	@Test
	public void crossoriginIsRenderedAsGiven() {
		connect();
		waitResponse();
		assertCrossorigin("use-credentials", "credentials");
		assertCrossorigin("anonymous", "anonymous");
		assertCrossorigin("null", "none");
	}

	@Test
	public void setCrossoriginUpdatesTheClient() {
		connect();
		waitResponse();
		changeCrossorigin("toAnonymous", "anonymous");
		changeCrossorigin("toCredentials", "use-credentials");
		changeCrossorigin("toInvalid", "anonymous");
		changeCrossorigin("toNull", "null");
	}

	private void changeCrossorigin(String button, String expected) {
		click(jq("$" + button));
		waitResponse();
		assertEquals(expected, jq("$lbl").text(), "getCrossorigin() after " + button);
		assertCrossorigin(expected, "credentials");
	}

	private void assertCrossorigin(String expected, String id) {
		String video = "jq('$" + id + "').find('video').addBack('video')[0]";
		assertEquals(expected, getEval("'' + " + video + ".getAttribute('crossorigin')"), "the attribute of " + id);
		assertEquals(expected, getEval("'' + " + video + ".crossOrigin"), "the property of " + id);
	}
}
