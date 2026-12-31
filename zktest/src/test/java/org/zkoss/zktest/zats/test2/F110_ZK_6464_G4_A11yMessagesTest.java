/* F110_ZK_6464_G4_A11yMessagesTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 12:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class F110_ZK_6464_G4_A11yMessagesTest extends WebDriverTestCase {
	private String closeButtonName() {
		return getEval("zk.Widget.$('$chip').$n('close').getAttribute('aria-label')");
	}

	@Test
	public void slideIndicatorsAreNamed() {
		connect();
		waitResponse();
		for (int i = 0; i < 3; i++)
			assertEquals("Go to slide " + (i + 1),
					jq("$cr .z-carousel-indicator:eq(" + i + ")").attr("aria-label"));
	}

	@Test
	public void slideIsNamedByItsPosition() {
		connect();
		waitResponse();
		assertEquals("Slide 1 of 3", getEval("zk.Widget.$('$ci1').$n().getAttribute('aria-label')"));
	}

	@Test
	public void carouselStatusAnnouncesTheSlide() {
		connect();
		waitResponse();
		assertEquals("Slide 1 of 3", jq("$cr .z-carousel-status").text());
		click(jq("$cr .z-carousel-arrow-next"));
		waitResponse();
		assertEquals("Slide 2 of 3", jq("$cr .z-carousel-status").text());
	}

	@Test
	public void breadcrumbEllipsisIsNamed() {
		connect();
		waitResponse();
		assertEquals("Show 3 more", getEval("zk.Widget.$('$bc')._ellipsisBtn.getAttribute('aria-label')"));
	}

	@Test
	public void closeButtonOfAnUnlabeledChipIsNamed() {
		connect();
		waitResponse();
		assertEquals("Remove", closeButtonName());
		eval("msgza11y.CHIP_REMOVE = '{0} remove', zk.Widget.$('$chip').rerender(-1)");
		waitResponse();
		assertEquals("remove", closeButtonName());
	}
}
