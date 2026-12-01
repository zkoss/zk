package org.zkoss.zktest.zats.test2;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.interactions.Actions;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B80_ZK_2772_2Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		eval("recordColsWidth()");
		click(jq(".z-column").eq(5));
		waitResponse();
		var cols = jq(".z-column");
		for (int i = 0; i < 20; i++) {
			assertEquals(parseInt(getEval("getRecordedColWidth(" + i + ")")), cols.eq(i).outerWidth(), 1);
		}
		jq(jq(jq(".z-grid")).find(".z-frozen").toWidget().$n("scrollX")).toElement().set("scrollLeft", "" + 1000);
		waitResponse();
		click(jq(".z-column").last());
		waitResponse();
		cols = jq(".z-column");
		for (int i = 0; i < 20; i++) {
			if (i < 5 || i > 18) {
				assertEquals(parseInt(getEval("getRecordedColWidth(" + i + ")")), cols.eq(i).outerWidth(), 1);
			}
		}
		jq(jq(jq(".z-grid")).find(".z-frozen").toWidget().$n("scrollX")).toElement().set("scrollLeft", "" + -1000);
		waitResponse();
		JQuery column7 = jq(".z-column").eq(6);
		int colWidth = column7.outerWidth();
		Actions actions = getActions();
		actions.moveToElement(driver.findElement(column7)).moveByOffset(colWidth / 2 - 2, 0).clickAndHold().moveByOffset(-50, 0).release().perform();
		waitResponse();
		int colWidthAfter = column7.outerWidth();
		assertThat("resize failed", colWidthAfter, lessThan(colWidth));
		eval("recordColsWidth()");
		click(column7);
		waitResponse();
		cols = jq(".z-column");
		for (int i = 0; i < 20; i++) {
			assertEquals(parseInt(getEval("getRecordedColWidth(" + i + ")")), cols.eq(i).outerWidth(), 1);
		}
	}
}
