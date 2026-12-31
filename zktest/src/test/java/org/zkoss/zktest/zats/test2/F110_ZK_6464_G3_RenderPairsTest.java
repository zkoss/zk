/* F110_ZK_6464_G3_RenderPairsTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:58:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G3_RenderPairsTest extends WebDriverTestCase {
	@Test
	public void biglistboxBodiesKeepTheirMarkup() throws IOException {
		connect();
		waitResponse();
		click(jq("$big").find(".z-biglistbox-head-frozen .z-biglistbox-header").eq(1));
		waitResponse();
		// or the header under the pointer keeps the hover class
		getActions().moveToElement(toElement(jq("$away"))).perform();
		waitResponse();
		StringBuilder actual = new StringBuilder();
		record(actual, "rendered");

		scroll("Y", 3);
		scroll("X", 2);
		record(actual, "scrolled");

		// row 60 is outside what the client holds, so the server sends it; every column is preloaded
		scroll("Y", 60);
		scroll("X", 20);
		record(actual, "loaded");

		assertEquals(expected("Biglistbox"), actual.toString());
	}

	@Test
	public void navAndNavitemKeepTheirContent() throws IOException {
		connect();
		waitResponse();
		StringBuilder actual = new StringBuilder();
		for (String id : new String[] { "navAll", "navIcon", "navImage", "navBare", "itemAll", "itemIcon",
				"itemImage", "itemBare" }) {
			String widget = "zk.Widget.$('$" + id + "')";
			line(actual, id, widget, widget + ".domContent_()");
		}

		assertEquals(expected("Nav"), actual.toString());
	}

	private void scroll(String axis, int step) {
		eval("zk.Widget.$('$big')._doScroll" + axis + "(" + step + ")");
		sleep(200);
		waitResponse();
	}

	private void record(StringBuilder out, String state) {
		String widget = "zk.Widget.$('$big')";
		for (String body : new String[] { "colsfx", "cols", "rowsfx", "rows" })
			line(out, state + " " + body, widget, withoutA11y(widget + ".$n('" + body + "')"));
	}

	// za11y adds these, and the run without it has none
	private static String withoutA11y(String element) {
		return "function () { var n = " + element + ".cloneNode(true); jq(n).find('*').addBack().each(function () {"
				+ " var el = this; Array.from(el.attributes).forEach(function (a) {"
				+ "  if (/^(aria-.*|role|tabindex)$/.test(a.name) || (a.name == 'id' && el.tagName == 'TR'))"
				+ "   el.removeAttribute(a.name); }); }); return n.outerHTML; }()";
	}

	// the uuid differs from run to run
	private void line(StringBuilder out, String key, String widget, String html) {
		out.append(key).append('\t')
				.append(getEval("(" + html + ").split(" + widget + ".uuid).join('UUID')")).append('\n');
	}

	private String expected(String name) throws IOException {
		try (InputStream in = getClass().getResourceAsStream("F110_ZK_6464_G3_RenderPairs_" + name + ".txt")) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
