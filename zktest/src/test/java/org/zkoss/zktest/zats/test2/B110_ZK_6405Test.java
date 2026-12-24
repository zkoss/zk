/* B110_ZK_6405Test.java

	Purpose:

	Description:

	History:
		Tue Dec 22 16:06:49 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import java.time.Duration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6405Test extends WebDriverTestCase {
	@Test
	public void testErrorboxScrolledAwayWhileOpening() {
		connect();
		scrollOnStyleChange("jq('.z-errorbox:visible')[0]", "region.scrollHeight");
		showErrorbox();
		waitScrollTop(true);
		waitResponse(true);

		Assertions.assertFalse(jq(".z-errorbox").isVisible(),
				"The error box should hide once its textbox is scrolled out of view");
		assertHiddenInPlace(jq(".z-errorbox"));
		assertNoJSError();
	}

	@Test
	public void testNotificationScrolledAwayWhileOpening() {
		connect();
		scrollOnStyleChange("jq('.z-notification:visible')[0]", "region.scrollHeight");
		click(jq("$notify"));
		waitScrollTop(true);
		waitResponse(true);

		Assertions.assertFalse(jq(".z-notification").isVisible(),
				"The notification should hide once its button is scrolled out of view");
		assertHiddenInPlace(jq(".z-notification"));
		assertNoJSError();
	}

	@Test
	public void testErrorboxScrolledBackWhileClosing() {
		connect();
		showErrorbox();
		waitResponse(true);
		Assertions.assertTrue(jq(".z-errorbox").isVisible(), "precondition: the error box is open");

		eval("jq('$center').find('.z-center-body').scrollTop(1000)");
		scrollOnStyleChange("parseFloat(jq('.z-errorbox').css('opacity')) < 0.5", "0");
		waitScrollTop(false);
		waitResponse(true);

		Assertions.assertTrue(jq(".z-errorbox").isVisible(),
				"The error box should show again once its textbox is scrolled back into view");
		Assertions.assertEquals("1", jq(".z-errorbox").css("opacity"), "The error box should be fully shown");
		assertNoJSError();
	}

	private void assertHiddenInPlace(JQuery box) {
		String top = box.css("top");
		eval("jq('$center').find('.z-center-body').scrollTop(0)");
		waitResponse(true);
		Assertions.assertTrue(box.isVisible(), "It should show again once the region is scrolled back");
		Assertions.assertEquals(box.css("top"), top, "It should fade out where it was shown");
	}

	private void showErrorbox() {
		click(jq("$empty"));
		waitResponse();
		getActions().sendKeys(Keys.TAB).perform();
	}

	// the page scrolls when an effect gets there: a scroll sent from here could arrive after it ends
	private void scrollOnStyleChange(String condition, String scrollTop) {
		eval("new MutationObserver(function (mutations, observer) {"
				+ " if (" + condition + ") {"
				+ " observer.disconnect();"
				+ " var region = jq('$center').find('.z-center-body')[0];"
				+ " region.scrollTop = " + scrollTop + ";"
				+ " }"
				+ "}).observe(document.body, {attributes: true, attributeFilter: ['style'], subtree: true})");
	}

	private void waitScrollTop(boolean scrolled) {
		JQuery region = jq("$center").find(".z-center-body");
		new WebDriverWait(driver, Duration.ofSeconds(5))
				.withMessage("precondition: the region should scroll during the effect")
				.until(d -> region.scrollTop() > 0 == scrolled);
	}
}
