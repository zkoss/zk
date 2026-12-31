/* F110_ZK_6464_G2_2Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:26:01 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_6464_G2_2Test extends WebDriverTestCase {
	private static final String[][] BOXES = {
		{"sp", "z-spinner"}, {"dsp", "z-doublespinner"}, {"cb", "z-combobox"}, {"tb", "z-timebox"}, {"db", "z-datebox"}
	};

	private void assertButtonShown(boolean shown) {
		for (String[] box : BOXES) {
			JQuery btn = jq(widget("$" + box[0]).$n("btn"));
			JQuery inp = jq(widget("$" + box[0]).$n("real"));
			assertEquals(shown, btn.isVisible(), box[0] + ": button visible");
			assertEquals(!shown, btn.hasClass(box[1] + "-disabled"), box[0] + ": button class");
			assertEquals(!shown, inp.hasClass(box[1] + "-input-full"), box[0] + ": input class");
		}
	}

	@Test
	public void testButtonVisible() {
		connect();
		assertButtonShown(true);
		click(jq("$toggle"));
		waitResponse();
		assertButtonShown(false);
		click(jq("$toggle"));
		waitResponse();
		assertButtonShown(true);
	}

	@Test
	public void testInplaceEnter() {
		connect();
		for (String[] box : BOXES) {
			String id = box[0] + "In", inplace = box[1] + "-inplace";
			assertTrue(jq("$" + id).hasClass(inplace), id + " starts in the inplace look");
			getActions().click(toElement(jq(widget("$" + id).$n("real")))).perform();
			waitResponse();
			assertFalse(jq("$" + id).hasClass(inplace), id + " leaves the inplace look when focused");
			getActions().sendKeys(Keys.ENTER).perform();
			waitResponse();
			assertTrue(jq("$" + id).hasClass(inplace), id + ": Enter gives the inplace look back");
			getActions().sendKeys(Keys.ARROW_RIGHT).perform();
			waitResponse();
			assertFalse(jq("$" + id).hasClass(inplace), id + ": another key takes the inplace look away");
		}
	}

	@Test
	public void testInplaceSimulatedKey() {
		connect();
		// With no widget focused, a key is passed to the root widgets as a simulated one.
		eval("function () { zk.invokeFirstRootForAfterKeyDown = true; document.activeElement.blur();"
				+ " var e = new KeyboardEvent('keydown', {key: 'a', bubbles: true}), code = {get: function () { return 65; }};"
				+ " Object.defineProperty(e, 'keyCode', code); Object.defineProperty(e, 'which', code);"
				+ " document.body.dispatchEvent(e); }()");
		waitResponse();
		for (String[] box : BOXES)
			assertTrue(jq("$" + box[0] + "Root").hasClass(box[1] + "-inplace"), box[0] + "Root keeps the inplace look");
	}

	// Per alias: returns this, its getter returns getValue(), same time and text as setValue, holds the time set.
	private String aliasRecord(String id) {
		return getEval("function () {"
				+ " var w = zk.Widget.$('$" + id + "'), inp = w.getInputNode(), tz = w.getTimeZone(), out = [];"
				+ " ['ZonedDateTime', 'LocalDateTime', 'LocalDate', 'LocalTime'].forEach(function (k, i) {"
				+ "  [false, true].forEach(function (fromServer) {"
				+ "   var d = Dates.newInstance([2021, 4, 6 + i, 7 + i, 8 + i, fromServer ? 9 : 19], tz),"
				+ "    ret = w['setValueIn' + k](d, fromServer), time = w.getValue().getTime(), text = inp.value,"
				+ "    same = w['getValueIn' + k]() === w.getValue();"
				+ "   w.setValue(Dates.newInstance([2000, 0, 1, 0, 0, 0], tz), true);"
				+ "   w.setValue(Dates.newInstance([2021, 4, 6 + i, 7 + i, 8 + i, fromServer ? 9 : 19], tz), fromServer);"
				+ "   out.push(k + (fromServer ? '/server' : '') + ':' + [ret === w, same, time === w.getValue().getTime(),"
				+ "    text === inp.value, time === d.getTime()].join(','));"
				+ "  });"
				+ " });"
				+ " return out.join(';');"
				+ "}()");
	}

	@Test
	public void testValueAliases() {
		connect();
		String expected = "ZonedDateTime:true,true,true,true,true;ZonedDateTime/server:true,true,true,true,true;"
				+ "LocalDateTime:true,true,true,true,true;LocalDateTime/server:true,true,true,true,true;"
				+ "LocalDate:true,true,true,true,true;LocalDate/server:true,true,true,true,true;"
				+ "LocalTime:true,true,true,true,true;LocalTime/server:true,true,true,true,true";
		assertEquals(expected, aliasRecord("db"));
		assertEquals(expected, aliasRecord("tb"));
	}
}
