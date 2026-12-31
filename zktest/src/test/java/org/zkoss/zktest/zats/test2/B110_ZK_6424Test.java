/* B110_ZK_6424Test.java

		Purpose:

		Description:

		History:
				Mon Dec 21 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6424Test extends WebDriverTestCase {
	private static final String HEADERS = "jq('.z-listheader, .z-column')";

	// a page's fonts hold up its load event, and the tests act before they arrive
	@Override
	protected ChromeOptions getWebDriverOptions() {
		ChromeOptions options = super.getWebDriverOptions();
		options.setPageLoadStrategy(PageLoadStrategy.EAGER);
		return options;
	}

	@Test
	public void test() {
		connect();
		waitResponse();
		assertLoadingAtMount();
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
		eval("function () { window.zk6424Sized = 0; jq('@listbox, @grid').each(function () {"
				+ " var w = zk.Widget.$(this), size = w._calcSize;"
				+ " w._calcSize = function () { window.zk6424Sized++; return size.apply(this, arguments); }; }); }()");

		click(jq("@button"));
		waitUntil(() -> "true".equals(getEval("window.zk6424OtherLoaded === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		assertEquals(loaded, widths(), "a font no header uses must not change the header widths");
		assertEquals("0", getEval("window.zk6424Sized"), "no header width changed, so no mesh must size itself again");
		assertEquals(8, loaded.split(",").length);
	}

	@Test
	public void testNoTraceOfFontCheck() {
		connect("/test2/B110-ZK-6424-2.zul");
		waitResponse();
		assertLoadingAtMount();
		waitUntil(() -> "true".equals(getEval("window.zk6424Seen.loaded !== undefined")));
		waitResponse();
		assertTrue(Integer.parseInt(getEval("window.zk6424Measured")) > 0, "the font check must measure the grid");
		assertEquals(0, jq("$grouped").find("[id$=-fakeRow]").length(), "the font check must leave no fakeRow behind");
		assertEquals(getEval("window.zk6424TraceAtMount"), getEval("zk6424Trace()"), "the font check must leave the grid as it was");
	}

	@Test
	public void testClippedCellSettles() {
		connect("/test2/B110-ZK-6424-2.zul");
		waitResponse();
		assertLoadingAtMount();
		waitUntil(() -> "true".equals(getEval("window.zk6424Seen.loaded !== undefined")));
		assertEquals("true", getEval("jq('$clipped .z-row-content')[0].scrollWidth > jq('$clipped .z-row-content')[0].clientWidth"),
				"the cell must stay clipped");
		assertEquals("true", getEval("window.zk6424Seen.loading !== undefined"), "one check must follow each font");
		assertEquals(getEval("window.zk6424Seen.loading"), getEval("window.zk6424Seen.loaded"),
				"a cell that stays clipped must not size the grid on every font event");
	}

	@Test
	public void testFontLoadedBeforeMount() {
		connect("/test2/B110-ZK-6424-2.zul");
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Seen.loaded !== undefined && !!window.zk6424Early")));
		sleep(500); // longer than the debounce of the font event
		click(jq("$mount"));
		waitResponse();
		waitUntil(() -> jq("$early").exists() && Integer.parseInt(getEval("window.zk6424Fired")) > 0);
		assertEquals("0", getEval("window.zk6424Changes"), "a grid measured with the loaded font must not be measured again");
	}

	@Test
	public void testLikeMountedAfterFont() {
		loadFonts();
		assertAll(Stream.of("hiddenTab", "lateRow", "grouped", "footer", "wrap", "narrow", "sized", "flexOne",
				"columnsOverCenter", "plainInCenter", "frozenSmooth", "frozenStepped",
				"frozenStarted", "inShare", "centeredBlock", "fullWidth").map(id -> () -> assertAsLaterCopy(id)));
	}

	@Test
	public void testKeptWhereSizeFollowsColumns() {
		loadFonts();
		assertAll(Stream.of("plainMin", "tallerDiv", "noRoomInMin", "inNorth", "nested", "flexCell",
				"inLayout", "roomInBox", "twin1", "twin2", "capped1", "capped2", "floored", "inCard", "centered",
				"overridden", "basis", "inNarrowRow", "ratio", "ratioNarrow", "centeredNarrow",
				"autoMargin", "cappedPage", "wrappedColumn", "sidebar", "inContents", "fitContent",
				"inlineSidebar", "basisInPercent").map(id -> () -> assertKept(id)));
	}

	@Test
	public void testWithoutComputedStyleMap() {
		connect("/test2/B110-ZK-6424-3.zul");
		waitResponse();
		assertLoadingAtMount();
		// stands for Firefox before 161
		eval("delete Element.prototype.computedStyleMap");
		assertEquals("loading", getEval("zk6424Faces('ZK6424Wide')[0].status"), "the map must be gone before the font arrives");
		showCopies();
		assertAll(
				() -> assertKept("centered"),
				() -> assertKept("overridden"),
				() -> assertKept("autoMargin"),
				() -> assertKept("fitContent"),
				() -> assertKept("narrow"),
				() -> assertKept("centeredBlock"),
				() -> assertKept("fullWidth"),
				() -> assertKept("sized"));
	}

	@Test
	public void testChangedContent() {
		connect("/test2/B110-ZK-6424-5.zul");
		waitResponse();
		waitUntil(() -> !getEval("zk6424Status()").contains("loading"));
		sleep(500); // longer than the debounce of the font event
		assertEquals("unloaded", getEval("zk6424Status('ZK6424Declared')"));
		int before = jq("@column").outerWidth(), fired = Integer.parseInt(getEval("window.zk6424Fired"));

		click(jq("$change"));
		waitResponse();
		waitUntil(() -> "loaded".equals(getEval("zk6424Status('ZK6424Declared')")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		waitResponse();
		assertEquals(before, jq("@column").outerWidth(), "a font used only by later content must not resize the column");
	}

	@Test
	public void testFontAddedLater() {
		connect("/test2/B110-ZK-6424-5.zul");
		waitResponse();
		waitUntil(() -> !getEval("zk6424Status()").contains("loading"));
		sleep(500); // longer than the debounce of the font event
		String widths = widths();
		int fired = Integer.parseInt(getEval("window.zk6424Fired"));

		click(jq("$add"));
		waitResponse();
		waitUntil(() -> "true".equals(getEval("window.zk6424Added === true")));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		waitResponse();
		assertEquals(widths, widths(), "a font that nothing uses must not bring in the changed content");
	}

	@Test
	public void testFontLoadedDuringAnother() {
		connect("/test2/B110-ZK-6424-4.zul");
		waitResponse();
		assertLoadingAtMount();
		waitUntil(() -> "true".equals(getEval("window.zk6424Before !== undefined")));
		String[] before = getEval("window.zk6424Before").split(",");
		waitUntil(() -> Integer.parseInt(getEval("zk6424Widths()").split(",")[0]) > Integer.parseInt(before[0]));
		assertEquals("false", getEval("window.zk6424Checks !== undefined"),
				"a font that is still loading must not hold up the header for long");
		waitUntil(() -> "true".equals(getEval("window.zk6424Checks !== undefined")));
		assertEquals("1", getEval("window.zk6424Checks"), "fonts that load one after another must share one check");
		waitUntil(() -> Integer.parseInt(getEval("zk6424Widths()").split(",")[1]) > Integer.parseInt(before[1]));
	}

	@Test
	public void testFontLoadedDuringDrag() {
		connect("/test2/B110-ZK-6424-6.zul");
		waitResponse();
		assertLoadingAtMount();
		JQuery header = jq("@listheader").eq(1);
		int width = header.outerWidth();
		getActions().moveToElement(toElement(header), width / 2 - 2, 0).clickAndHold().moveByOffset(60, 0).perform();
		assertEquals("loading", getEval("zk6424Faces('ZK6424Font')[0].status"), "the drag must start before the font arrives");
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		sleep(500); // longer than the debounce of the font event
		getActions().moveByOffset(10, 0).release().perform();
		waitResponse();
		sleep(500);
		assertEquals(width + 70, header.outerWidth(), 2, "the dragged edge must be where it was released");
	}

	@Test
	public void testKeptWhereScrolled() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("function () { jq('.box').scrollTop(1000); zk.Widget.$('$body').ebody.scrollTop = 30; jq('.cellText').scrollTop(20);"
				+ " zk.Widget.$('$frozen').frozen.setStart(1); jq('$beside').scrollLeft(10000); }()");
		String beside = getEval("jq('$beside').scrollLeft()");
		assertNotEquals("0", beside, "the box in the row must be scrolled");
		String box = widths("jq('$box @column')"), body = widths("jq('$body @column')"), cell = widths("jq('$cell @column')"),
				frozen = widths("jq('$frozen @column')"), still = widths("jq('$still @column')"),
				scrolls = getEval("zk6424Scrolls()");
		assertTrue(scrolls.matches("0,[1-9]\\d*,30,20"), "the three boxes must be scrolled, not the page: " + scrolls);
		assertEquals("loading", getEval("zk6424Face().status"), "the boxes must be scrolled before the font arrives");

		waitForPass();
		assertAll(
				() -> assertEquals(box + ";" + body + ";" + cell + ";" + frozen, widths("jq('$box @column')") + ";"
						+ widths("jq('$body @column')") + ";" + widths("jq('$cell @column')") + ";" + widths("jq('$frozen @column')"),
						"a grid that is scrolled, holds something scrolled or is held by it must keep its widths"),
				() -> assertNotEquals(still, widths("jq('$still @column')"), "a grid apart from what is scrolled must fit the font"),
				() -> assertEquals("1", getEval("zk.Widget.$('$frozen').frozen.getStart()"), "the frozen must stay scrolled"),
				() -> assertEquals(scrolls, getEval("zk6424Scrolls()"), "nothing may be scrolled"),
				() -> assertEquals(beside, getEval("jq('$beside').scrollLeft()"),
						"the box in the row must stay scrolled to its end"),
				() -> assertEquals("true", getEval("function () { var n = jq('$beside')[0];"
						+ " return n.scrollLeft + n.clientWidth >= n.scrollWidth - 1; }()"),
						"the grid in the row must not narrow the box away from its end"));

		eval("function () { jq('.box').scrollTop(0); zk.Widget.$('$body').ebody.scrollTop = 0; jq('.cellText').scrollTop(0);"
				+ " jq('$beside').scrollLeft(0); zk.Widget.$('$frozen').frozen.setStart(0); }()");
		sleep(500); // longer than the wait for the scrolling to stop
		String refit = widths("jq('$box @column')") + ";" + widths("jq('$body @column')");
		assertAll(
				() -> assertNotEquals(box, widths("jq('$box @column')"), "scrolled back, the grid in the box must fit the font"),
				() -> assertNotEquals(body, widths("jq('$body @column')"), "scrolled back, the grid must fit the font"));
		eval("function () { zk.Widget.$('$box').syncSize(); zk.Widget.$('$body').syncSize(); }()");
		waitResponse();
		assertEquals(refit, widths("jq('$box @column')") + ";" + widths("jq('$body @column')"),
				"a grid should be as wide as a forced re-measure makes it");
	}

	@Test
	public void testRefittedBesideScrolledStrip() {
		connect("/test2/B110-ZK-6424-10.zul");
		waitResponse();
		assertLoadingAtMount();
		String strip = getEval("zk6424Scrolled('strip')"), list = getEval("zk6424Scrolled('list')"),
				listWidths = widths("jq('$list @listheader')"), inTab = widths("jq('$inTab @column')"),
				plain = widths("jq('$plain @column')");
		assertNotEquals("", strip, "the tab strip must be scrolled to its last tab");
		assertNotEquals("", list, "the list must be scrolled to its selected item");
		assertEquals("loading", getEval("zk6424Face().status"), "both must be scrolled before the font arrives");

		waitForPass();
		assertAll(
				() -> assertNotEquals(inTab, widths("jq('$inTab @column')"), "the grid in the tab must fit the font"),
				() -> assertNotEquals(plain, widths("jq('$plain @column')"), "the grid below must fit the font"),
				() -> assertEquals(listWidths, widths("jq('$list @listheader')"), "the scrolled list must keep its widths"),
				() -> assertEquals(strip, getEval("zk6424Scrolled('strip')"), "the tab strip must stay scrolled"),
				() -> assertEquals(list, getEval("zk6424Scrolled('list')"), "the list must stay scrolled"));
		String fitted = widths("jq('$inTab @column')") + ";" + widths("jq('$plain @column')");
		eval("function () { zk.Widget.$('$inTab').syncSize(); zk.Widget.$('$plain').syncSize(); }()");
		waitResponse();
		assertEquals(fitted, widths("jq('$inTab @column')") + ";" + widths("jq('$plain @column')"),
				"a grid should be as wide as a forced re-measure makes it");
	}

	@Test
	public void testKeptWithScrolledFrozen() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("zk.Widget.$('$frozen').frozen.setStart(1)");
		String frozen = widths("jq('$frozen @column')");
		JQuery still = jq("$still @column").eq(0);
		int width = still.outerWidth();
		assertEquals("loading", getEval("zk6424Face().status"), "the frozen must be moved before the font arrives");

		waitUntil(() -> still.outerWidth() > width); // one pass follows the font for every mesh
		waitStable();
		assertEquals(frozen, widths("jq('$frozen @column')"), "a grid with a scrolled frozen must keep its widths");
		assertEquals("1", getEval("zk.Widget.$('$frozen').frozen.getStart()"), "the frozen must stay scrolled");
	}

	@Test
	public void testRefitOnScrolledPage() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("window.scrollTo(0, 100)");
		String[] grids = {"box", "body", "cell", "frozen", "still"};
		String[] widths = Stream.of(grids).map(id -> widths("jq('$" + id + " @column')")).toArray(String[]::new);
		String scrolls = getEval("zk6424Scrolls()"), top = getEval("zk6424Tops()").split(",")[0];
		assertEquals("100,0,0,0", scrolls);
		assertTrue(Double.parseDouble(top) > 0, "the first grid must be below the top of the window");
		assertEquals("loading", getEval("zk6424Face().status"), "the page must be scrolled before the font arrives");

		waitForPass();
		assertAll(Stream.concat(IntStream.range(0, grids.length).<Executable>mapToObj(i -> () -> assertNotEquals(widths[i],
						widths("jq('$" + grids[i] + " @column')"), grids[i] + ": a grid below the top of the window must fit the font")),
				Stream.<Executable>of(
						() -> assertEquals(scrolls, getEval("zk6424Scrolls()"), "nothing may be scrolled"),
						() -> assertEquals(top, getEval("zk6424Tops()").split(",")[0], "what is above the grids must stay in place"))));
	}

	@Test
	public void testKeptOnScrolledPageWithoutAnchoring() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		// stands for a browser without scroll anchoring
		eval("function () { var supports = CSS.supports; CSS.supports = function (property) {"
				+ " return property != 'overflow-anchor' && supports.apply(CSS, arguments); }; }()");
		assertEquals("false", getEval("CSS.supports('overflow-anchor', 'auto')"));
		eval("window.scrollTo(0, 100)");
		String widths = widths(), scrolls = getEval("zk6424Scrolls()"), tops = getEval("zk6424Tops()");
		assertEquals("100,0,0,0", scrolls);
		assertEquals("loading", getEval("zk6424Face().status"), "the page must be scrolled before the font arrives");

		waitForPass();
		assertAll(
				() -> assertEquals(widths, widths(), "a grid on a scrolled page must keep its widths"),
				() -> assertEquals(scrolls, getEval("zk6424Scrolls()"), "nothing may be scrolled"),
				() -> assertEquals(tops, getEval("zk6424Tops()"), "the grids must stay in place"));
	}

	@Test
	public void testKeptAboveScrolledPageUntilScrolledBack() {
		connect("/test2/B110-ZK-6424-11.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("window.scrollTo(0, jq('$below').offset().top - 100)");
		String above = widths("jq('$above @column')"), below = widths("jq('$below @column')"),
				scroll = getEval("document.scrollingElement.scrollTop"), top = getEval("jq('$below')[0].getBoundingClientRect().top");
		assertTrue(Double.parseDouble(getEval("jq('$above')[0].getBoundingClientRect().bottom")) < 0,
				"the first grid must be out of view above");
		assertFontsLoading();

		waitForPass();
		assertAll(
				() -> assertNotEquals(below, widths("jq('$below @column')"), "the grid in view must fit the font"),
				() -> assertEquals(above, widths("jq('$above @column')"), "the grid out of view above must keep its widths"),
				() -> assertEquals(scroll, getEval("document.scrollingElement.scrollTop"), "the page must stay scrolled"),
				() -> assertEquals(top, getEval("jq('$below')[0].getBoundingClientRect().top"), "the grid in view must stay in place"),
				() -> assertEquals("1,1", listeners(), "the grid out of view must wait for a scroll"));

		eval("window.scrollTo(0, 0)");
		sleep(500); // longer than the wait for the scrolling to stop
		assertNotEquals(above, widths("jq('$above @column')"), "scrolled back, the first grid must fit the font");
		assertEquals("0,0", listeners(), "nothing must wait for a scroll any more");
	}

	@Test
	public void testInScrolledBoxes() {
		connect("/test2/B110-ZK-6424-11.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("function () { jq('$down').scrollTop(50); jq('$past').scrollTop(300); jq('$reverse').scrollTop(-50);"
				+ " jq('$side').scrollLeft(100); jq('$end').scrollTop(10000); }()");
		String[] kept = {"inPast", "inReverse", "inSide", "atEnd"};
		String[] widths = Stream.of(kept).map(id -> widths("jq('$" + id + " @column')")).toArray(String[]::new);
		String down = widths("jq('$inDown @column')"), boxes = boxScrolls(), tops = topsInBoxes();
		assertEquals("0:50,0:300,0:-50,100:0", boxes.substring(0, boxes.lastIndexOf(',')));
		assertEquals("true", getEval("function () { var n = jq('$end')[0]; return n.scrollTop > 0"
				+ " && n.scrollTop + n.clientHeight >= n.scrollHeight - 1; }()"), "the last box must be at its end");
		String[] at = tops.split(",");
		assertTrue(Double.parseDouble(at[0]) > 0 && Double.parseDouble(at[1]) < -100 && Double.parseDouble(at[2]) > 0
				&& Double.parseDouble(at[4]) > 0, "only the grid of the second box may be above its view: " + tops);
		assertFontsLoading();

		waitForPass();
		assertAll(Stream.concat(IntStream.range(0, kept.length).<Executable>mapToObj(i -> () -> assertEquals(widths[i],
						widths("jq('$" + kept[i] + " @column')"), kept[i] + " must keep its widths")),
				Stream.<Executable>of(
						() -> assertNotEquals(down, widths("jq('$inDown @column')"), "the grid in view must fit the font"),
						() -> assertEquals(boxes, boxScrolls(), "no box may be scrolled"),
						() -> assertEquals(tops, topsInBoxes(), "no grid may move in its box"))));
	}

	@Test
	public void testRefitInModalWindowOnScrolledPage() {
		connect("/test2/B110-ZK-6424-11.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("function () { window.scrollTo(0, 300); zk.Widget.$('$win').doModal(); }()");
		waitResponse();
		String widths = widths("jq('$inWin @column')"), scroll = getEval("document.scrollingElement.scrollTop");
		assertEquals("300", scroll);
		assertTrue(Double.parseDouble(getEval("jq('$win')[0].getBoundingClientRect().top")) > 0, "the window must be in view");
		assertFontsLoading();

		waitForPass();
		assertNotEquals(widths, widths("jq('$inWin @column')"), "the grid in the window must fit the font");
		assertEquals(scroll, getEval("document.scrollingElement.scrollTop"), "the page must stay scrolled");
	}

	@Test
	public void testDetachedStopsWaiting() {
		connect("/test2/B110-ZK-6424-11.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("jq('$past').scrollTop(300)");
		String widths = widths("jq('$inPast @column')");
		assertFontsLoading();

		waitForPass();
		assertEquals(widths, widths("jq('$inPast @column')"), "the grid out of view must keep its widths");
		assertEquals("1,1", listeners(), "the grid out of view must wait for a scroll");
		eval("function () { var w = zk.Widget.$('$inPast'), fonts = w._onFontsLoaded; window.zk6424Calls = 0;"
				+ " w._onFontsLoaded = function () { zk6424Calls++; return fonts.apply(this, arguments); }; w.detach(); }()");
		assertEquals("0,0", listeners(), "a detached grid must not wait for a scroll");
		eval("jq('$past').scrollTop(0)");
		sleep(500); // longer than the wait for the scrolling to stop
		assertEquals("0", getEval("zk6424Calls"), "a detached grid must not be measured");
		assertNoAnyError();
	}

	@Test
	public void testKeptWithScrolledShadowRoot() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("zk6424Shadow().scrollLeft = 10000");
		String scroll = getEval("zk6424Shadow().scrollLeft");
		assertNotEquals("0", scroll, "the box in the shadow root must be scrolled");
		JQuery still = jq("$still @column").eq(0);
		int width = still.outerWidth();
		assertEquals("loading", getEval("zk6424Face().status"), "the box must be scrolled before the font arrives");

		waitUntil(() -> still.outerWidth() > width); // one pass follows the font for every mesh
		waitStable();
		assertEquals(scroll, getEval("zk6424Shadow().scrollLeft"), "the box in the shadow root must stay scrolled to its end");
	}

	@Test
	public void testKeptOnSwipedPage() {
		connect("/test2/B110-ZK-6424-7.zul");
		waitResponse();
		assertLoadingAtMount();
		// stands for a zoomed phone page swiped down, which no element reports as scrolled
		eval("Object.defineProperty(visualViewport, 'offsetTop', {value: 300})");
		String widths = widths();
		assertEquals("loading", getEval("zk6424Face().status"), "the page must be swiped before the font arrives");

		waitForPass();
		assertEquals(widths, widths(), "a grid on a swiped page must keep its widths");
	}

	@Test
	public void testMenubarRefitted() {
		openBars();
		assertEquals("false", getEval("!!zk.Widget.$('$bar')._scrolling"), "the menus must fit before the font loads");

		loadFont("ZK6424Wide");
		assertEquals("true", getEval("!!zk.Widget.$('$bar')._scrolling"), "the menubar must scroll");
		assertTrue(jq("$bar .z-menubar-right").isVisible(), "the scroll arrows must be shown");
		assertNotEquals("", getEval("jq('$bar .z-menubar-body')[0].style.width"));
		for (int i = 0; i < 5; i++) {
			click(jq("$bar .z-menubar-right"));
			sleep(500); // the arrow scrolls with an animation
		}
		assertTrue(Boolean.parseBoolean(getEval("jq('$bar .z-menuitem').last()[0].getBoundingClientRect().right"
				+ " <= jq('$bar .z-menubar-body')[0].getBoundingClientRect().right + 1")), "the last menu must be reachable");
	}

	@Test
	public void testToolbarRefitted() {
		openBars();
		assertEquals(0, popupButtons(), "the buttons must fit before the font loads");

		loadFont("ZK6424Wide");
		assertTrue(jq("$tools").hasClass("z-toolbar-overflowpopup-on"), "the overflow button must be shown");
		assertTrue(popupButtons() > 0, "the buttons that do not fit must move into the popup");
		assertEquals("true", getEval("function () { var max = jq('$tools .z-toolbar-overflowpopup-button')[0]"
				+ ".getBoundingClientRect().left + 1; return jq('$tools .z-toolbar-content').children().toArray()"
				+ ".every(function (n) { return n.getBoundingClientRect().right <= max; }); }()"),
				"the buttons left in the toolbar must fit");
	}

	@Test
	public void testBarsUntouchedByUnrelatedFont() {
		openBars();
		loadFont("ZK6424Wide");
		click(jq("$bar .z-menubar-right"));
		sleep(500); // the arrow scrolls with an animation
		String scroll = getEval("jq('$bar .z-menubar-body')[0].scrollLeft");
		assertNotEquals("0", scroll);
		int moved = popupButtons(), checks = calls("bar._checkScrolling");
		int heard = calls("bar._onFontsLoaded");

		loadFont("ZK6424Other");
		assertTrue(calls("bar._onFontsLoaded") > heard, "the menubar must hear of the font");
		assertEquals(checks, calls("bar._checkScrolling"), "no menu width changed, so no check again");
		assertEquals(scroll, getEval("jq('$bar .z-menubar-body')[0].scrollLeft"));
		assertEquals(moved, popupButtons());
		assertEquals(0, calls("plainBar._onFontsLoaded"), "a menubar that does not scroll needs no font check");
		assertEquals(0, calls("plainTools._onFontsLoaded"), "a toolbar without overflowPopup needs no font check");
	}

	@Test
	public void testToolbarKeptByUnrelatedFont() {
		openBars();
		toggleToolbar();
		int moved = popupButtons();

		assertFontKeepsToolbar(moved);
		assertFontKeepsToolbar(moved);
		click(jq("$tools .z-toolbar-overflowpopup-button"));
		waitUntil(() -> jq(".z-toolbar-popup-open").exists());
		String box = popupBox();
		assertFontKeepsToolbar(moved);
		assertTrue(jq(".z-toolbar-popup-open").exists(), "the popup must stay open");
		assertEquals(box, popupBox(), "the open popup must not change");
	}

	@Test
	public void testToolbarKeptWithRestyledPopup() {
		openBars();
		// an open popup leaves the toolbar, so this stops applying to the buttons in it
		eval("jq('head').append('<style>.z-toolbar .z-toolbarbutton-content { letter-spacing: 2px }</style>')");
		toggleToolbar();
		click(jq("$tools .z-toolbar-overflowpopup-button"));
		waitUntil(() -> jq(".z-toolbar-popup-open").exists());
		assertFontKeepsToolbar(popupButtons());

		eval("zk.Widget.$('$tools')._closePopup()");
		assertFontKeepsToolbar(popupButtons());

		eval("jq('head').append('<style>.z-toolbarbutton-content { padding: 0 30px }</style>')");
		eval("zk.Widget.$('$tools')._openPopup()");
		int runs = calls("tools._adjustContent");
		loadFont("ZK6424Other");
		assertTrue(calls("tools._adjustContent") > runs, "opening the popup must not hide a change from the font check");
	}

	@Test
	public void testUnscrollableMenubarNotMeasured() {
		openBars();
		// the listener outlives a client-side switch
		eval("zk.Widget.$('$bar').setScrollable(false)");
		int heard = calls("bar._onFontsLoaded"), measured = calls("bar._menusWidth");

		loadFont("ZK6424Other");
		assertTrue(calls("bar._onFontsLoaded") > heard, "the menubar must hear of the font");
		assertEquals(measured, calls("bar._menusWidth"), "a menubar that does not scroll must not be measured");
	}

	@Test
	public void testDetachedBarsForgotten() {
		openBars();
		loadFont("ZK6424Wide");
		assertTrue(calls("bar._onFontsLoaded") > 0, "the menubar must hear of the font");
		assertTrue(calls("tools._onFontsLoaded") > 0, "the toolbar must hear of the font");
		click(jq("$detach"));
		waitResponse();
		// zWatch skips an unbound widget by itself, but still asks each one it keeps whether it can be watched
		int bar = calls("bar.isWatchable_"), tools = calls("tools.isWatchable_");
		assertTrue(bar > 0 && tools > 0, "both must have been asked while on the page");

		loadFont("ZK6424Other");
		assertEquals(bar, calls("bar.isWatchable_"), "a detached menubar must not be kept as a listener");
		assertEquals(tools, calls("tools.isWatchable_"), "a detached toolbar must not be kept as a listener");
		assertNoAnyError();
	}

	@Test
	public void testTabStripsMakeRoomForToolbar() {
		connect("/test2/B110-ZK-6424-9.zul");
		waitResponse();
		waitForFonts();
		int overflowing = jq("$overflowing .z-toolbar").outerWidth(), fitting = jq("$fitting .z-toolbar").outerWidth();
		assertTrue(jq("$overflowing .z-tabbox-right-scroll").isVisible(), "the first strip must overflow");
		assertTrue(!jq("$fitting .z-tabbox-right-scroll").isVisible(), "the second strip must fit");

		loadFont("ZK6424Wide");
		assertTrue(jq("$overflowing .z-toolbar").outerWidth() > overflowing, "the font must widen the toolbar");
		assertTrue(jq("$fitting .z-toolbar").outerWidth() > fitting, "the font must widen the toolbar");
		assertAll(Stream.of("overflowing", "fitting").map(id -> () -> {
			String gaps = getEval("function () { var box = jq('$" + id + "'), left = function (s) {"
					+ " return box.find(s)[0].getBoundingClientRect(); }, tool = left('.z-toolbar').left,"
					+ " strip = left('.z-tabs').right, arrow = box.find('.z-tabbox-right-scroll:visible')[0];"
					+ " if (!arrow) return [strip - tool].join(); var a = arrow.getBoundingClientRect();"
					+ " return [a.right - tool, strip - a.left].join(); }()");
			for (String gap : gaps.split(","))
				assertEquals(0, Double.parseDouble(gap), 1, id + ": strip, arrow and toolbar must meet: " + gaps);
		}));
	}

	@Test
	public void testColumnsStillWhileDragged() {
		connect("/test2/B110-ZK-6424-12.zul");
		waitResponse();
		assertLoadingAtMount();
		JQuery header = jq("@treecol").eq(1);
		int width = header.outerWidth();
		String widths = widths("jq('@treecol')");
		getActions().moveToElement(toElement(header), width / 2 - 2, 0).clickAndHold().moveByOffset(60, 0).perform();
		assertEquals("loading", getEval("zk6424Faces()[0].status"), "the drag must start before the font arrives");
		waitForPass();
		// an AU response makes each Treechildren call onSize
		eval("zAu.send(new zk.Event(zk.Widget.$(jq('@button')[0]), 'onClick'))");
		waitResponse();
		sleep(500);
		assertEquals(widths, widths("jq('@treecol')"), "the columns must not move during the drag");
		getActions().moveByOffset(10, 0).release().perform();
		waitResponse();
		sleep(500);
		assertEquals(width + 70, header.outerWidth(), 2, "the dragged edge must be where it was released");
	}

	@Test
	public void testHeldFontCheckedOncePerResponse() {
		connect("/test2/B110-ZK-6424-12.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("zk.Widget.$(jq('@tree')[0]).ebody.scrollTop = 40");
		String widths = widths("jq('@treecol')");
		assertEquals("loading", getEval("zk6424Faces()[0].status"), "the tree must be scrolled before the font arrives");
		waitForPass();
		assertEquals(widths, widths("jq('@treecol')"), "the scrolled tree must keep its widths");
		eval("function () { var tree = zk.Widget.$(jq('@tree')[0]), check = tree._onFontsLoaded; window.zk6424Checks = 0;"
				+ " tree._onFontsLoaded = function () { zk6424Checks++; return check.apply(this, arguments); }; }()");

		click(jq("@button"));
		waitResponse();
		sleep(500); // longer than the retry
		assertEquals("1", getEval("window.zk6424Checks"), "the onSize calls of one response must share one check");

		eval("zk.Widget.$(jq('@tree')[0]).ebody.scrollTop = 0");
		sleep(500); // longer than the wait for the scrolling to stop
		assertNotEquals(widths, widths("jq('@treecol')"), "scrolled back, the tree must fit the font");
	}

	@Test
	public void testHeldFontCheckedAmidResponses() {
		connect("/test2/B110-ZK-6424-12.zul");
		waitResponse();
		assertLoadingAtMount();
		eval("zk.Widget.$(jq('@tree')[0]).ebody.scrollTop = 40");
		String widths = widths("jq('@treecol')");
		assertEquals("loading", getEval("zk6424Faces()[0].status"), "the tree must be scrolled before the font arrives");
		waitForPass();
		assertEquals(widths, widths("jq('@treecol')"), "the scrolled tree must keep its widths");
		eval("function () { var tree = zk.Widget.$(jq('@tree')[0]), size = tree.onSize; window.zk6424Sizes = 0;"
				+ " tree.onSize = function () { zk6424Sizes++; return size.apply(this, arguments); }; }()");

		// no waitResponse from here on: the timer keeps a request on the way
		click(jq("@button").eq(1));
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Sizes")) > 0);
		eval("zk.Widget.$(jq('@tree')[0]).ebody.scrollTop = 0");
		sleep(2000); // far longer than the wait for the scrolling to stop
		int sizes = Integer.parseInt(getEval("window.zk6424Sizes"));
		assertNotEquals(widths, widths("jq('@treecol')"), "scrolled back, the tree must fit the font while responses arrive");
		waitUntil(() -> Integer.parseInt(getEval("window.zk6424Sizes")) > sizes);
	}

	@Test
	public void testMenubarCheckedAfterArrowScroll() {
		openBars();
		loadFont("ZK6424Wide");
		// the arrow scrolls with an animation, which is still running when the width changes
		eval("function () { jq('$bar .z-menubar-right')[0].click(); window.zk6424Running = !!zk.Widget.$('$bar')._runId;"
				+ " zk.Widget.$('$bar').setWidth('2000px'); }()");
		assertEquals("true", getEval("window.zk6424Running"), "the arrow scroll must be running");
		sleep(500);
		assertTrue(!jq("$bar .z-menubar-right").isVisible(), "the menus fit, so no arrow must be shown");
		assertEquals("0,0", getEval("jq('$bar .z-menubar-body')[0].scrollLeft + ',' + zk.Widget.$('$bar')._bodyScrollLeft"),
				"menus without arrows must not stay scrolled");
	}

	private void openBars() {
		connect("/test2/B110-ZK-6424-8.zul");
		waitResponse();
		waitForFonts();
	}

	// the fonts of the theme also report themselves once, which must be over before the page is looked at
	private void waitForFonts() {
		waitUntil(() -> "true".equals(getEval("document.fonts.status == 'loaded'")));
		sleep(500); // longer than the debounce of the font event
	}

	private void loadFont(String family) {
		int fired = Integer.parseInt(getEval("window.zk6424Fired"));
		eval("zk6424Load('" + family + "')"); // as the page's buttons do, but without closing an open popup
		waitUntil(() -> "true".equals(getEval("window." + family + " === true"))
				&& Integer.parseInt(getEval("window.zk6424Fired")) > fired);
		sleep(500); // let a tab strip finish scrolling
	}

	private int calls(String key) {
		return Integer.parseInt(getEval("window.zk6424Calls['" + key + "'] || 0"));
	}

	private int popupButtons() {
		return Integer.parseInt(getEval("jq(zk.Widget.$('$tools').$n('pp')).children().length"));
	}

	// a button moved to the popup loses its margin, so at some widths each run moves it back again
	private void toggleToolbar() {
		assertNotEquals("0", getEval("function () { var tools = zk.Widget.$('$tools'), pp = tools.$n('pp'),"
				+ " run = function () { tools._adjustContent(); return pp.children.length; };"
				+ " for (var width = 600; width > 150; width -= 2) { jq(tools).width(width);"
				+ " var first = run(), second = run(); if (first != second && run() == first) return width; }"
				+ " return 0; }()"), "no width at which the toolbar alternates");
	}

	private void assertFontKeepsToolbar(int buttons) {
		loadFont("ZK6424Other");
		assertEquals(buttons, popupButtons(), "a font that changes nothing must not move a button");
	}

	private String popupBox() {
		return getEval("function () { var r = jq(zk.Widget.$('$tools').$n('pp'))[0].getBoundingClientRect();"
				+ " return [r.left, r.top, r.width, r.height].join(); }()");
	}

	private void waitForPass() {
		waitUntil(() -> "true".equals(getEval("window.zk6424Loaded === true")));
		sleep(500); // longer than the debounce of the font event
	}

	private void assertFontsLoading() {
		assertEquals("loading,loading", getEval("zk6424Faces().map(function (face) { return face.status; }).join()"),
				"everything must be scrolled before the fonts arrive");
	}

	// the scroll listeners waiting on document and on visualViewport
	private String listeners() {
		return getEval("zk6424Listeners.length + ',' + zk6424ViewportListeners.length");
	}

	private String boxScrolls() {
		return getEval("['down', 'past', 'reverse', 'side', 'end'].map(function (id) {"
				+ " var n = jq('$' + id)[0]; return n.scrollLeft + ':' + n.scrollTop; }).join()");
	}

	// where each grid is below the top of the view of its box
	private String topsInBoxes() {
		return getEval("['inDown', 'inPast', 'inReverse', 'inSide', 'atEnd'].map(function (id) {"
				+ " var n = jq('$' + id)[0], box = n.parentElement;"
				+ " return n.getBoundingClientRect().top - box.getBoundingClientRect().top - box.clientTop; }).join()");
	}

	// the fonts of the page must have been on their way when the meshes were measured, or nothing is tested
	private void assertLoadingAtMount() {
		waitUntil(() -> "true".equals(getEval("window.zk6424AtMount !== undefined")));
		String status = getEval("window.zk6424AtMount");
		assertTrue(status.matches("(loading|error)(,(loading|error))*"), "font status at mount: " + status);
	}

	private void loadFonts() {
		connect("/test2/B110-ZK-6424-3.zul");
		waitResponse();
		assertLoadingAtMount();
		showCopies();
	}

	private void showCopies() {
		waitForPass();
		click(jq("$before $tab1"));
		waitResponse();
		click(jq("$again"));
		waitResponse();
	}

	private void assertAsLaterCopy(String id) {
		String expected = getEval("zk6424Sizes('after')." + id);
		assertNotEquals(getEval("zk6424Before." + id), getEval("zk6424Columns('after')." + id),
				id + ": the font must change the widths");
		assertEquals(expected, getEval("zk6424Sizes('before')." + id),
				id + " should be as large as its copy mounted after the font loaded");
	}

	private void assertKept(String id) {
		String expected = getEval("zk6424Before." + id);
		assertNotEquals(getEval("zk6424Columns('after')." + id), expected, id + ": the font must change the widths");
		assertEquals(expected, getEval("zk6424Columns('before')." + id), id + " must keep its column widths");
	}

	private String widths() {
		return widths(HEADERS);
	}

	private String widths(String headers) {
		return getEval("function () { var w = []; " + headers + ".each(function () {"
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
