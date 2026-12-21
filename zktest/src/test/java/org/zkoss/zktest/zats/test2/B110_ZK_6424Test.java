/* B110_ZK_6424Test.java

		Purpose:

		Description:

		History:
				Mon Dec 21 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6424Test extends WebDriverTestCase {
	private static final String HEADERS = "jq('.z-listheader, .z-column')";

	@Test
	public void test() {
		connect();
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		waitStable();

		String loaded = widths();
		eval("function () { jq('@listbox, @grid').each(function () { zk.Widget.$(this).syncSize(); }); }()");
		waitResponse();
		String[] before = getEval("window.zk6424Before").split(",");
		String[] after = loaded.split(",");
		for (int i = 0; i < after.length; i++)
			assertTrue(Integer.parseInt(after[i]) > Integer.parseInt(before[i]),
					"header " + i + " should be wider than before the font loaded");
		assertEquals(widths(), loaded, "a header should be as wide as a forced re-measure makes it");
		assertEquals("true", getEval("function () { var fits = true;"
				+ " jq('.z-listheader-content, .z-column-content').each(function () {"
				+ " if (this.scrollWidth > this.clientWidth) fits = false; }); return fits; }()"),
				"no header content should overflow its box");
	}

	@Test
	public void testUnrelatedFont() {
		connect();
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		waitStable();
		String loaded = widths();
		int fired = Integer.parseInt(getEval("window.zk6424Fired"));
		eval("function () { window.zk6424Sync = 0; jq('@listbox, @grid').each(function () {"
				+ " var w = zk.Widget.$(this), sync = w.syncSize;"
				+ " w.syncSize = function () { window.zk6424Sync++; return sync.apply(this, arguments); }; }); }()");

		click(jq("@button"));
		waitUntil(() -> "true".equals(getEval("window.zk6424OtherLoaded === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		assertEquals(loaded, widths(), "a font no header uses must not change the header widths");
		assertEquals("0", getEval("window.zk6424Sync"), "no header width changed, so the mesh must not sync its size");
		assertEquals(8, loaded.split(",").length);
	}

	@Test
	public void testIconOnlyHeader() {
		connect("/test2/B110-ZK-6424-2.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));

		String[] before = getEval("window.zk6424Before").split(",");
		assertEquals(2, before.length);
		waitUntil(() -> {
			String[] after = getEval("function () { var w = []; jq('.z-listcell, .z-row-inner').each(function () {"
					+ " w.push(jq(this).outerWidth()); }); return w.join(); }()").split(",");
			for (int i = 0; i < after.length; i++)
				if (Integer.parseInt(after[i]) <= Integer.parseInt(before[i]))
					return false;
			return true;
		}); // a cell widens only if the mesh re-measures after the font loads
		assertEquals("true", getEval("function () { var fits = true;"
				+ " jq('.z-listcell-content, .z-row-content').each(function () {"
				+ " if (this.scrollWidth > this.clientWidth) fits = false; }); return fits; }()"),
				"no cell content should overflow its box");
	}

	@Test
	public void testNoStrayFakeRow() {
		connect("/test2/B110-ZK-6424-3.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > 0);
		waitResponse();
		assertEquals(0, jq("$grouped").find("[id$=-fakeRow]").length(), "the font check must leave no fakeRow behind");
	}

	@Test
	public void testClippedCellSettles() {
		connect("/test2/B110-ZK-6424-3.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > 0);
		waitResponse();
		assertEquals("true", getEval("jq('$clipped .z-row-content')[0].scrollWidth > jq('$clipped .z-row-content')[0].clientWidth"),
				"the cell must stay clipped");
		int fired = Integer.parseInt(getEval("window.zk6424Fired"));
		click(jq("@button"));
		waitUntil(() -> "true".equals(getEval("window.zk6424OtherLoaded === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		waitResponse();
		assertTrue(Integer.parseInt(getEval("window.zk6424Sync")) <= 1,
				"a cell that stays clipped must not sync again on every font event");
	}

	@Test
	public void testLateRow() {
		assertRemeasured("lateRow");
	}

	@Test
	public void testGroupAsFirstRow() {
		assertRemeasured("grouped");
	}

	@Test
	public void testFooter() {
		assertRemeasured("footer");
	}

	@Test
	public void testWrappingCell() {
		assertRemeasured("wrap");
	}

	@Test
	public void testNarrowerFont() {
		assertRemeasured("narrow");
	}

	@Test
	public void testSizedByContent() {
		assertRemeasured("sized");
	}

	@Test
	public void testColumnFollowingMeshWidth() {
		loadFonts();
		assertEquals(getEval("zk6424Before.percent"), getEval("zk6424Widths().percent"),
				"a column that fills the mesh must not grow when a font loads");
	}

	@Test
	public void testHiddenWhileLoading() {
		assertRemeasured("hiddenTab");
	}

	@Test
	public void testFontLoadedDuringAnother() {
		connect("/test2/B110-ZK-6424-5.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424SlowFailed === true")));
		assertEquals("true", getEval("window.zk6424LoadedFirst"), "the header font must load during the slow one");
		int before = Integer.parseInt(getEval("window.zk6424Before"));
		waitUntil(() -> jq("@listheader").outerWidth() > before);
	}

	private void loadFonts() {
		connect("/test2/B110-ZK-6424-4.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		sleep(500); // longer than the debounce of the font event
		click(jq("$tab1"));
		waitResponse();
	}

	private void assertRemeasured(String id) {
		loadFonts();
		String width = "zk6424Widths()." + id;
		String before = getEval("zk6424Before." + id), after = getEval(width);
		eval("zk.Widget.$('$" + id + "').syncSize()");
		waitResponse();
		String expected = getEval(width);
		assertNotEquals(before, expected, "the font must change the width of the column");
		assertEquals(expected, after, "the column should be as wide as a forced re-measure makes it");
	}

	private String widths() {
		return getEval("function () { var w = []; " + HEADERS + ".each(function () {"
				+ " w.push(jq(this).outerWidth()); }); return w.join(); }()");
	}

	// the font event is debounced and polls are 500 ms apart: two equal reads mean it has settled
	private void waitStable() {
		String[] last = {""};
		waitUntil(() -> {
			String now = widths();
			boolean stable = now.equals(last[0]);
			last[0] = now;
			return stable;
		});
	}

	private void waitUntil(BooleanSupplier condition) {
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> condition.getAsBoolean());
	}
}
