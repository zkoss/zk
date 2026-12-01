package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B80_ZK_2882Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		click(jq(".z-grid:eq(0) .z-combobox-button").eq(0));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		click(jq(".z-grid:eq(0) .z-combobox-button").eq(1));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		click(jq(".z-grid:eq(0) .z-combobox-button").eq(2));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		JQuery inputs = jq("input");
		int index = 0;
		while (index < 12) {
			assertEquals("222", inputs.eq(index).val());
			index += 1;
		}

		click(jq(".z-grid:eq(1) .z-combobox-button").eq(0));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(0));
		waitResponse();
		click(jq(".z-grid:eq(1) .z-combobox-button").eq(1));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(0));
		waitResponse();
		click(jq(".z-grid:eq(1) .z-combobox-button").eq(2));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(0));
		waitResponse();
		index = 0;
		while (index < 12) {
			assertEquals("111", inputs.eq(index).val());
			index += 1;
		}

		click(jq(".z-grid:eq(2) .z-combobox-button").eq(0));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		click(jq(".z-grid:eq(2) .z-combobox-button").eq(1));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		click(jq(".z-grid:eq(2) .z-combobox-button").eq(2));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(1));
		waitResponse();
		index = 0;
		while (index < 12) {
			assertEquals("222", inputs.eq(index).val());
			index += 1;
		}

		click(jq(".z-grid:eq(3) .z-combobox-button").eq(0));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(2));
		waitResponse();
		click(jq(".z-grid:eq(3) .z-combobox-button").eq(1));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(2));
		waitResponse();
		click(jq(".z-grid:eq(3) .z-combobox-button").eq(2));
		waitResponse();
		click(jq(".z-combobox-popup.z-combobox-open .z-comboitem").eq(2));
		waitResponse();
		index = 0;
		while (index < 12) {
			assertEquals("333", inputs.eq(index).val());
			index += 1;
		}
		assertFalse(hasError());
	}
}