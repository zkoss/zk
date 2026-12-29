/* B110_ZK_6442_CropperUnbindBeforeLoadTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 20:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6442_CropperUnbindBeforeLoadTest extends WebDriverTestCase {
	private static final String CROPPER = "zk.Widget.$('$crop')";

	@Test
	public void cropperWithoutALoadedImageCanBeDetached() {
		connect();
		waitResponse();
		assertEquals(1, jq(".z-cropper").length());
		assertEquals("undefined", getEval("typeof " + CROPPER + "._jcrop"));

		click(jq("$detach"));
		waitResponse();
		assertEquals(0, jq(".z-cropper").length());
		// not assertNoJSError: the missing image of the page writes a 404 line to the browser log
		assertFalse(jq(".z-error").exists());
	}

	@Test
	public void cropperWithoutALoadedImageTakesANewImage() {
		connect();
		waitResponse();
		assertEquals("undefined", getEval("typeof " + CROPPER + "._jcrop"));

		click(jq("$setSrc"));
		waitResponse();
		String src = getEval(CROPPER + ".$n('img').getAttribute('src')");
		assertTrue(src.contains("sun.jpg"), src);
		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(d -> "object".equals(getEval("typeof " + CROPPER + "._jcrop")));
	}

	@Test
	public void lateImageDoesNotSetUpADetachedCropper() {
		connect();
		waitResponse();
		eval("window.b110E12 = {wgt: " + CROPPER + ", img: " + CROPPER + ".$n('img')}");

		click(jq("$detach"));
		waitResponse();
		eval("jq(window.b110E12.img).trigger('load')");
		assertEquals("undefined", getEval("typeof window.b110E12.wgt._jcrop"));
	}
}
