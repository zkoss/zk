/* B110_ZK_6447_AudioSelectboxEncodeTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 16:40:12 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6447_AudioSelectboxEncodeTest extends WebDriverTestCase {
	@Test
	public void audioSourceKeepsTheUriInSrc() {
		connect();
		waitResponse();
		String source = "zk.Widget.$('$audio').$n().querySelector('source')";
		assertEquals("true", getEval("'' + !!" + source), "the audio has a source");
		assertEquals("false", getEval("'' + " + source + ".hasAttribute('data-b110z2')"),
				"the URI must not add an attribute");
		String src = getEval(source + ".getAttribute('src')");
		assertTrue(src.endsWith("?v=\" data-b110z2=\"1"), "src: " + src);
	}

	@Test
	public void selectboxKeepsTheNameInName() {
		connect();
		waitResponse();
		String select = "zk.Widget.$('$sb').$n()";
		assertEquals("false", getEval("'' + " + select + ".hasAttribute('data-b110z2')"),
				"the name must not add an attribute");
		assertEquals("n\" data-b110z2=\"1", getEval(select + ".getAttribute('name')"));
	}
}
