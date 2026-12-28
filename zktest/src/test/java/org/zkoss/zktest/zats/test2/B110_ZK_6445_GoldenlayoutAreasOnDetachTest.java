/* B110_ZK_6445_GoldenlayoutAreasOnDetachTest.java

		Purpose:

		Description:

		History:
				Sun Dec 27 14:06:01 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenlayoutAreasOnDetachTest extends WebDriverTestCase {
	// the stacks in document order, each with the titles of its tabs in alphabetical order; (x) marks a close icon
	private static final String LAYOUT = "jq('.lm_stack').map(function () { return '[' + jq(this).find('.lm_tab').map(function () {"
			+ " return jq(this).find('.lm_title').text() + (jq(this).find('.lm_close_tab').length ? '(x)' : ''); }).get().sort().join(',') + ']'; }).get().join('')";
	private static final String START = "[Panel A(x),Panel A2(x)][Panel B(x)][Panel C(x)][Panel D(x)]";
	private static final String STALE = "the server still has the area in the request that detaches its panel";
	private static final String DIFFER = "the areas that the client reports differ from the areas of the server";

	@Test
	public void areaOfTheFirstPanelOfAColumnGoesToTheNextOne() {
		connect();
		waitResponse();
		assertEquals(START, getEval(LAYOUT));
		assertEquals("A B D/A C D", areas());

		click(jq("$detachB"));
		waitResponse();
		assertEquals("A C D", jq("$now").text(), STALE);
		assertEquals("[Panel A(x),Panel A2(x)][Panel C(x)][Panel D(x)]", getEval(LAYOUT));
		assertEquals("A C D", areas(), DIFFER);
	}

	@Test
	public void areaOfTheLastPanelOfAColumnGoesToTheOneBefore() {
		connect();
		waitResponse();
		click(jq("$detachC"));
		waitResponse();
		assertEquals("A B D", jq("$now").text(), STALE);
		assertEquals("A B D", areas(), DIFFER);
	}

	@Test
	public void areaOfTheLastPanelOfARowGoesToTheOnesBefore() {
		connect();
		waitResponse();
		click(jq("$detachD"));
		waitResponse();
		assertEquals("A B/A C", jq("$now").text(), STALE);
		assertEquals("A B/A C", areas(), DIFFER);
	}

	@Test
	public void areaOfTheFirstPanelsOfARowGoesToTheNextOnes() {
		connect();
		waitResponse();
		click(jq("$deleteA"));
		waitResponse();
		assertEquals("B D/C D", jq("$now").text(), STALE);
		assertEquals("[Panel B(x)][Panel C(x)][Panel D(x)]", getEval(LAYOUT));
	}

	@Test
	public void areaThatStillHasAPanelStays() {
		connect();
		waitResponse();
		click(jq("$detachA2"));
		waitResponse();
		assertEquals("A B D/A C D", jq("$now").text());
	}

	@Test
	public void layoutIsRedrawnInTheRequestThatDetachesAPanel() {
		connect();
		waitResponse();
		click(jq("$detachRedraw"));
		waitResponse();
		assertNoServerError();
		assertEquals("[Panel A(x),Panel A2(x)][Panel C(x)][Panel D(x)]", getEval(LAYOUT), "the layout is not redrawn");
		assertEquals("A C D", areas());
	}

	@Test
	public void panelIsAddedInTheRequestThatDetachesAnother() {
		connect();
		waitResponse();
		click(jq("$detachAdd"));
		waitResponse();
		assertNoServerError();
		assertEquals("[Panel A(x),Panel A2(x)][Panel E(x)][Panel C(x)][Panel D(x)]", getEval(LAYOUT));
		assertEquals("A E C D", areas());
	}

	private void assertNoServerError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}

	private String areas() {
		click(jq("$showAreas"));
		waitResponse();
		return jq("$areas").text();
	}
}
