/* B110_ZK_6424_TabletTest.java

		Purpose:

		Description:

		History:
				Thu Dec 31 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class B110_ZK_6424_TabletTest extends TabletWebDriverTestCase {
	// the fonts hold up the load event, and the list is swiped before they arrive
	@Override
	protected ChromeOptions getWebDriverOptions() {
		ChromeOptions options = super.getWebDriverOptions();
		options.setPageLoadStrategy(PageLoadStrategy.EAGER);
		return options;
	}

	@Test
	public void testSwipedListKeepsColumns() {
		connect("/test2/B110-ZK-6424-13.zul");
		waitResponse();
		waitUntil("window.zk6424AtMount !== undefined");
		assertEquals("true", getEval("!!zk.Widget.$('$swiped')._scrollbar"), "the list must be scrolled by iScroll");
		swipeUp(toElement(jq("$swiped .z-listbox-body")));
		sleep(1000); // the swipe goes on by itself for a while
		assertNotEquals("0", getEval("Math.round(zul.mesh.Scrollbar.getScrollPosV(zk.Widget.$('$swiped')))"),
				"the list must be swiped");
		assertEquals("0", getEval("zk.Widget.$('$swiped').ebody.scrollTop"), "iScroll scrolls no element");
		String swiped = widths("swiped"), still = widths("still");
		assertEquals("loading", getEval("zk6424Faces()[0].status"), "the list must be swiped before the font arrives");

		waitUntil("window.zk6424Loaded === true");
		sleep(500); // longer than the debounce of the font event
		assertNotEquals(still, widths("still"), "the list that was not swiped must fit the font");
		assertEquals(swiped, widths("swiped"), "the swiped list must keep its widths");
	}

	private void swipeUp(org.openqa.selenium.WebElement element) {
		PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
		org.openqa.selenium.Point at = element.getLocation();
		int x = at.getX() + 50, y = at.getY() + 80;
		Sequence swipe = new Sequence(finger, 0)
				.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
				.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
				.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), x, y - 60))
				.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
		((RemoteWebDriver) driver).perform(List.of(swipe));
	}

	private String widths(String id) {
		return getEval("jq('$" + id + " .z-listheader').map(function () { return this.offsetWidth; }).get().join()");
	}

	private void waitUntil(String script) {
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> "true".equals(getEval(script)));
	}
}
