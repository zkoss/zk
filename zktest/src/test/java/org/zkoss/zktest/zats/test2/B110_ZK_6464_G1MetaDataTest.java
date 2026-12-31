/* B110_ZK_6464_G1MetaDataTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:17:30 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.zk.ui.event.MouseEvent;

public class B110_ZK_6464_G1MetaDataTest extends WebDriverTestCase {
	@Test
	public void filterMetaData() {
		connect();
		waitResponse();
		assertEquals("{\"which\":0,\"ctrlKey\":true}",
				getEval("JSON.stringify(jq.Event.filterMetaData({which: 0, some: 1, ctrlKey: true}))"));
		assertEquals("{\"which\":3,\"altKey\":true,\"ctrlKey\":true,\"shiftKey\":true,\"metaKey\":true}",
				getEval("JSON.stringify(jq.Event.filterMetaData({metaKey: 1, shiftKey: true, ctrlKey: 'y',"
						+ " altKey: true, which: 3, pageX: 5}))"));
		assertEquals("{\"which\":0}",
				getEval("JSON.stringify(jq.Event.filterMetaData({altKey: false, ctrlKey: 0, shiftKey: '', metaKey: null}))"));
	}

	@Test
	public void clickWithShiftSendsShiftKey() {
		connect();
		waitResponse();
		getActions().keyDown(Keys.SHIFT).click(toElement(jq("$btn"))).keyUp(Keys.SHIFT).perform();
		waitResponse();
		assertEquals(String.valueOf(MouseEvent.SHIFT_KEY | MouseEvent.LEFT_CLICK), jq("$keys").text());
	}
}
