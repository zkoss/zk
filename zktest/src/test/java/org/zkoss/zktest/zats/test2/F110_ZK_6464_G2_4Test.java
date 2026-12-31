/* F110_ZK_6464_G2_4Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:58:42 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_6464_G2_4Test extends WebDriverTestCase {
	private static final String[] INPUTS = {"$cb .z-chosenbox-input", "$dr .z-daterangebox-begin", "$dr .z-daterangebox-end",
			"$combo .z-combobox-input", "$spin .z-spinner-input"};
	private static final String[] ATTRS = {"aaa", "bbb", "ccc", "ddd", "autocomplete"};

	@Test
	public void testInputAttributes() {
		connect();
		assertAttributes("null null null null off");
		click(jq("$set"));
		waitResponse();
		assertAttributes("1 2 null null off");
		click(jq("$custom"));
		waitResponse();
		assertAttributes("null null 3 null bday");
		click(jq("$replace"));
		waitResponse();
		assertAttributes("null null null 4 off");
		click(jq("$clear"));
		waitResponse();
		assertAttributes("null null null null off");
	}

	@Test
	public void testLocalizedMonthNames() {
		connect();
		// The timebox renders first, and the server sends it only APM for the locale.
		assertEquals("APM", getEval("Object.keys(zk.$('$tb')._localizedSymbols).join()"));
		assertEquals("15. März 2026", jq("$db1 .z-datebox-input").val());
		assertEquals("20. April 2026", jq("$db2 .z-datebox-input").val());
		assertEquals("Mär", popupMonth("db1"));
		assertEquals("Apr", popupMonth("db2"));
		click(jq("$fr"));
		waitResponse();
		assertDaterangebox("15. mars 2026", "20. avril 2026", "$dr3", "$dr4");
	}

	private void assertDaterangebox(String begin, String end, String... daterangeboxes) {
		for (String dr : daterangeboxes) {
			assertEquals(begin, jq(dr + " .z-daterangebox-begin").val(), dr);
			assertEquals(end, jq(dr + " .z-daterangebox-end").val(), dr);
		}
	}

	private String popupMonth(String datebox) {
		click(jq("$" + datebox + " .z-datebox-button"));
		waitResponse();
		String month = getEval("zk.$('$" + datebox + "')._pop.$n('tm').textContent");
		click(jq("$" + datebox + " .z-datebox-button"));
		waitResponse();
		return month;
	}

	private void assertAttributes(String expected) {
		for (String input : INPUTS) {
			JQuery inp = jq(input);
			assertTrue(inp.exists(), input);
			assertEquals(expected, Arrays.stream(ATTRS).map(inp::attr).collect(Collectors.joining(" ")), input);
		}
	}
}
