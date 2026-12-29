/* B110_ZK_6445_GoldenpanelMoveOntoItselfTest.java

		Purpose:

		Description:

		History:
				Tue Dec 29 13:20:56 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6445_GoldenpanelMoveOntoItselfTest extends WebDriverTestCase {
	@Test
	public void panelAloneInItsAreaStaysWhereItIs() {
		connect();
		waitResponse();
		for (String region : new String[] {"north", "south", "east", "west", "stack"}) {
			press("self_" + region);
			assertEquals("row[A,B,C]", tree("gl"), region);
		}
		assertEquals("A B C, A=A B=B C=C", state());
		assertEquals("[A, B, C]", jq("$names").text());
	}

	@Test
	public void panelAloneInItsAreaStaysWhenTheTargetIsTheNameOfTheArea() {
		connect();
		waitResponse();
		press("westOfAreaB");
		assertEquals("row[A,B,C]", tree("gl"));
		assertEquals("A B C, A=A B=B C=C", state());
	}

	@Test
	public void panelCanBeMovedAfterItStayed() {
		connect();
		waitResponse();
		press("self_east");
		press("westOfA");
		assertEquals("row[B,A,C]", tree("gl"));
	}

	@Test
	public void panelLeavesTheStackThatItWasMovedTo() {
		connect();
		waitResponse();
		press("stackBOnA");
		assertEquals("row[A+B,C]", tree("gl"));

		press("self_east");
		assertEquals("row[A,B,C]", tree("gl"));
		assertEquals("A (B) C, A=A B=(B) C=C", state());
	}

	@Test
	public void panelLeavesTheStackThatIsNamedAfterIt() {
		connect();
		waitResponse();
		press("stackBOnA");
		press("eastOfA");
		press("stackAOnB");
		assertEquals("row[B+A,C]", tree("gl"));
		assertEquals("(B) C, A=(B) B=(B) C=C", state());

		press("self_east");
		assertEquals("row[A,B,C]", tree("gl"));
		assertEquals("(A) (B) C, A=(A) B=(B) C=C", state());
	}

	@Test
	public void panelLeavesTheStackOfAnAreaOfTheTemplate() {
		connect();
		waitResponse();
		assertEquals("row[G+H,I]", tree("gh"));
		press("southOfAreaG");
		assertEquals("row[column[G,H],I]", tree("gh"));
	}

	private void press(String button) {
		click(jq("$" + button));
		waitResponse();
		assertNoError();
	}

	// the items of a layout: a row or a column with its items, a stack as the titles of its panels
	private String tree(String id) {
		return getEval("(function f(i) { return !i ? 'empty' : i.isStack ? i.contentItems.map(function (c) { return c.config.title.replace('Panel ', ''); }).join('+')"
				+ " : i.type + '[' + i.contentItems.map(f).join(',') + ']'; })(zk.Widget.$('$" + id + "')._goldenLayout.root.contentItems[0])");
	}

	private String state() {
		press("show");
		return jq("$state").text();
	}

	private void assertNoError() {
		assertFalse(jq(".z-messagebox-window").exists(), "the server reports an error: " + jq(".z-messagebox-window .z-label").text());
		assertFalse(jq(".z-error").exists(), "the client reports an error");
	}
}
