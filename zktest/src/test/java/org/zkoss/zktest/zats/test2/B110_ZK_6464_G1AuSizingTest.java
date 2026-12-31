/* B110_ZK_6464_G1AuSizingTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:17:30 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6464_G1AuSizingTest extends WebDriverTestCase {
	@Test
	public void sizingAfterInsertion() {
		connect();
		waitResponse();

		assertSized("hAppend", "addChd", "hChild1", true);
		assertSized("hBefore", "addBfr", "hChild2", true);
		// addAft collects children for the ZK-5203 fallback only when the anchor has no parent
		assertSized("hNative", "addAft", "hChild3", false);

		assertSized("vAppend", "addChd", "vParent", true);
		assertSized("vBefore", "addBfr", "vParent", true);
		assertSized("vNative", "addAft", "vParent", true);
	}

	private void assertSized(String button, String command, String widget, boolean sized) {
		click(jq("$" + button));
		waitResponse();
		String recorded = getEval("g1Sized.join()");
		List<String> list = Arrays.asList(recorded.split(","));
		assertEquals(command, list.get(0), button + ": " + recorded);
		assertEquals(sized, list.contains(widget), button + ": " + recorded);
	}
}
