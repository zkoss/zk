/* B110_ZK_6447_CombobuttonImageEncodeTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:20:09 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6447_CombobuttonImageEncodeTest extends WebDriverTestCase {
	private static final String URI_END = "?v=\" data-b110z1=\"1";

	private void assertImageUriInSrc(String id) {
		String img = "zk.Widget.$('$" + id + "').$n().querySelector('img')";
		assertEquals("true", getEval("'' + !!" + img), "the combobutton has an image");
		assertEquals("false", getEval("'' + " + img + ".hasAttribute('data-b110z1')"),
				"the image URI must not add an attribute");
		String src = getEval(img + ".getAttribute('src')");
		assertTrue(src.endsWith(URI_END), "src: " + src);
	}

	@Test
	public void imageFromServer() {
		connect();
		waitResponse();
		assertImageUriInSrc("cb");
	}

	@Test
	public void imageSetAtClient() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		assertImageUriInSrc("cb2");
	}
}
