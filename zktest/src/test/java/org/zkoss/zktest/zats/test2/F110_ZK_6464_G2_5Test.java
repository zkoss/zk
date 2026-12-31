/* F110_ZK_6464_G2_5Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 16:43:18 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_5Test extends WebDriverTestCase {
	@Test
	public void testSort() {
		connect();
		assertEquals("r1 r2 r3 r4", rows("lb"));
		sortBy("lh0");
		assertEquals("r2 r4 r1 r3", rows("lb"));
		assertEquals("ascending natural natural natural", directions("lb"));
		sortBy("lh0");
		assertEquals("r3 r1 r2 r4", rows("lb"));
		sortBy("lh3");
		assertEquals("r2 r1 r4 r3", rows("lb"));
		assertEquals("natural natural natural ascending", directions("lb"));
		sortBy("lh3");
		assertEquals("r3 r4 r1 r2", rows("lb"));
		assertEquals("natural natural natural descending", directions("lb"));

		sortBy("c0");
		assertEquals("g2 g4 g1 g3", rows("grid"));
		sortBy("c0");
		assertEquals("g3 g1 g2 g4", rows("grid"));
		assertEquals("descending natural", directions("grid"));

		assertEquals("b b2 b1 a a3 a2:x a1 a2:y c", treeRows("tree"));
		sortBy("tc");
		assertEquals("a a1 a2:x a2:y a3 b b1 b2 c", treeRows("tree"));
		sortBy("tc");
		assertEquals("c b b2 b1 a a3 a2:x a2:y a1", treeRows("tree"));
		assertEquals("descending", directions("tree"));
	}

	@Test
	public void testSortByNumberAndByDirection() {
		connect();
		sortBy("nh2");
		assertEquals("n1 n3 n4 n2", rows("lbn"));
		sortBy("nh2");
		assertEquals("n3 n4 n1 n2", rows("lbn"));

		assertEquals("10 30 4 100 9", treeRows("ntree"));
		sortBy("ntc");
		assertEquals("9 10 4 30 100", treeRows("ntree"));
		sortBy("ntc");
		assertEquals("100 10 30 4 9", treeRows("ntree"));
	}

	@Test
	public void testGroupByNumberAndByDirection() {
		connect();
		group("lh3");
		assertEquals("#9 r2 #10 r1 #20 r4 #100 r3", rows("lb"));

		group("nh0");
		assertEquals("n1 n2 n3 n4", rows("lbn"));
		assertEquals("natural natural natural", directions("lbn"));
		// no ascending sorter, so it falls back to descending; the order of the groups is left unasserted
		group("nh1");
		assertEquals("#a n1, #b n3, #c n2, #d n4", groups("lbn"));
		assertEquals("natural descending natural", directions("lbn"));
		group("nh2");
		assertEquals("#10 n1 #100 n3 #20 n4 #9 n2", rows("lbn"));
		group("nh2");
		assertEquals("#100 n3 #20 n4 #10 n1 #9 n2", rows("lbn"));
		assertEquals("natural natural descending", directions("lbn"));
	}

	@Test
	public void testGroup() {
		connect();
		group("lh0");
		assertEquals("#a r2 r4 #b r1 #c r3", rows("lb"));
		group("lh1");
		assertEquals("#Kid r2 #w r4 #x r1 r3", rows("lb"));
		group("lh2");
		assertEquals("#Other r1 #v r4 #y r2 r3", rows("lb"));
		assertEquals("natural natural ascending natural", directions("lb"));
		group("lh2");
		assertEquals("#y r2 r3 #v r4 #Other r1", rows("lb"));
		assertEquals("natural natural descending natural", directions("lb"));
		group("lh2");
		assertEquals("#Other r1 #v r4 #y r2 r3", rows("lb"));
		assertEquals("natural natural ascending natural", directions("lb"));

		group("c0");
		assertEquals("#a g2 g4 #b g1 #c g3", rows("grid"));
		group("c1");
		assertEquals("#Kid g2 #m g3 #Other g4 g1", rows("grid"));
		group("c1");
		assertEquals("#Other g4 g1 #m g3 #Kid g2", rows("grid"));
		assertEquals("natural descending", directions("grid"));
		group("c1");
		assertEquals("#Kid g2 #m g3 #Other g4 g1", rows("grid"));
		assertEquals("natural ascending", directions("grid"));
	}

	private void sortBy(String header) {
		click(jq("$" + header));
		waitResponse();
	}

	private void group(String header) {
		eval("zk.$('$" + header + "').fire('onGroup')");
		waitResponse();
	}

	// The rendered rows of a listbox or grid: a row by its id, a group by its title.
	private String rows(String mesh) {
		return getEval("jq(zk.$('$" + mesh + "')).find('.z-listitem, .z-listgroup, .z-row, .z-group').map(function () {"
				+ "var w = zk.Widget.$(this);"
				+ "return w.id || '#' + w.getLabel();"
				+ "}).get().join(' ')");
	}

	// The rows of a mesh with one row per group, as "title row" pairs in title order.
	private String groups(String mesh) {
		return Arrays.stream(rows(mesh).split("(?= #)")).map(String::trim).sorted().collect(Collectors.joining(", "));
	}

	private String treeRows(String tree) {
		return getEval("jq(zk.$('$" + tree + "')).find('.z-treerow').map(function () {"
				+ "var item = zk.Widget.$(this).parent;"
				+ "return item.getLabel() + (item.id ? ':' + item.id : '');"
				+ "}).get().join(' ')");
	}

	private String directions(String mesh) {
		return getEval("function () {var s = [];"
				+ "for (var h = zk.$('$" + mesh + "').getHeadWidget().firstChild; h; h = h.nextSibling) s.push(h.getSortDirection());"
				+ "return s.join(' ');}()");
	}
}
