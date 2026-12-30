/* B110_ZK_6425Test.java

	Purpose:

	Description:

	History:
		Tue Dec 29 17:15:00 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6425Test extends WebDriverTestCase {
	@Test
	public void testNav() {
		connectAndScroll(3000);
		click(jq("$contact").find(".z-nav-content"));
		waitResponse(true);

		JQuery contact = jq("$contact");
		JQuery reply = jq("$reply");
		JQuery popup = reply.parent();
		assertEquals(contact.offsetTop() + contact.outerHeight(), reply.offsetTop(), 10);
		assertEquals(contact.offsetLeft() + contact.outerWidth(), popup.offsetLeft() + popup.outerWidth(), 2);
	}

	@Test
	public void testCropperToolbar() {
		connectAndScroll(0);
		getActions().moveToElement(toElement(jq("$slider")), 0, 60) // the picture is right below the slider
				.clickAndHold().moveByOffset(50, 25).moveByOffset(50, 25).release().perform();
		waitResponse(true);

		JQuery selection = jq("$cropper").find(".z-cropper-holder > div > div").parent();
		JQuery toolbar = jq("$cropper").find(".z-cropper-toolbar");
		assertEquals(selection.offsetTop() + selection.outerHeight(), toolbar.offsetTop(), 15);
		assertEquals(selection.offsetLeft(), toolbar.offsetLeft(), 2);
	}

	@Test
	public void testSlider() {
		connectAndScroll(60); // sideways, as a vertical scroll doesn't affect a horizontal thumb
		JQuery thumb = jq("$slider").find(".z-slider-button");
		int left = thumb.offsetLeft();
		getActions().clickAndHold(toElement(thumb))
				.moveByOffset(25, 0).moveByOffset(25, 0).release().perform();
		waitResponse(true);
		assertEquals(left + 50, thumb.offsetLeft(), 2);
	}

	@Test
	public void testPosition() {
		connectAndScroll(0);
		eval("zk(jq('$target')).position(jq('$slider')[0], 'after_start')");

		JQuery slider = jq("$slider");
		JQuery target = jq("$target");
		assertEquals(slider.offsetTop() + slider.outerHeight(), target.offsetTop(), 1);
		assertEquals(slider.offsetLeft(), target.offsetLeft(), 1);
	}

	private void connectAndScroll(int left) {
		connect();
		waitResponse();
		eval("jq('$box').scrollLeft(" + left + ").scrollTop(700)");
		waitResponse();
	}
}
