/* F110_ZK_6464_G3_PopupPositionTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 17:32:45 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G3_PopupPositionTest extends WebDriverTestCase {
	private static final String[] WIDGETS = {"smallSearchbox", "bigSearchbox", "smallCascader", "bigCascader"};
	private static final String[] CORNERS = {"topLeft", "topRight", "bottomLeft", "bottomRight", "middle"};
	// "left,top,width,height|inline width" of each popup
	private static final String[] EXPECTED = {
		"smallSearchbox topLeft 0,40,190,168|0",
		"smallSearchbox topRight 410,40,190,168|0",
		"smallSearchbox bottomLeft 0,49,190,168|0",
		"smallSearchbox bottomRight 410,49,190,168|0",
		"smallSearchbox middle 240,40,190,168|0",
		"smallSearchbox onSize 410,49,190,168|0",
		"bigSearchbox topLeft 0,40,578,380|600",
		"bigSearchbox topRight 22,40,578,380|600",
		"bigSearchbox bottomLeft 0,102,578,380|600",
		"bigSearchbox bottomRight 22,99,578,380|600",
		"bigSearchbox middle 240,40,578,380|600",
		"bigSearchbox onSize 16,257,578,380|600",
		"smallCascader topLeft 0,40,162,118|0",
		"smallCascader topRight 438,40,162,118|0",
		"smallCascader bottomLeft 0,99,162,118|0",
		"smallCascader bottomRight 438,99,162,118|0",
		"smallCascader middle 240,40,162,118|0",
		"smallCascader onSize 438,99,162,118|0",
		"bigCascader topLeft 0,40,578,288|0",
		"bigCascader topRight 22,40,578,288|0",
		"bigCascader bottomLeft 0,257,578,288|0",
		"bigCascader bottomRight 22,257,578,288|0",
		"bigCascader middle 240,40,578,288|0",
		"bigCascader onSize 16,257,578,288|0",
	};

	@Test
	public void popupRectangles() {
		openPage();
		List<String> actual = new ArrayList<>();
		for (String id : WIDGETS) {
			for (String corner : CORNERS) {
				moveTo(id, corner);
				click(jq("$" + id));
				waitResponse();
				actual.add(id + " " + corner + " " + popupRect(id));
				close(id);
				restore(id);
			}
			// onSize of an open popup
			moveTo(id, "topLeft");
			click(jq("$" + id));
			waitResponse();
			sleep(600);
			moveTo(id, "bottomRight");
			eval("zWatch.fireDown('onSize', zk.$('$" + id + "'))");
			actual.add(id + " onSize " + popupRect(id));
			close(id);
			restore(id);
		}
		assertRects(actual);
		assertNoAnyError();
	}

	@Test
	public void arrowKeyOpensAndResponseRedraws() {
		openPage();
		click(jq("$add"));
		waitResponse();
		// still closed, so only the response can have redrawn it
		assertEquals("4", getEval("jq('#' + zk.$('$smallSearchbox').uuid + '-pp li').length"));
		for (String id : new String[] {"smallSearchbox", "smallCascader"}) {
			eval("zk.$('$" + id + "').$n().focus()");
			waitResponse();
			getActions().sendKeys(Keys.ARROW_DOWN).perform();
			waitResponse();
			sleep(600);
			assertEquals("true", getEval("zk.$('$" + id + "').isOpen()"), id);
			assertEquals("true", getEval("jq('#' + zk.$('$" + id + "').uuid + '-pp').is(':visible')"), id);
			assertEquals("4", getEval("jq('#' + zk.$('$" + id + "').uuid + '-pp li').length"), id);
			close(id);
		}
		assertNoAnyError();
	}

	private void openPage() {
		driver = connect();
		driver.manage().window().setSize(new Dimension(600, 400));
		waitResponse();
	}

	private void moveTo(String id, String corner) {
		eval("(function(){window.scrollTo(0, 0);var n = zk.$('$" + id + "').$n(), c = '" + corner + "';"
				+ "n.style.position = 'absolute'; n.style.zIndex = 1;"
				+ "n.style.left = (c == 'middle' ? 240 : c.endsWith('Left') ? 0 : document.documentElement.clientWidth - n.offsetWidth) + 'px';"
				+ "n.style.top = (c.startsWith('top') || c == 'middle' ? 0 : document.documentElement.clientHeight - n.offsetHeight) + 'px';"
				+ "})()");
	}

	private void restore(String id) {
		eval("jq(zk.$('$" + id + "').$n()).css({position: '', left: '', top: '', zIndex: ''})");
	}

	private String popupRect(String id) {
		sleep(600); // slideDown
		return getEval("(function(){var p = document.getElementById(zk.$('$" + id + "').uuid + '-pp'),"
				+ "r = p.getBoundingClientRect();"
				+ "return [r.left, r.top, r.width, r.height].map(Math.round).join(',') + '|' + (parseFloat(p.style.width) || 0);})()");
	}

	private void close(String id) {
		eval("zk.$('$" + id + "').close()");
		waitResponse();
		sleep(600); // slideUp
	}

	private void assertRects(List<String> actual) {
		assertEquals(EXPECTED.length, actual.size(), actual.toString());
		List<Executable> checks = new ArrayList<>();
		for (int i = 0; i < EXPECTED.length; i++) {
			String[] e = EXPECTED[i].split("[ ,|]"), a = actual.get(i).split("[ ,|]");
			String message = "expected " + EXPECTED[i] + " but was " + actual.get(i);
			checks.add(() -> {
				assertEquals(e[0] + e[1], a[0] + a[1], message);
				for (int j = 2; j < e.length; j++)
					assertEquals(Double.parseDouble(e[j]), Double.parseDouble(a[j]), 1, message);
			});
		}
		assertAll(checks);
	}
}
